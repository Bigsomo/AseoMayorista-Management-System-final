package cl.duoc.aseomayoristamanagementsystem.dao;

import cl.duoc.aseomayoristamanagementsystem.model.Usuario;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface UsuarioDAO {
    Optional<Usuario> buscarPorUsername(String username) throws SQLException;
    boolean existeUsuarios() throws SQLException;
    void crearAdminInicial(String hash) throws SQLException;
    List<Usuario> listarTodos() throws SQLException;
    void crear(String nombre, String username, String passwordHash, String rol) throws SQLException;
    void actualizar(int id, String nombre, String username, String rol, String passwordHash) throws SQLException;
    void cambiarEstado(int id, boolean activo) throws SQLException;
}
