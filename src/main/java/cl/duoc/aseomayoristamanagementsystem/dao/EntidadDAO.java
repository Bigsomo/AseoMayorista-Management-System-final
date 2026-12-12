package cl.duoc.aseomayoristamanagementsystem.dao;
import cl.duoc.aseomayoristamanagementsystem.model.Registro; import java.sql.SQLException; import java.util.List; import java.util.Map;
public interface EntidadDAO { List<Registro> listar()
        throws SQLException;
    void insertar(Map<String,Object> datos)
            throws SQLException;
    void actualizar(int id,Map<String,Object> datos)
            throws SQLException;
    void eliminar(int id)
            throws SQLException;
}

