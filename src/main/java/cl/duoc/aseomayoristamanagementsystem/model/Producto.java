
package cl.duoc.aseomayoristamanagementsystem.model;

public class Producto {

    private int idProducto;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String categoria;
    private String proveedor;
    private int idCategoria;
    private Integer idProveedor;
    private double precioCompra;
    private double precioVenta;
    private int stock;
    private int stockMinimo;

    public Producto(
            int idProducto,
            String codigo,
            String nombre,
            String descripcion,
            String categoria,
            String proveedor,
            int idCategoria,
            Integer idProveedor,
            double precioCompra,
            double precioVenta,
            int stock,
            int stockMinimo) {

        this.idProducto = idProducto;
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.proveedor = proveedor;
        this.idCategoria = idCategoria;
        this.idProveedor = idProveedor;
        this.precioCompra = precioCompra;
        this.precioVenta = precioVenta;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
    }

    public int getIdProducto() { return idProducto; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public String getCategoria() { return categoria; }
    public String getProveedor() { return proveedor; }
    public int getIdCategoria() { return idCategoria; }
    public Integer getIdProveedor() { return idProveedor; }
    public double getPrecioCompra() { return precioCompra; }
    public double getPrecioVenta() { return precioVenta; }
    public int getStock() { return stock; }
    public int getStockMinimo() { return stockMinimo; }

    @Override
    public String toString() {
        return nombre;
    }
}
