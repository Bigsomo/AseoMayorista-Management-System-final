package cl.duoc.aseomayoristamanagementsystem.model;

/** Datos mínimos del cliente que se muestran al registrar una venta. */
public record ClienteVenta(int id, String nombre, String rut) {

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
