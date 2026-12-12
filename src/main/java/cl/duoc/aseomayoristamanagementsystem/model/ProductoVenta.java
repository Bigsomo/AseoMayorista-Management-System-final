package cl.duoc.aseomayoristamanagementsystem.model;

import java.math.BigDecimal;

/** Producto disponible para agregar al detalle de una venta. */
public record ProductoVenta(
        int id,
        String codigo,
        String nombre,
        BigDecimal precio,
        int stock
) {

    @Override
    public String toString() {
        return codigo + " - " + nombre + " | $" + precio + " | Stock: " + stock;
    }
}
