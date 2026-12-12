
package cl.duoc.aseomayoristamanagementsystem.dao.impl;

import cl.duoc.aseomayoristamanagementsystem.config.DatabaseConnection;
import cl.duoc.aseomayoristamanagementsystem.dao.CompraDAO;
import cl.duoc.aseomayoristamanagementsystem.model.Registro;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CompraDAOImpl extends JdbcEntidadDAOImpl implements CompraDAO {

    @Override
    protected String tabla() {
        return "compras";
    }

    @Override
    protected String columnaId() {
        return "id_compra";
    }

    @Override
    public List<Registro> listarMovimientos() throws SQLException {
        return List.of();
    }

    // =========================================================
    // VALIDAR PROVEEDOR Y USUARIO
    // =========================================================

    private void validarEntidadActiva(
            Connection cn,
            String sql,
            int id,
            String entidad
    ) throws SQLException {

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException(
                            "El " + entidad + " no existe."
                    );
                }

                int activo = rs.getInt("activo");

                if (rs.wasNull() || activo != 1) {
                    throw new SQLException(
                            "El " + entidad + " está inactivo. "
                                    + "No se puede registrar la compra."
                    );
                }
            }
        }
    }

    // =========================================================
    // ANULAR COMPRA
    // =========================================================

    @Override
    public void anularCompra(int idCompra) throws SQLException {

        if (idCompra <= 0) {
            throw new SQLException("ID de compra inválido.");
        }

        String sqlCompra = """
            SELECT estado
            FROM compras
            WHERE id_compra = ?
            FOR UPDATE
            """;

        String sqlDetalle = """
            SELECT id_producto, cantidad
            FROM detalle_compra
            WHERE id_compra = ?
            ORDER BY id_producto
            FOR UPDATE
            """;

        String sqlStock = """
            UPDATE productos
            SET stock = stock - ?
            WHERE id_producto = ?
              AND stock >= ?
            """;

        String sqlAnular = """
            UPDATE compras
            SET estado = 'ANULADA'
            WHERE id_compra = ?
              AND estado = 'REGISTRADA'
            """;

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // 1. Verificar existencia y estado de la compra.

                String estado;

                try (PreparedStatement ps =
                             con.prepareStatement(sqlCompra)) {

                    ps.setInt(1, idCompra);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "La compra no existe."
                            );
                        }

                        estado = rs.getString("estado");
                    }
                }

                if (!"REGISTRADA".equalsIgnoreCase(estado)) {
                    throw new SQLException(
                            "La compra ya fue anulada "
                                    + "o no se encuentra registrada."
                    );
                }

                // 2. Recuperar detalles y revertir stock.

                try (PreparedStatement psDetalle =
                             con.prepareStatement(sqlDetalle);
                     PreparedStatement psStock =
                             con.prepareStatement(sqlStock)) {

                    psDetalle.setInt(1, idCompra);

                    boolean tieneDetalles = false;

                    try (ResultSet rs = psDetalle.executeQuery()) {

                        while (rs.next()) {

                            tieneDetalles = true;

                            int idProducto = rs.getInt("id_producto");
                            int cantidad = rs.getInt("cantidad");

                            if (cantidad <= 0) {
                                throw new SQLException(
                                        "Cantidad inválida en el detalle "
                                                + "del producto ID " + idProducto
                                );
                            }

                            psStock.setInt(1, cantidad);
                            psStock.setInt(2, idProducto);
                            psStock.setInt(3, cantidad);

                            if (psStock.executeUpdate() != 1) {
                                throw new SQLException(
                                        "Stock insuficiente para revertir "
                                                + "el producto ID " + idProducto
                                                + ". No se anuló la compra."
                                );
                            }
                        }
                    }

                    if (!tieneDetalles) {
                        throw new SQLException(
                                "La compra no tiene productos asociados."
                        );
                    }
                }

                // 3. Cambiar estado de la compra.

                try (PreparedStatement ps =
                             con.prepareStatement(sqlAnular)) {

                    ps.setInt(1, idCompra);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No fue posible actualizar "
                                        + "el estado de la compra."
                        );
                    }
                }

                // 4. Confirmar operación.

                con.commit();

            } catch (Exception e) {

                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }

                throw new SQLException(
                        "Error al anular la compra.",
                        e
                );

            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // =========================================================
    // LISTAR COMPRAS
    // =========================================================

    @Override
    public List<Registro> listarCompras() throws SQLException {

        List<Registro> compras = new ArrayList<>();

        String sql = """
            SELECT
                c.id_compra,
                c.fecha,
                c.id_proveedor,
                p.razon_social AS proveedor,
                c.id_usuario,
                u.nombre AS usuario,
                c.total,
                c.estado
            FROM compras c
            INNER JOIN proveedores p
                ON c.id_proveedor = p.id_proveedor
            INNER JOIN usuarios u
                ON c.id_usuario = u.id_usuario
            ORDER BY c.fecha DESC, c.id_compra DESC
            """;

        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> fila = new LinkedHashMap<>();

                fila.put("id_compra", rs.getInt("id_compra"));
                fila.put("fecha", rs.getTimestamp("fecha"));
                fila.put("id_proveedor", rs.getInt("id_proveedor"));
                fila.put("proveedor", rs.getString("proveedor"));
                fila.put("id_usuario", rs.getInt("id_usuario"));
                fila.put("usuario", rs.getString("usuario"));
                fila.put("total", rs.getBigDecimal("total"));
                fila.put("estado", rs.getString("estado"));

                compras.add(new Registro(fila));
            }
        }

        return compras;
    }

    // =========================================================
    // BUSCAR COMPRA
    // =========================================================

    @Override
    public Registro buscarCompra(int idCompra) throws SQLException {

        String sql = """
            SELECT
                c.id_compra,
                c.fecha,
                c.id_proveedor,
                p.razon_social AS proveedor,
                c.id_usuario,
                u.nombre AS usuario,
                c.total,
                c.estado
            FROM compras c
            INNER JOIN proveedores p
                ON c.id_proveedor = p.id_proveedor
            INNER JOIN usuarios u
                ON c.id_usuario = u.id_usuario
            WHERE c.id_compra = ?
            """;

        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idCompra);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                Map<String, Object> fila = new LinkedHashMap<>();

                fila.put("id_compra", rs.getInt("id_compra"));
                fila.put("fecha", rs.getTimestamp("fecha"));
                fila.put("id_proveedor", rs.getInt("id_proveedor"));
                fila.put("proveedor", rs.getString("proveedor"));
                fila.put("id_usuario", rs.getInt("id_usuario"));
                fila.put("usuario", rs.getString("usuario"));
                fila.put("total", rs.getBigDecimal("total"));
                fila.put("estado", rs.getString("estado"));

                return new Registro(fila);
            }
        }
    }

    // =========================================================
    // REGISTRAR COMPRA
    // =========================================================

    @Override
    public int registrarCompra(
            int idProveedor,
            int idUsuario,
            List<DetalleCompra> detalles
    ) throws SQLException {

        // 1. Validaciones iniciales.

        if (idProveedor <= 0 || idUsuario <= 0) {
            throw new SQLException(
                    "Proveedor o usuario inválido."
            );
        }

        if (detalles == null || detalles.isEmpty()) {
            throw new SQLException(
                    "La compra debe tener al menos un producto."
            );
        }

        BigDecimal total = BigDecimal.ZERO;

        Set<Integer> productosRegistrados = new HashSet<>();

        // 2. Validar detalles y calcular total.

        for (DetalleCompra detalle : detalles) {

            if (detalle == null
                    || detalle.getIdProducto() <= 0
                    || detalle.getCantidad() <= 0
                    || detalle.getPrecioUnitario() == null
                    || detalle.getPrecioUnitario().signum() <= 0) {

                throw new SQLException(
                        "Detalle de compra inválido."
                );
            }

            if (!productosRegistrados.add(
                    detalle.getIdProducto())) {

                throw new SQLException(
                        "El producto ID "
                                + detalle.getIdProducto()
                                + " está repetido en la compra."
                );
            }

            BigDecimal subtotal = detalle.getPrecioUnitario()
                    .multiply(
                            BigDecimal.valueOf(detalle.getCantidad())
                    );

            total = total.add(subtotal);
        }

        // 3. Consultas SQL.

        String insertarCompra = """
            INSERT INTO compras
                (id_proveedor, id_usuario, total, estado)
            VALUES (?, ?, ?, 'REGISTRADA')
            """;

        String insertarDetalle = """
            INSERT INTO detalle_compra
                (id_compra, id_producto, cantidad, precio_unitario)
            VALUES (?, ?, ?, ?)
            """;

        String actualizarStock = """
            UPDATE productos
            SET stock = stock + ?
            WHERE id_producto = ?
              AND activo = 1
            """;

        // 4. Ejecutar transacción.

        try (Connection cn = DatabaseConnection.getConnection()) {

            cn.setAutoCommit(false);

            try {

                // Validar proveedor activo.

                validarEntidadActiva(
                        cn,
                        """
                        SELECT activo
                        FROM proveedores
                        WHERE id_proveedor = ?
                        FOR UPDATE
                        """,
                        idProveedor,
                        "proveedor"
                );

                // Validar usuario activo.

                validarEntidadActiva(
                        cn,
                        """
                        SELECT activo
                        FROM usuarios
                        WHERE id_usuario = ?
                        FOR UPDATE
                        """,
                        idUsuario,
                        "usuario"
                );

                // 5. Insertar compra.

                int idCompra;

                try (PreparedStatement ps =
                             cn.prepareStatement(
                                     insertarCompra,
                                     Statement.RETURN_GENERATED_KEYS
                             )) {

                    ps.setInt(1, idProveedor);
                    ps.setInt(2, idUsuario);
                    ps.setBigDecimal(3, total);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo registrar la compra."
                        );
                    }

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "No se pudo obtener el ID de la compra."
                            );
                        }

                        idCompra = rs.getInt(1);
                    }
                }

                // 6. Insertar detalles y actualizar inventario.

                try (PreparedStatement psDetalle =
                             cn.prepareStatement(insertarDetalle);
                     PreparedStatement psStock =
                             cn.prepareStatement(actualizarStock)) {

                    for (DetalleCompra detalle : detalles) {

                        // Insertar detalle.

                        psDetalle.setInt(1, idCompra);
                        psDetalle.setInt(2, detalle.getIdProducto());
                        psDetalle.setInt(3, detalle.getCantidad());
                        psDetalle.setBigDecimal(
                                4,
                                detalle.getPrecioUnitario()
                        );

                        if (psDetalle.executeUpdate() != 1) {
                            throw new SQLException(
                                    "No se pudo insertar el detalle "
                                            + "del producto ID "
                                            + detalle.getIdProducto()
                            );
                        }

                        // Actualizar stock.

                        psStock.setInt(1, detalle.getCantidad());
                        psStock.setInt(2, detalle.getIdProducto());

                        if (psStock.executeUpdate() != 1) {
                            throw new SQLException(
                                    "No se pudo actualizar el stock "
                                            + "del producto ID "
                                            + detalle.getIdProducto()
                                            + ". Verifique que exista "
                                            + "y esté activo."
                            );
                        }
                    }
                }

                // 7. Confirmar transacción.

                cn.commit();

                return idCompra;

            } catch (Exception e) {

                try {
                    cn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }

                throw new SQLException(
                        "Error al registrar la compra.",
                        e
                );

            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    // =========================================================
    // LISTAR DETALLE DE COMPRA
    // =========================================================

    public List<Registro> listarDetalleCompra(
            int idCompra
    ) throws SQLException {

        List<Registro> lista = new ArrayList<>();

        String sql = """
            SELECT
                dc.id_detalle,
                dc.id_compra,
                dc.id_producto,
                p.codigo,
                p.nombre AS producto,
                dc.cantidad,
                dc.precio_unitario,
                (dc.cantidad * dc.precio_unitario) AS subtotal
            FROM detalle_compra dc
            INNER JOIN productos p
                ON dc.id_producto = p.id_producto
            WHERE dc.id_compra = ?
            ORDER BY dc.id_detalle
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCompra);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Registro registro = new Registro();

                    registro.set("id_detalle",
                            rs.getInt("id_detalle"));

                    registro.set("id_compra",
                            rs.getInt("id_compra"));

                    registro.set("id_producto",
                            rs.getInt("id_producto"));

                    registro.set("codigo",
                            rs.getString("codigo"));

                    registro.set("producto",
                            rs.getString("producto"));

                    registro.set("cantidad",
                            rs.getInt("cantidad"));

                    registro.set("precio_unitario",
                            rs.getBigDecimal("precio_unitario"));

                    registro.set("subtotal",
                            rs.getBigDecimal("subtotal"));

                    lista.add(registro);
                }
            }
        }

        return lista;
    }
}
