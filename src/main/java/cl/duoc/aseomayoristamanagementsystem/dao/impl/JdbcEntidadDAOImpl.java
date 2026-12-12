package cl.duoc.aseomayoristamanagementsystem.dao.impl;
import cl.duoc.aseomayoristamanagementsystem.config.DatabaseConnection; import cl.duoc.aseomayoristamanagementsystem.dao.EntidadDAO; import cl.duoc.aseomayoristamanagementsystem.model.Registro;
import java.sql.*; import java.util.*;
public abstract class JdbcEntidadDAOImpl implements EntidadDAO {
 protected abstract String tabla(); protected abstract String columnaId();
 public List<Registro> listar() throws SQLException {String sql="SELECT * FROM "+tabla()+" ORDER BY "+columnaId()+" DESC"; List<Registro> out=new ArrayList<>(); try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql);ResultSet r=p.executeQuery()){ResultSetMetaData m=r.getMetaData();while(r.next()){Map<String,Object> row=new LinkedHashMap<>();for(int i=1;i<=m.getColumnCount();i++)row.put(m.getColumnLabel(i),r.getObject(i));out.add(new Registro(row));}}return out;}
 public void insertar(Map<String,Object>d)throws SQLException{ejecutarEscritura("INSERT",0,d);}
 public void actualizar(int id,Map<String,Object>d)throws SQLException{ejecutarEscritura("UPDATE",id,d);}
 private void ejecutarEscritura(String op,int id,Map<String,Object>d)throws SQLException{if(d.isEmpty())throw new SQLException("No hay datos para guardar");for(String k:d.keySet())if(!k.matches("[a-zA-Z_][a-zA-Z0-9_]*"))throw new SQLException("Columna no válida");String cols=String.join(",",d.keySet());String marks=String.join(",",Collections.nCopies(d.size(),"?"));String sql=op.equals("INSERT")?"INSERT INTO "+tabla()+" ("+cols+") VALUES ("+marks+")":"UPDATE "+tabla()+" SET "+String.join(",",d.keySet().stream().map(k->k+"=?").toList())+" WHERE "+columnaId()+"=?";try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){int i=1;for(Object v:d.values())p.setObject(i++,v);if(op.equals("UPDATE"))p.setInt(i,id);p.executeUpdate();}}
 public void eliminar(int id)throws SQLException{try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM "+tabla()+" WHERE "+columnaId()+"=?")){p.setInt(1,id);p.executeUpdate();}}

    public abstract List<Registro> listarMovimientos() throws SQLException;
}
