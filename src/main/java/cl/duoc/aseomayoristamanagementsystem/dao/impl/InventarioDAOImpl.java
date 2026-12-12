
package cl.duoc.aseomayoristamanagementsystem.dao.impl;

import cl.duoc.aseomayoristamanagementsystem.config.DatabaseConnection;
import cl.duoc.aseomayoristamanagementsystem.dao.InventarioDAO;
import cl.duoc.aseomayoristamanagementsystem.model.Registro;

import java.sql.*;
import java.util.*;

public class InventarioDAOImpl extends JdbcEntidadDAOImpl
        implements InventarioDAO {

    @Override
    protected String tabla() {
        return "movimientos_inventario";
    }

    @Override
    protected String columnaId() {
        return "id_movimiento";
    }

    // =====================================
    // LISTAR MOVIMIENTOS
    // =====================================


    public List<Registro> listarMovimientos() throws SQLException {

        List<Registro> movimientos = new ArrayList<>();

        String sql = """
        SELECT
            m.id_movimiento,
            m.id_producto,
            p.codigo,
            p.nombre AS producto,
            m.id_usuario,
            u.nombre AS usuario,
            m.tipo_movimiento,
            m.cantidad,
            m.fecha,
            m.observacion
        FROM movimientos_inventario m
        INNER JOIN productos p
            ON m.id_producto = p.id_producto
        INNER JOIN usuarios u
            ON m.id_usuario = u.id_usuario
        ORDER BY m.fecha DESC, m.id_movimiento DESC
        """;

        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> fila = new LinkedHashMap<>();

                fila.put("id_movimiento", rs.getInt("id_movimiento"));
                fila.put("id_producto", rs.getInt("id_producto"));
                fila.put("codigo", rs.getString("codigo"));
                fila.put("producto", rs.getString("producto"));
                fila.put("id_usuario", rs.getInt("id_usuario"));
                fila.put("usuario", rs.getString("usuario"));
                fila.put("tipo_movimiento", rs.getString("tipo_movimiento"));
                fila.put("cantidad", rs.getInt("cantidad"));
                fila.put("fecha", rs.getTimestamp("fecha"));
                fila.put("observacion", rs.getString("observacion"));

                movimientos.add(new Registro(fila));
            }
        }

        System.out.println("TOTAL MOVIMIENTOS EN SQL: " + movimientos.size());

        return movimientos;
    }


    // =====================================
    // REGISTRAR MOVIMIENTO Y ACTUALIZAR STOCK
    // =====================================

    public void registrarMovimiento(
            int idProducto,
            int idUsuario,
            String tipoMovimiento,
            int cantidad,
            String observacion
    ) throws SQLException {

        if (idProducto <= 0 || idUsuario <= 0) {
            throw new SQLException("Producto o usuario inválido.");
        }

        if (cantidad <= 0) {
            throw new SQLException("La cantidad debe ser mayor que cero.");
        }

        if (!List.of("ENTRADA", "SALIDA", "AJUSTE")
                .contains(tipoMovimiento)) {
            throw new SQLException("Tipo de movimiento no válido.");
        }

        String consultarStock = """
            SELECT stock
            FROM productos
            WHERE id_producto = ?
              AND activo = 1
            FOR UPDATE
            """;

        String actualizarStock = """
            UPDATE productos
            SET stock = ?
            WHERE id_producto = ?
            """;

        String insertarMovimiento = """
            INSERT INTO movimientos_inventario
            (
                id_producto,
                id_usuario,
                tipo_movimiento,
                cantidad,
                observacion
            )
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection cn = DatabaseConnection.getConnection()) {

            cn.setAutoCommit(false);

            try {

                int stockActual;

                // Bloquear el producto durante la operación.
                try (PreparedStatement ps =
                             cn.prepareStatement(consultarStock)) {

                    ps.setInt(1, idProducto);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "El producto no existe o está inactivo."
                            );
                        }

                        stockActual = rs.getInt("stock");
                    }
                }

                int nuevoStock;
                int cantidadMovimiento = cantidad;

                switch (tipoMovimiento) {

                    case "ENTRADA":

                        nuevoStock = Math.addExact(
                                stockActual,
                                cantidad
                        );

                        break;

                    case "SALIDA":

                        if (cantidad > stockActual) {
                            throw new SQLException(
                                    "Stock insuficiente. Disponible: "
                                            + stockActual
                            );
                        }

                        nuevoStock = stockActual - cantidad;

                        break;

                    case "AJUSTE":

                        // En un ajuste, cantidad representa
                        // el nuevo stock físico contado.

                        nuevoStock = cantidad;

                        cantidadMovimiento = Math.abs(
                                nuevoStock - stockActual
                        );

                        if (cantidadMovimiento == 0) {
                            throw new SQLException(
                                    "El stock contado es igual al stock actual."
                            );
                        }

                        String detalleAjuste =
                                "Ajuste de inventario. Stock anterior: "
                                        + stockActual
                                        + ", nuevo stock: "
                                        + nuevoStock;

                        observacion = observacion == null
                                || observacion.isBlank()
                                ? detalleAjuste
                                : detalleAjuste + ". " + observacion;

                        break;

                    default:

                        throw new SQLException(
                                "Movimiento desconocido."
                        );
                }

                // Actualizar existencias.
                try (PreparedStatement ps =
                             cn.prepareStatement(actualizarStock)) {

                    ps.setInt(1, nuevoStock);
                    ps.setInt(2, idProducto);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo actualizar el stock."
                        );
                    }
                }

                // Guardar historial del movimiento.
                try (PreparedStatement ps =
                             cn.prepareStatement(insertarMovimiento)) {

                    ps.setInt(1, idProducto);
                    ps.setInt(2, idUsuario);
                    ps.setString(3, tipoMovimiento);
                    ps.setInt(4, cantidadMovimiento);
                    ps.setString(5, observacion);

                    ps.executeUpdate();
                }

                cn.commit();

            } catch (Exception e) {

                cn.rollback();

                if (e instanceof SQLException sqlException) {
                    throw sqlException;
                }

                throw new SQLException(
                        "Error al registrar el movimiento.",
                        e
                );

            } finally {

                cn.setAutoCommit(true);
            }
        }
    }
}
