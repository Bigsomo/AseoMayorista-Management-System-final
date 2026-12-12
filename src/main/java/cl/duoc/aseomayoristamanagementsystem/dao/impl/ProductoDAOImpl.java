
package cl.duoc.aseomayoristamanagementsystem.dao.impl;

import cl.duoc.aseomayoristamanagementsystem.config.DatabaseConnection;
import cl.duoc.aseomayoristamanagementsystem.model.Producto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAOImpl {

    public List<Producto> listarActivos() throws SQLException {

        List<Producto> productos = new ArrayList<>();

        String sql = """
            SELECT p.id_producto, p.codigo, p.nombre, p.descripcion,
                   c.nombre AS categoria,
                   COALESCE(pr.razon_social, 'Sin proveedor') AS proveedor,
                   p.id_categoria, p.id_proveedor,
                   p.precio_compra, p.precio_venta,
                   p.stock, p.stock_minimo
            FROM productos p
            INNER JOIN categorias c ON p.id_categoria = c.id_categoria
            LEFT JOIN proveedores pr ON p.id_proveedor = pr.id_proveedor
            WHERE p.activo = 1
            ORDER BY p.nombre
            """;

        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int proveedorId = rs.getInt("id_proveedor");
                Integer idProveedor = rs.wasNull() ? null : proveedorId;

                productos.add(new Producto(
                        rs.getInt("id_producto"),
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getString("categoria"),
                        rs.getString("proveedor"),
                        rs.getInt("id_categoria"),
                        idProveedor,
                        rs.getDouble("precio_compra"),
                        rs.getDouble("precio_venta"),
                        rs.getInt("stock"),
                        rs.getInt("stock_minimo")
                ));
            }
        }

        return productos;
    }

    public void insertar(Producto p) throws SQLException {

        String sql = """
            INSERT INTO productos
            (codigo, nombre, descripcion, precio_compra, precio_venta,
             stock, stock_minimo, id_categoria, id_proveedor)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDescripcion());
            ps.setDouble(4, p.getPrecioCompra());
            ps.setDouble(5, p.getPrecioVenta());
            ps.setInt(6, p.getStock());
            ps.setInt(7, p.getStockMinimo());
            ps.setInt(8, p.getIdCategoria());

            if (p.getIdProveedor() == null) {
                ps.setNull(9, Types.INTEGER);
            } else {
                ps.setInt(9, p.getIdProveedor());
            }

            ps.executeUpdate();
        }
    }

    public void actualizar(Producto p) throws SQLException {

        String sql = """
            UPDATE productos
            SET codigo = ?, nombre = ?, descripcion = ?,
                precio_compra = ?, precio_venta = ?,
                stock = ?, stock_minimo = ?,
                id_categoria = ?, id_proveedor = ?
            WHERE id_producto = ?
            """;

        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDescripcion());
            ps.setDouble(4, p.getPrecioCompra());
            ps.setDouble(5, p.getPrecioVenta());
            ps.setInt(6, p.getStock());
            ps.setInt(7, p.getStockMinimo());
            ps.setInt(8, p.getIdCategoria());

            if (p.getIdProveedor() == null) {
                ps.setNull(9, Types.INTEGER);
            } else {
                ps.setInt(9, p.getIdProveedor());
            }

            ps.setInt(10, p.getIdProducto());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idProducto) throws SQLException {

        String sql = """
            UPDATE productos
            SET activo = 0
            WHERE id_producto = ?
            """;

        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idProducto);
            ps.executeUpdate();
        }
    }
}
