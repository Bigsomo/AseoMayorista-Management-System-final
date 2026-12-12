
package cl.duoc.aseomayoristamanagementsystem.dao;

import cl.duoc.aseomayoristamanagementsystem.model.Registro;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public interface CompraDAO extends EntidadDAO {
    void anularCompra(int idCompra) throws SQLException;
    List<Registro> listarCompras() throws SQLException;

    Registro buscarCompra(int idCompra) throws SQLException;

    int registrarCompra(
            int idProveedor,
            int idUsuario,
            List<DetalleCompra> detalles
    ) throws SQLException;

    class DetalleCompra {

        private final int idProducto;
        private final int cantidad;
        private final BigDecimal precioUnitario;

        public DetalleCompra(
                int idProducto,
                int cantidad,
                BigDecimal precioUnitario
        ) {
            this.idProducto = idProducto;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
        }

        public int getIdProducto() {
            return idProducto;
        }

        public int getCantidad() {
            return cantidad;
        }

        public BigDecimal getPrecioUnitario() {
            return precioUnitario;
        }
    }
}
