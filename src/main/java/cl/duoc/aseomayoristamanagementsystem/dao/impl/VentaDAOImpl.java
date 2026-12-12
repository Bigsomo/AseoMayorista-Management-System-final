
package cl.duoc.aseomayoristamanagementsystem.dao.impl;

import cl.duoc.aseomayoristamanagementsystem.config.DatabaseConnection;
import cl.duoc.aseomayoristamanagementsystem.dao.VentaDAO;
import cl.duoc.aseomayoristamanagementsystem.model.ClienteVenta;
import cl.duoc.aseomayoristamanagementsystem.model.ItemVenta;
import cl.duoc.aseomayoristamanagementsystem.model.ProductoVenta;
import cl.duoc.aseomayoristamanagementsystem.model.Registro;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VentaDAOImpl extends JdbcEntidadDAOImpl implements VentaDAO {

    private static final BigDecimal FACTOR_IVA = new BigDecimal("1.19");

    @Override
    protected String tabla() {
        return "ventas";
    }

    @Override
    protected String columnaId() {
        return "id_venta";
    }

    @Override
    public List<Registro> listarMovimientos() {
        return List.of();
    }

    @Override
    public List<ProductoVenta> listarProductosDisponibles() throws SQLException {

        String sql = """
                SELECT id_producto, codigo, nombre, precio_venta, stock
                FROM productos
                WHERE activo = 1 AND stock > 0
                ORDER BY nombre
                """;

        List<ProductoVenta> productos = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                productos.add(new ProductoVenta(
                        result.getInt("id_producto"),
                        result.getString("codigo"),
                        result.getString("nombre"),
                        result.getBigDecimal("precio_venta"),
                        result.getInt("stock")
                ));
            }
        }

        return productos;
    }

    @Override
    public List<ClienteVenta> listarClientesActivos() throws SQLException {

        String sql = """
                SELECT id_cliente, razon_social, rut
                FROM clientes
                WHERE activo = 1
                ORDER BY razon_social
                """;

        List<ClienteVenta> clientes = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                clientes.add(new ClienteVenta(
                        result.getInt("id_cliente"),
                        result.getString("razon_social"),
                        result.getString("rut")
                ));
            }
        }

        return clientes;
    }

    @Override
    public int registrarVenta(
            Integer idCliente,
            int idUsuario,
            List<ItemVenta> items,
            String tipoDocumento,
            String metodoPago
    ) throws SQLException {

        if (idUsuario <= 0) {
            throw new SQLException("Usuario inválido.");
        }

        if (idCliente != null && idCliente <= 0) {
            throw new SQLException("Cliente inválido.");
        }

        if (items == null || items.isEmpty()) {
            throw new SQLException("La venta debe contener al menos un producto.");
        }

        if (!"BOLETA".equals(tipoDocumento)
                && !"FACTURA".equals(tipoDocumento)) {
            throw new SQLException("Tipo de documento inválido.");
        }

        if (!"EFECTIVO".equals(metodoPago)
                && !"TARJETA".equals(metodoPago)) {
            throw new SQLException("Método de pago inválido.");
        }

        List<ItemVenta> itemsOrdenados = new ArrayList<>(items);
        Set<Integer> productosRegistrados = new HashSet<>();

        for (ItemVenta item : itemsOrdenados) {

            if (item == null || item.getProducto() == null) {
                throw new SQLException("Existe un producto inválido en la venta.");
            }

            if (item.getCantidad() <= 0) {
                throw new SQLException("La cantidad debe ser mayor que cero.");
            }

            if (item.getProducto().id() <= 0) {
                throw new SQLException("ID de producto inválido.");
            }

            if (item.getPrecio() == null
                    || item.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
                throw new SQLException("El precio del producto debe ser mayor que cero.");
            }

            if (!productosRegistrados.add(item.getProducto().id())) {
                throw new SQLException(
                        "No se permiten productos duplicados en el detalle de venta."
                );
            }
        }

        // Bloquear productos siempre en el mismo orden.
        itemsOrdenados.sort(
                Comparator.comparingInt(item -> item.getProducto().id())
        );

        String insertarVenta = """
                INSERT INTO ventas
                (id_cliente, id_usuario, total, neto, iva,
                 tipo_documento, metodo_pago, estado, estado_sii)
                VALUES (?, ?, 0, 0, 0, ?, ?, 'REGISTRADA', 'PENDIENTE')
                """;

        String bloquearProducto = """
                SELECT nombre, precio_venta, stock
                FROM productos
                WHERE id_producto = ? AND activo = 1
                FOR UPDATE
                """;

        String insertarDetalle = """
                INSERT INTO detalle_venta
                (id_venta, id_producto, cantidad, precio_unitario)
                VALUES (?, ?, ?, ?)
                """;

        String descontarStock = """
                UPDATE productos
                SET stock = stock - ?
                WHERE id_producto = ?
                  AND stock >= ?
                  AND activo = 1
                """;

        String insertarMovimiento = """
                INSERT INTO movimientos_inventario
                (id_producto, id_usuario, tipo_movimiento, cantidad, observacion)
                VALUES (?, ?, 'SALIDA', ?, ?)
                """;

        String actualizarTotales = """
                UPDATE ventas
                SET total = ?, neto = ?, iva = ?
                WHERE id_venta = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                validarUsuarioActivo(connection, idUsuario);

                if (idCliente != null) {
                    validarClienteActivo(connection, idCliente);
                }

                BigDecimal total = BigDecimal.ZERO;

                // Primero bloqueamos y validamos todos los productos.
                for (ItemVenta item : itemsOrdenados) {

                    try (PreparedStatement statement =
                                 connection.prepareStatement(bloquearProducto)) {

                        statement.setInt(1, item.getProducto().id());

                        try (ResultSet result = statement.executeQuery()) {

                            if (!result.next()) {
                                throw new SQLException(
                                        "Producto no disponible: "
                                                + item.getProducto().nombre()
                                );
                            }

                            BigDecimal precioActual =
                                    result.getBigDecimal("precio_venta");

                            int stockActual = result.getInt("stock");

                            if (precioActual == null
                                    || precioActual.compareTo(BigDecimal.ZERO) <= 0) {
                                throw new SQLException(
                                        "El precio del producto no es válido."
                                );
                            }

                            if (stockActual < item.getCantidad()) {
                                throw new SQLException(
                                        "Stock insuficiente para "
                                                + item.getProducto().nombre()
                                                + ". Disponible: " + stockActual
                                );
                            }

                            if (precioActual.compareTo(item.getPrecio()) != 0) {
                                throw new SQLException(
                                        "El precio de "
                                                + item.getProducto().nombre()
                                                + " cambió. Actualice el catálogo."
                                );
                            }

                            total = total.add(
                                    precioActual.multiply(
                                            BigDecimal.valueOf(item.getCantidad())
                                    )
                            );
                        }
                    }
                }

                total = total.setScale(2, RoundingMode.HALF_UP);

                // El precio de venta ya incluye IVA.
                BigDecimal neto = total.divide(
                        FACTOR_IVA,
                        2,
                        RoundingMode.HALF_UP
                );

                BigDecimal iva = total.subtract(neto)
                        .setScale(2, RoundingMode.HALF_UP);

                int ventaId;

                // Insertar encabezado de venta.
                try (PreparedStatement statement = connection.prepareStatement(
                        insertarVenta,
                        Statement.RETURN_GENERATED_KEYS)) {

                    if (idCliente == null) {
                        statement.setNull(1, Types.INTEGER);
                    } else {
                        statement.setInt(1, idCliente);
                    }

                    statement.setInt(2, idUsuario);
                    statement.setString(3, tipoDocumento);
                    statement.setString(4, metodoPago);

                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "No se pudo generar el número de venta."
                            );
                        }

                        ventaId = keys.getInt(1);
                    }
                }

                // Registrar detalles, descontar stock y generar movimientos.
                for (ItemVenta item : itemsOrdenados) {

                    int productoId = item.getProducto().id();
                    int cantidad = item.getCantidad();
                    BigDecimal precio = item.getPrecio();

                    try (PreparedStatement statement =
                                 connection.prepareStatement(descontarStock)) {

                        statement.setInt(1, cantidad);
                        statement.setInt(2, productoId);
                        statement.setInt(3, cantidad);

                        if (statement.executeUpdate() != 1) {
                            throw new SQLException(
                                    "No se pudo descontar el stock del producto "
                                            + productoId
                            );
                        }
                    }

                    try (PreparedStatement statement =
                                 connection.prepareStatement(insertarDetalle)) {

                        statement.setInt(1, ventaId);
                        statement.setInt(2, productoId);
                        statement.setInt(3, cantidad);
                        statement.setBigDecimal(4, precio);

                        statement.executeUpdate();
                    }

                    try (PreparedStatement statement =
                                 connection.prepareStatement(insertarMovimiento)) {

                        statement.setInt(1, productoId);
                        statement.setInt(2, idUsuario);
                        statement.setInt(3, cantidad);
                        statement.setString(
                                4,
                                "Salida por venta #" + ventaId
                        );

                        statement.executeUpdate();
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(actualizarTotales)) {

                    statement.setBigDecimal(1, total);
                    statement.setBigDecimal(2, neto);
                    statement.setBigDecimal(3, iva);
                    statement.setInt(4, ventaId);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudieron actualizar los totales de la venta."
                        );
                    }
                }

                connection.commit();

                return ventaId;

            } catch (Exception exception) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }

                if (exception instanceof SQLException sqlException) {
                    throw sqlException;
                }

                throw new SQLException(
                        "No se pudo registrar la venta.",
                        exception
                );

            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    @Override
    public void anularVenta(int idVenta, int idUsuario) throws SQLException {

        if (idVenta <= 0) {
            throw new SQLException("ID de venta inválido.");
        }

        if (idUsuario <= 0) {
            throw new SQLException("Usuario inválido.");
        }

        String bloquearVenta = """
                SELECT estado
                FROM ventas
                WHERE id_venta = ?
                FOR UPDATE
                """;

        String bloquearDetalles = """
                SELECT id_producto, cantidad
                FROM detalle_venta
                WHERE id_venta = ?
                ORDER BY id_producto
                FOR UPDATE
                """;

        String restaurarStock = """
                UPDATE productos
                SET stock = stock + ?
                WHERE id_producto = ?
                """;

        String insertarMovimiento = """
                INSERT INTO movimientos_inventario
                (id_producto, id_usuario, tipo_movimiento, cantidad, observacion)
                VALUES (?, ?, 'ENTRADA', ?, ?)
                """;

        String actualizarEstado = """
                UPDATE ventas
                SET estado = 'ANULADA'
                WHERE id_venta = ?
                  AND estado = 'REGISTRADA'
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                validarUsuarioActivo(connection, idUsuario);

                // Bloquear venta para impedir anulaciones simultáneas.
                try (PreparedStatement statement =
                             connection.prepareStatement(bloquearVenta)) {

                    statement.setInt(1, idVenta);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                    "La venta indicada no existe."
                            );
                        }

                        String estado = result.getString("estado");

                        if (!"REGISTRADA".equals(estado)) {
                            throw new SQLException(
                                    "La venta no se puede anular. "
                                            + "Estado actual: " + estado
                            );
                        }
                    }
                }

                List<int[]> detalles = new ArrayList<>();

                try (PreparedStatement statement =
                             connection.prepareStatement(bloquearDetalles)) {

                    statement.setInt(1, idVenta);

                    try (ResultSet result = statement.executeQuery()) {

                        while (result.next()) {

                            int productoId = result.getInt("id_producto");
                            int cantidad = result.getInt("cantidad");

                            if (productoId <= 0 || cantidad <= 0) {
                                throw new SQLException(
                                        "Se encontró un detalle de venta inválido."
                                );
                            }

                            detalles.add(new int[]{productoId, cantidad});
                        }
                    }
                }

                if (detalles.isEmpty()) {
                    throw new SQLException(
                            "La venta no tiene productos asociados."
                    );
                }

                // Restaurar stock y registrar entradas de inventario.
                for (int[] detalle : detalles) {

                    int productoId = detalle[0];
                    int cantidad = detalle[1];

                    try (PreparedStatement statement =
                                 connection.prepareStatement(restaurarStock)) {

                        statement.setInt(1, cantidad);
                        statement.setInt(2, productoId);

                        if (statement.executeUpdate() != 1) {
                            throw new SQLException(
                                    "No se pudo restaurar el stock del producto "
                                            + productoId
                            );
                        }
                    }

                    try (PreparedStatement statement =
                                 connection.prepareStatement(insertarMovimiento)) {

                        statement.setInt(1, productoId);
                        statement.setInt(2, idUsuario);
                        statement.setInt(3, cantidad);
                        statement.setString(
                                4,
                                "Reversión por anulación de venta #" + idVenta
                        );

                        statement.executeUpdate();
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(actualizarEstado)) {

                    statement.setInt(1, idVenta);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo actualizar el estado de la venta."
                        );
                    }
                }

                connection.commit();

            } catch (Exception exception) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }

                if (exception instanceof SQLException sqlException) {
                    throw sqlException;
                }

                throw new SQLException(
                        "No se pudo anular la venta.",
                        exception
                );

            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private void validarUsuarioActivo(
            Connection connection,
            int idUsuario
    ) throws SQLException {

        String sql = """
                SELECT activo
                FROM usuarios
                WHERE id_usuario = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idUsuario);

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next() || result.getInt("activo") != 1) {
                    throw new SQLException(
                            "El usuario no existe o está inactivo."
                    );
                }
            }
        }
    }

    private void validarClienteActivo(
            Connection connection,
            int idCliente
    ) throws SQLException {

        String sql = """
                SELECT activo
                FROM clientes
                WHERE id_cliente = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, idCliente);

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next() || result.getInt("activo") != 1) {
                    throw new SQLException(
                            "El cliente no existe o está inactivo."
                    );
                }
            }
        }
    }
}
