package cl.duoc.aseomayoristamanagementsystem.service;
import cl.duoc.aseomayoristamanagementsystem.dao.UsuarioDAO;
import cl.duoc.aseomayoristamanagementsystem.model.Usuario;
import cl.duoc.aseomayoristamanagementsystem.security.PasswordUtil;
import java.sql.SQLException; import java.util.List;
public class UsuarioService {
 private final UsuarioDAO dao; public UsuarioService(UsuarioDAO dao){this.dao=dao;}
 public List<Usuario> listar()throws SQLException{return dao.listarTodos();}
 public void crear(String nombre,String username,String password,String rol)throws SQLException{validar(nombre,username,rol);if(password==null||password.length()<8)throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres.");dao.crear(nombre.trim(),username.trim(),PasswordUtil.hash(password),rol);}
 public void actualizar(int id,String nombre,String username,String password,String rol)throws SQLException{validar(nombre,username,rol);if(password!=null&&!password.isBlank()&&password.length()<8)throw new IllegalArgumentException("La nueva contraseña debe tener al menos 8 caracteres.");dao.actualizar(id,nombre.trim(),username.trim(),rol,password==null||password.isBlank()?null:PasswordUtil.hash(password));}
 public void cambiarEstado(int id,boolean activo)throws SQLException{dao.cambiarEstado(id,activo);}
 private void validar(String n,String u,String r){if(n==null||n.isBlank()||u==null||u.isBlank())throw new IllegalArgumentException("Nombre y usuario son obligatorios.");if(!List.of("ADMIN","VENDEDOR","BODEGA").contains(r))throw new IllegalArgumentException("Rol no válido.");}
}
