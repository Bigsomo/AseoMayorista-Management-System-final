package cl.duoc.aseomayoristamanagementsystem.service;

import cl.duoc.aseomayoristamanagementsystem.repository.ReporteRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ReporteService {
    private final ReporteRepository repository;

    public ReporteService(ReporteRepository repository) {
        this.repository = repository;
    }

    public Map<String, Object> indicadores(LocalDate desde, LocalDate hasta) throws SQLException {
        return repository.indicadores(desde, hasta);
    }

    public List<Map<String, Object>> ventas(LocalDate desde, LocalDate hasta) throws SQLException {
        return repository.ventas(desde, hasta);
    }

    public List<Map<String, Object>> compras(LocalDate desde, LocalDate hasta) throws SQLException {
        return repository.compras(desde, hasta);
    }

    public List<Map<String, Object>> productosBajoMinimo() throws SQLException {
        return repository.productosBajoMinimo();
    }

    public List<Map<String, Object>> productosMasVendidos(LocalDate desde, LocalDate hasta)
            throws SQLException {
        return repository.productosMasVendidos(desde, hasta);
    }
}
