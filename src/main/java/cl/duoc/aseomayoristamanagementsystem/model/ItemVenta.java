package cl.duoc.aseomayoristamanagementsystem.model;

import java.math.BigDecimal;

/** Representa una línea del carrito de ventas. */
public class ItemVenta {

    private final ProductoVenta producto;
    private int cantidad;

    public ItemVenta(ProductoVenta producto, int cantidad) {
        if (producto == null) {
            throw new IllegalArgumentException("Debe seleccionar un producto.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }

        this.producto = producto;
        this.cantidad = cantidad;
    }

    public ProductoVenta getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecio() {
        return producto.precio();
    }

    public BigDecimal getSubtotal() {
        return getPrecio().multiply(BigDecimal.valueOf(cantidad));
    }
}
