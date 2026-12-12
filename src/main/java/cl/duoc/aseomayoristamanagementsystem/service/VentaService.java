package cl.duoc.aseomayoristamanagementsystem.service;

import cl.duoc.aseomayoristamanagementsystem.dao.VentaDAO;
import cl.duoc.aseomayoristamanagementsystem.model.ClienteVenta;
import cl.duoc.aseomayoristamanagementsystem.model.ItemVenta;
import cl.duoc.aseomayoristamanagementsystem.model.ProductoVenta;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

public class VentaService {
    private static final Set<String> DOCUMENTOS = Set.of("BOLETA", "FACTURA");
    private static final Set<String> PAGOS = Set.of("EFECTIVO", "TARJETA");

    private final VentaDAO dao;

    public VentaService(VentaDAO dao) {
        this.dao = dao;
    }

    public List<ProductoVenta> productos() throws SQLException {
        return dao.listarProductosDisponibles();
    }

    public List<ClienteVenta> clientes() throws SQLException {
        return dao.listarClientesActivos();
    }

    public int confirmar(
            Integer idCliente,
            int idUsuario,
            List<ItemVenta> items,
            String tipoDocumento,
            String metodoPago
    ) throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("Sesión de usuario inválida.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Agregue productos antes de confirmar.");
        }
        if (!DOCUMENTOS.contains(tipoDocumento)) {
            throw new IllegalArgumentException("Seleccione boleta o factura.");
        }
        if (!PAGOS.contains(metodoPago)) {
            throw new IllegalArgumentException("Seleccione efectivo o tarjeta.");
        }
        if ("FACTURA".equals(tipoDocumento) && idCliente == null) {
            throw new IllegalArgumentException("Para emitir una factura debe seleccionar un cliente registrado con RUT.");
        }

        return dao.registrarVenta(idCliente, idUsuario, items, tipoDocumento, metodoPago);
    }
}
