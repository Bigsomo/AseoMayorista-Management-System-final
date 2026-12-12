
package cl.duoc.aseomayoristamanagementsystem.controller;

import cl.duoc.aseomayoristamanagementsystem.dao.CompraDAO;
import cl.duoc.aseomayoristamanagementsystem.dao.impl.CompraDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.dao.impl.ProveedorDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.dao.impl.ProductoDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.model.Producto;
import cl.duoc.aseomayoristamanagementsystem.model.Registro;
import cl.duoc.aseomayoristamanagementsystem.model.Sesion;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormularioCompraController {

    private final CompraDAOImpl compraDAO = new CompraDAOImpl();
    private final ProveedorDAOImpl proveedorDAO = new ProveedorDAOImpl();
    private final ProductoDAOImpl productoDAO = new ProductoDAOImpl();

    @FXML private ComboBox<Registro> proveedorCombo;
    @FXML private ComboBox<Producto> productoCombo;

    @FXML private TextField cantidadField;
    @FXML private TextField precioField;

    @FXML private TableView<DetalleFila> tablaDetalle;

    @FXML private TableColumn<DetalleFila, String> colCodigo;
    @FXML private TableColumn<DetalleFila, String> colProducto;
    @FXML private TableColumn<DetalleFila, Integer> colCantidad;
    @FXML private TableColumn<DetalleFila, BigDecimal> colPrecio;
    @FXML private TableColumn<DetalleFila, BigDecimal> colSubtotal;

    @FXML private Label totalLabel;

    private final ObservableList<DetalleFila> detalles =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarTabla();
        cargarProveedores();
        cargarProductos();

        productoCombo.setOnAction(e -> actualizarPrecio());

        actualizarTotal();
    }

    private void configurarTabla() {

        colCodigo.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getCodigo()));

        colProducto.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getNombre()));

        colCantidad.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getCantidad()));

        colPrecio.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getPrecio()));

        colSubtotal.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getSubtotal()));

        tablaDetalle.setItems(detalles);
    }

    private void cargarProveedores() {

        try {

            List<Registro> proveedores =
                    proveedorDAO.listarProveedoresActivos();

            proveedorCombo.setItems(
                    FXCollections.observableArrayList(proveedores));

            proveedorCombo.setCellFactory(lista -> new ListCell<>() {

                @Override
                protected void updateItem(Registro item, boolean empty) {
                    super.updateItem(item, empty);

                    setText(empty || item == null
                            ? null
                            : String.valueOf(item.get("razon_social")));
                }
            });

            proveedorCombo.setButtonCell(new ListCell<>() {

                @Override
                protected void updateItem(Registro item, boolean empty) {
                    super.updateItem(item, empty);

                    setText(empty || item == null
                            ? null
                            : String.valueOf(item.get("razon_social")));
                }
            });

        } catch (SQLException e) {
            mostrarError("Error al cargar proveedores", e);
        }
    }

    private void cargarProductos() {

        try {

            List<Producto> productos = productoDAO.listarActivos();

            productoCombo.setItems(
                    FXCollections.observableArrayList(productos));

        } catch (SQLException e) {
            mostrarError("Error al cargar productos", e);
        }
    }

    private void actualizarPrecio() {

        Producto producto = productoCombo.getValue();

        if (producto != null) {
            precioField.setText(
                    String.valueOf(producto.getPrecioCompra()));
        }
    }

    @FXML
    private void agregarProducto() {

        Producto producto = productoCombo.getValue();

        if (producto == null) {
            mostrarAlerta("Validación",
                    "Seleccione un producto.");
            return;
        }

        // Evitar productos duplicados en el detalle.
        boolean existe = detalles.stream()
                .anyMatch(d ->
                        d.getIdProducto() == producto.getIdProducto());

        if (existe) {
            mostrarAlerta("Producto duplicado",
                    "Este producto ya está agregado. "
                            + "Si necesita modificar la cantidad, "
                            + "elimine el detalle y agréguelo nuevamente.");
            return;
        }

        try {

            int cantidad = Integer.parseInt(
                    cantidadField.getText().trim());

            BigDecimal precio = new BigDecimal(
                    precioField.getText().trim().replace(",", "."));

            if (cantidad <= 0 || precio.compareTo(BigDecimal.ZERO) <= 0) {
                mostrarAlerta("Datos incorrectos",
                        "La cantidad y el precio deben ser mayores que cero.");
                return;
            }

            precio = precio.setScale(2, RoundingMode.HALF_UP);

            DetalleFila detalle = new DetalleFila(
                    producto.getIdProducto(),
                    producto.getCodigo(),
                    producto.getNombre(),
                    cantidad,
                    precio
            );

            detalles.add(detalle);

            actualizarTotal();

            cantidadField.clear();
            productoCombo.getSelectionModel().clearSelection();
            precioField.clear();

        } catch (NumberFormatException e) {

            mostrarAlerta("Datos incorrectos",
                    "Ingrese una cantidad entera y un precio válido.");
        }
    }

    @FXML
    private void registrarCompra() {

        Registro proveedor = proveedorCombo.getValue();

        if (proveedor == null) {
            mostrarAlerta("Validación",
                    "Seleccione un proveedor.");
            return;
        }

        if (detalles.isEmpty()) {
            mostrarAlerta("Validación",
                    "Agregue al menos un producto.");
            return;
        }

        if (Sesion.getUsuario() == null) {
            mostrarAlerta("Sesión",
                    "No se encontró un usuario activo.");
            return;
        }

        try {

            int idProveedor = ((Number)
                    proveedor.get("id_proveedor")).intValue();

            int idUsuario = Sesion.getUsuario().getId();

            List<CompraDAO.DetalleCompra> listaDetalles =
                    new ArrayList<>();

            for (DetalleFila detalle : detalles) {

                listaDetalles.add(
                        new CompraDAO.DetalleCompra(
                                detalle.getIdProducto(),
                                detalle.getCantidad(),
                                detalle.getPrecio()
                        )
                );
            }

            int idCompra = compraDAO.registrarCompra(
                    idProveedor,
                    idUsuario,
                    listaDetalles
            );

            Alert alerta = new Alert(Alert.AlertType.INFORMATION);

            alerta.setTitle("Compra registrada");
            alerta.setHeaderText("Operación exitosa");
            alerta.setContentText(
                    "La compra N° " + idCompra
                            + " fue registrada correctamente."
            );

            alerta.showAndWait();

            cerrarVentana();

        } catch (Exception e) {
            mostrarError("Error al registrar compra", e);
        }
    }

    private void actualizarTotal() {

        BigDecimal total = detalles.stream()
                .map(DetalleFila::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        totalLabel.setText(
                "$" + total.setScale(2, RoundingMode.HALF_UP)
        );
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {

        if (totalLabel != null && totalLabel.getScene() != null) {

            Stage ventana = (Stage) totalLabel
                    .getScene()
                    .getWindow();

            ventana.close();
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.WARNING);

        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }

    private void mostrarError(String titulo, Exception e) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(
                e.getMessage() != null
                        ? e.getMessage()
                        : "Ocurrió un error inesperado."
        );

        alerta.showAndWait();
    }

    public static class DetalleFila {

        private final int idProducto;
        private final String codigo;
        private final String nombre;
        private final int cantidad;
        private final BigDecimal precio;
        private final BigDecimal subtotal;

        public DetalleFila(
                int idProducto,
                String codigo,
                String nombre,
                int cantidad,
                BigDecimal precio) {

            this.idProducto = idProducto;
            this.codigo = codigo;
            this.nombre = nombre;
            this.cantidad = cantidad;
            this.precio = precio;

            this.subtotal = precio.multiply(
                    BigDecimal.valueOf(cantidad)
            );
        }

        public int getIdProducto() {
            return idProducto;
        }

        public String getCodigo() {
            return codigo;
        }

        public String getNombre() {
            return nombre;
        }

        public int getCantidad() {
            return cantidad;
        }

        public BigDecimal getPrecio() {
            return precio;
        }

        public BigDecimal getSubtotal() {
            return subtotal;
        }
    }
}
