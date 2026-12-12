package cl.duoc.aseomayoristamanagementsystem.repository;

import cl.duoc.aseomayoristamanagementsystem.dao.ReporteDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ReporteRepository {
    private final ReporteDAO dao;

    public ReporteRepository(ReporteDAO dao) {
        this.dao = dao;
    }

    public Map<String, Object> indicadores(LocalDate desde, LocalDate hasta) throws SQLException {
        return dao.indicadores(desde, hasta);
    }

    public List<Map<String, Object>> ventas(LocalDate desde, LocalDate hasta) throws SQLException {
        return dao.ventas(desde, hasta);
    }

    public List<Map<String, Object>> compras(LocalDate desde, LocalDate hasta) throws SQLException {
        return dao.compras(desde, hasta);
    }

    public List<Map<String, Object>> productosBajoMinimo() throws SQLException {
        return dao.productosBajoMinimo();
    }

    public List<Map<String, Object>> productosMasVendidos(LocalDate desde, LocalDate hasta)
            throws SQLException {
        return dao.productosMasVendidos(desde, hasta);
    }
}
