package cl.duoc.aseomayoristamanagementsystem.dao.impl;

import cl.duoc.aseomayoristamanagementsystem.config.DatabaseConnection;
import cl.duoc.aseomayoristamanagementsystem.dao.UsuarioDAO;
import cl.duoc.aseomayoristamanagementsystem.model.Usuario;
import java.sql.*;
import java.util.*;

public class UsuarioDAOImpl implements UsuarioDAO
{
    private Usuario map(ResultSet r) throws SQLException
    {
        return new Usuario(r.getInt("id_usuario"),
                r.getString("nombre"),
                r.getString("username"),
                r.getString("rol"),
                r.getString("password_hash"),
                r.getBoolean("activo"));
    }
    public Optional<Usuario> buscarPorUsername(String u)throws SQLException
    {
        String q="SELECT * FROM usuarios WHERE username=? AND activo=1";
        try
                (Connection c=DatabaseConnection.getConnection();
                PreparedStatement p=c.prepareStatement(q))
        {
            p.setString(1,u);
            try
                    (ResultSet r=p.executeQuery())
            {
                return r.next()?Optional.of(map(r)):Optional.empty();
            }
        }
    }
    public boolean existeUsuarios()
            throws SQLException
    {
        try(Connection c=DatabaseConnection.getConnection();
            Statement s=c.createStatement();
            ResultSet r=s.executeQuery("SELECT COUNT(*) FROM usuarios"))
        {
            r.next();return r.getInt(1)>0;
        }
    }
    public void crearAdminInicial(String h)throws SQLException
    {
        String q="INSERT INTO usuarios(nombre,username,password_hash,rol,activo) VALUES('Administrador','admin',?,'ADMIN',1)";
        try
                (Connection c=DatabaseConnection.getConnection();
                PreparedStatement p=c.prepareStatement(q))
        {
            p.setString(1,h);
            p.executeUpdate();
        }
    }
    public List<Usuario> listarTodos()
            throws SQLException
    {
        List<Usuario> out=new ArrayList<>();
        try
                (Connection c=DatabaseConnection.getConnection();
                PreparedStatement p=c.prepareStatement("SELECT * FROM usuarios ORDER BY id_usuario DESC");
                ResultSet r=p.executeQuery())
        {
            while(r.next())out.add(map(r));
        }
        return out;
    }
    public void crear(String n,String u,String h,String rol)
            throws SQLException
    {
        String q="INSERT INTO usuarios(nombre,username,password_hash,rol,activo) VALUES(?,?,?,?,1)";
        try
                (Connection c=DatabaseConnection.getConnection();
                PreparedStatement p=c.prepareStatement(q))
        {
            p.setString(1,n);
            p.setString(2,u);
            p.setString(3,h);
            p.setString(4,rol);
            p.executeUpdate();
        }
    }
    public void actualizar(int id,String n,String u,String rol,String h)
            throws SQLException
    {
        String q=(h==null||h.isBlank())?"UPDATE usuarios SET nombre=?,username=?,rol=? WHERE id_usuario=?":"UPDATE usuarios SET nombre=?,username=?,rol=?,password_hash=? WHERE id_usuario=?";
        try
                (Connection c=DatabaseConnection.getConnection();
                PreparedStatement p=c.prepareStatement(q))
        {
            p.setString(1,n);
            p.setString(2,u);
            p.setString(3,rol);
            if(h==null||h.isBlank())p.setInt(4,id);
            else
            {
                p.setString(4,h);
                p.setInt(5,id);
            }
            if(p.executeUpdate()==0)
                throw new SQLException("No se encontró el usuario seleccionado.");
        }
    }
    public void cambiarEstado(int id,boolean activo)throws SQLException
    {
        try
                (Connection c=DatabaseConnection.getConnection())
        {
            if(!activo)
            {
                try
                        (PreparedStatement check=c.prepareStatement("SELECT username FROM usuarios WHERE id_usuario=?"))
                {
                    check.setInt(1,id);
                    try
                            (ResultSet r=check.executeQuery())
                    {
                        if(r.next()&&"admin".equalsIgnoreCase(r.getString(1)))
                            throw new SQLException("No se puede desactivar el administrador inicial.");
                    }
                }
            }
            try
                    (PreparedStatement p=c.prepareStatement("UPDATE usuarios SET activo=? WHERE id_usuario=?"))
            {
                p.setBoolean(1,activo);
                p.setInt(2,id);p.executeUpdate();
            }
        }
    }
}
