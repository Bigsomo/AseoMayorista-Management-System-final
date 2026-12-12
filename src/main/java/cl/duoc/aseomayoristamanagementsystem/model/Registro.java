package cl.duoc.aseomayoristamanagementsystem.model;
import java.util.LinkedHashMap; import java.util.Map;
/** Registro flexible para las vistas CRUD. Las columnas corresponden al esquema SQL. */
public class Registro { private final Map<String,Object> valores=new LinkedHashMap<>(); public Registro(){} public Registro(Map<String,Object> v){valores.putAll(v);} public Map<String,Object> getValores(){return valores;} public Object get(String k){return valores.get(k);} public void set(String k,Object v){valores.put(k,v);} public int getId(){Object v=valores.values().stream().findFirst().orElse(0); return v instanceof Number n?n.intValue():0;} }
