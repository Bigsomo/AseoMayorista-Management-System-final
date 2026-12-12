
package cl.duoc.aseomayoristamanagementsystem.dao;

import cl.duoc.aseomayoristamanagementsystem.model.ClienteVenta;
import cl.duoc.aseomayoristamanagementsystem.model.ItemVenta;
import cl.duoc.aseomayoristamanagementsystem.model.ProductoVenta;

import java.sql.SQLException;
import java.util.List;

public interface VentaDAO extends EntidadDAO {

    List<ProductoVenta> listarProductosDisponibles() throws SQLException;

    List<ClienteVenta> listarClientesActivos() throws SQLException;

    int registrarVenta(
            Integer idCliente,
            int idUsuario,
            List<ItemVenta> items,
            String tipoDocumento,
            String metodoPago
    ) throws SQLException;

    void anularVenta(int idVenta, int idUsuario) throws SQLException;
}
