package cl.duoc.aseomayoristamanagementsystem.model;

public class Usuario {
    private final int id;
    private final String nombre, username, rol, passwordHash;
    private final boolean activo;
    public Usuario(int id, String nombre, String username, String rol, String passwordHash) {
        this(id,nombre,username,rol,passwordHash,true);
    }
    public Usuario(int id, String nombre, String username, String rol, String passwordHash, boolean activo) {
        this.id=id; this.nombre=nombre; this.username=username; this.rol=rol; this.passwordHash=passwordHash; this.activo=activo;
    }
    public int getId(){return id;} public String getNombre(){return nombre;} public String getUsername(){return username;}
    public String getRol(){return rol;} public String getPasswordHash(){return passwordHash;} public boolean isActivo(){return activo;}
}
