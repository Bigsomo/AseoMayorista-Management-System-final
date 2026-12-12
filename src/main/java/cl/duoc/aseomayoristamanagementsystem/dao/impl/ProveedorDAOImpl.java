
package cl.duoc.aseomayoristamanagementsystem.dao.impl;

import cl.duoc.aseomayoristamanagementsystem.config.DatabaseConnection;
import cl.duoc.aseomayoristamanagementsystem.dao.ProveedorDAO;
import cl.duoc.aseomayoristamanagementsystem.model.Registro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProveedorDAOImpl extends JdbcEntidadDAOImpl implements ProveedorDAO {

    @Override
    protected String tabla() {
        return "proveedores";
    }

    @Override
    protected String columnaId() {
        return "id_proveedor";
    }

    @Override
    public List<Registro> listarMovimientos() throws SQLException {
        return List.of();
    }

    public List<Registro> listarProveedoresActivos() throws SQLException {

        List<Registro> proveedores = new ArrayList<>();

        String sql = """
            SELECT id_proveedor, rut, razon_social,
                   telefono, email, direccion, activo
            FROM proveedores
            WHERE activo = 1
            ORDER BY razon_social
        """;

        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> fila = new LinkedHashMap<>();

                fila.put("id_proveedor", rs.getInt("id_proveedor"));
                fila.put("rut", rs.getString("rut"));
                fila.put("razon_social", rs.getString("razon_social"));
                fila.put("telefono", rs.getString("telefono"));
                fila.put("email", rs.getString("email"));
                fila.put("direccion", rs.getString("direccion"));
                fila.put("activo", rs.getBoolean("activo"));

                proveedores.add(new Registro(fila));
            }
        }

        return proveedores;
    }
}
