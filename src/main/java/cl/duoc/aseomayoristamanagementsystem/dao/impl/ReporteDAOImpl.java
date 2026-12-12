package cl.duoc.aseomayoristamanagementsystem.dao.impl;

import cl.duoc.aseomayoristamanagementsystem.config.DatabaseConnection;
import cl.duoc.aseomayoristamanagementsystem.dao.ReporteDAO;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class ReporteDAOImpl implements ReporteDAO {

    private List<Map<String, Object>> consultar(String sql, LocalDate desde, LocalDate hasta)
            throws SQLException {
        List<Map<String, Object>> filas = new ArrayList<>();

        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            if (desde != null && hasta != null) {
                ps.setDate(1, java.sql.Date.valueOf(desde));
                ps.setDate(2, java.sql.Date.valueOf(hasta));
            }

            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int columnas = md.getColumnCount();

                while (rs.next()) {
                    Map<String, Object> fila = new LinkedHashMap<>();
                    for (int i = 1; i <= columnas; i++) {
                        fila.put(md.getColumnLabel(i), rs.getObject(i));
                    }
                    filas.add(fila);
                }
            }
        }
        return filas;
    }

    @Override
    public Map<String, Object> indicadores(LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = """
            SELECT
              (SELECT COUNT(*) FROM ventas
                 WHERE fecha >= ? AND fecha < DATE_ADD(?, INTERVAL 1 DAY)
                   AND COALESCE(estado, '') <> 'ANULADA') AS cantidad_ventas,
              (SELECT COALESCE(SUM(total), 0) FROM ventas
                 WHERE fecha >= ? AND fecha < DATE_ADD(?, INTERVAL 1 DAY)
                   AND COALESCE(estado, '') <> 'ANULADA') AS total_ventas,
              (SELECT COUNT(*) FROM compras
                 WHERE fecha >= ? AND fecha < DATE_ADD(?, INTERVAL 1 DAY)
                   AND COALESCE(estado, '') <> 'ANULADA') AS cantidad_compras,
              (SELECT COALESCE(SUM(total), 0) FROM compras
                 WHERE fecha >= ? AND fecha < DATE_ADD(?, INTERVAL 1 DAY)
                   AND COALESCE(estado, '') <> 'ANULADA') AS total_compras,
              (SELECT COUNT(*) FROM productos WHERE activo = 1) AS productos_activos,
              (SELECT COUNT(*) FROM productos
                 WHERE activo = 1 AND stock <= stock_minimo) AS productos_bajo_minimo
            """;

        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            int i = 1;
            for (int n = 0; n < 4; n++) {
                ps.setDate(i++, java.sql.Date.valueOf(desde));
                ps.setDate(i++, java.sql.Date.valueOf(hasta));
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> datos = new LinkedHashMap<>();
                    ResultSetMetaData md = rs.getMetaData();
                    for (int c = 1; c <= md.getColumnCount(); c++) {
                        datos.put(md.getColumnLabel(c), rs.getObject(c));
                    }
                    return datos;
                }
            }
        }
        Map<String, Object> vacio = new LinkedHashMap<>();
        vacio.put("cantidad_ventas", 0);
        vacio.put("total_ventas", BigDecimal.ZERO);
        vacio.put("cantidad_compras", 0);
        vacio.put("total_compras", BigDecimal.ZERO);
        vacio.put("productos_activos", 0);
        vacio.put("productos_bajo_minimo", 0);
        return vacio;
    }

    @Override
    public List<Map<String, Object>> ventas(LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = """
            SELECT v.id_venta, v.fecha, v.tipo_documento, v.metodo_pago,
                   COALESCE(c.razon_social, 'Cliente ocasional') AS cliente,
                   u.nombre AS usuario, v.total, v.estado
            FROM ventas v
            LEFT JOIN clientes c ON c.id_cliente = v.id_cliente
            INNER JOIN usuarios u ON u.id_usuario = v.id_usuario
            WHERE v.fecha >= ? AND v.fecha < DATE_ADD(?, INTERVAL 1 DAY)
              AND COALESCE(v.estado, '') <> 'ANULADA'
            ORDER BY v.fecha DESC, v.id_venta DESC
            """;
        return consultar(sql, desde, hasta);
    }

    @Override
    public List<Map<String, Object>> compras(LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = """
            SELECT c.id_compra, c.fecha, p.razon_social AS proveedor,
                   u.nombre AS usuario, c.total, c.estado
            FROM compras c
            INNER JOIN proveedores p ON p.id_proveedor = c.id_proveedor
            INNER JOIN usuarios u ON u.id_usuario = c.id_usuario
            WHERE c.fecha >= ? AND c.fecha < DATE_ADD(?, INTERVAL 1 DAY)
              AND COALESCE(c.estado, '') <> 'ANULADA'
            ORDER BY c.fecha DESC, c.id_compra DESC
            """;
        return consultar(sql, desde, hasta);
    }

    @Override
    public List<Map<String, Object>> productosBajoMinimo() throws SQLException {
        String sql = """
            SELECT p.codigo, p.nombre, cat.nombre AS categoria,
                   p.stock, p.stock_minimo,
                   (p.stock_minimo - p.stock) AS unidades_faltantes
            FROM productos p
            LEFT JOIN categorias cat ON cat.id_categoria = p.id_categoria
            WHERE p.activo = 1 AND p.stock <= p.stock_minimo
            ORDER BY (p.stock_minimo - p.stock) DESC, p.nombre
            """;
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Map<String, Object>> filas = new ArrayList<>();
            ResultSetMetaData md = rs.getMetaData();
            while (rs.next()) {
                Map<String, Object> fila = new LinkedHashMap<>();
                for (int i = 1; i <= md.getColumnCount(); i++) {
                    fila.put(md.getColumnLabel(i), rs.getObject(i));
                }
                filas.add(fila);
            }
            return filas;
        }
    }

    @Override
    public List<Map<String, Object>> productosMasVendidos(LocalDate desde, LocalDate hasta)
            throws SQLException {
        String sql = """
            SELECT p.codigo, p.nombre,
                   SUM(dv.cantidad) AS unidades_vendidas,
                   SUM(dv.cantidad * dv.precio_unitario) AS monto_vendido
            FROM detalle_venta dv
            INNER JOIN ventas v ON v.id_venta = dv.id_venta
            INNER JOIN productos p ON p.id_producto = dv.id_producto
            WHERE v.fecha >= ? AND v.fecha < DATE_ADD(?, INTERVAL 1 DAY)
              AND COALESCE(v.estado, '') <> 'ANULADA'
            GROUP BY p.id_producto, p.codigo, p.nombre
            ORDER BY unidades_vendidas DESC, monto_vendido DESC
            LIMIT 20
            """;
        return consultar(sql, desde, hasta);
    }
}
