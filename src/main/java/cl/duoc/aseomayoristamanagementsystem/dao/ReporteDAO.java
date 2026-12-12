package cl.duoc.aseomayoristamanagementsystem.dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReporteDAO {
    Map<String, Object> indicadores(LocalDate desde, LocalDate hasta) throws SQLException;
    List<Map<String, Object>> ventas(LocalDate desde, LocalDate hasta) throws SQLException;
    List<Map<String, Object>> compras(LocalDate desde, LocalDate hasta) throws SQLException;
    List<Map<String, Object>> productosBajoMinimo() throws SQLException;
    List<Map<String, Object>> productosMasVendidos(LocalDate desde, LocalDate hasta) throws SQLException;
}
