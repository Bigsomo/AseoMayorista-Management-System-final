
package cl.duoc.aseomayoristamanagementsystem.controller;

import cl.duoc.aseomayoristamanagementsystem.dao.impl.VentaDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.model.ClienteVenta;
import cl.duoc.aseomayoristamanagementsystem.model.ItemVenta;
import cl.duoc.aseomayoristamanagementsystem.model.ProductoVenta;
import cl.duoc.aseomayoristamanagementsystem.model.Sesion;
import cl.duoc.aseomayoristamanagementsystem.service.VentaService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class VentasController {

    @FXML private ComboBox<ClienteVenta> clienteCombo;
    @FXML private ComboBox<ProductoVenta> productoCombo;
    @FXML private ComboBox<String> tipoDocumentoCombo;
    @FXML private ComboBox<String> metodoPagoCombo;

    @FXML private TextField cantidadField;

    @FXML private TableView<ItemVenta> tablaDetalle;

    @FXML private TableColumn<ItemVenta, String> colCodigo;
    @FXML private TableColumn<ItemVenta, String> colProducto;
    @FXML private TableColumn<ItemVenta, Number> colCantidad;
    @FXML private TableColumn<ItemVenta, String> colPrecio;
    @FXML private TableColumn<ItemVenta, String> colSubtotal;

    @FXML private Label totalLabel;
    @FXML private Label estadoLabel;

    @FXML private Button agregarButton;
    @FXML private Button quitarButton;
    @FXML private Button vaciarButton;
    @FXML private Button actualizarButton;
    @FXML private Button confirmarButton;

    private final VentaService service =
            new VentaService(new VentaDAOImpl());

    private final ObservableList<ItemVenta> carrito =
            FXCollections.observableArrayList();

    private final NumberFormat moneda =
            NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
    private Sesion Sesion;

    @FXML
    public void initialize() {

        try {
            configurarTabla();
            configurarCombos();

            tablaDetalle.setItems(carrito);

            carrito.addListener(
                    (javafx.collections.ListChangeListener<ItemVenta>)
                            change -> actualizarTotal()
            );

            boolean autorizado =
                    Sesion.tieneRol("ADMIN", "VENDEDOR");

            bloquearControles(!autorizado);

            if (!autorizado) {
                estado("No tienes permisos para utilizar el módulo de ventas.");
                return;
            }

            cargarCombos();
            actualizarTotal();

            estado("Módulo de ventas listo.");

        } catch (Exception e) {
            e.printStackTrace();
            estado("Error al inicializar ventas: " + e.getMessage());
            mostrarError("Error al inicializar el módulo", e);
        }
    }

    private void configurarTabla() {

        colCodigo.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getProducto().codigo()
                )
        );

        colProducto.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getProducto().nombre()
                )
        );

        colCantidad.setCellValueFactory(cell ->
                new SimpleIntegerProperty(
                        cell.getValue().getCantidad()
                )
        );

        colPrecio.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        moneda.format(cell.getValue().getPrecio())
                )
        );

        colSubtotal.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        moneda.format(cell.getValue().getSubtotal())
                )
        );
    }

    private void configurarCombos() {

        tipoDocumentoCombo.setItems(
                FXCollections.observableArrayList(
                        "BOLETA",
                        "FACTURA"
                )
        );

        metodoPagoCombo.setItems(
                FXCollections.observableArrayList(
                        "EFECTIVO",
                        "TARJETA"
                )
        );

        tipoDocumentoCombo.getSelectionModel().selectFirst();
        metodoPagoCombo.getSelectionModel().selectFirst();

        productoCombo.setConverter(new StringConverter<>() {

            @Override
            public String toString(ProductoVenta producto) {
                if (producto == null) return "";

                return producto.codigo() + " - "
                        + producto.nombre()
                        + " | Stock: " + producto.stock()
                        + " | " + moneda.format(producto.precio());
            }

            @Override
            public ProductoVenta fromString(String texto) {
                return null;
            }
        });

        clienteCombo.setConverter(new StringConverter<>() {

            @Override
            public String toString(ClienteVenta cliente) {
                if (cliente == null) return "";

                return cliente.nombre() + " - " + cliente.rut();
            }

            @Override
            public ClienteVenta fromString(String texto) {
                return null;
            }
        });
    }

    private void cargarCombos() throws SQLException {

        List<ProductoVenta> productos = service.productos();
        List<ClienteVenta> clientes = service.clientes();

        productoCombo.setItems(
                FXCollections.observableArrayList(productos)
        );

        clienteCombo.setItems(
                FXCollections.observableArrayList(clientes)
        );

        estado("Productos y clientes cargados correctamente.");
    }

    @FXML
    public void agregar() {

        if (!Sesion.tieneRol("ADMIN", "VENDEDOR")) {
            estado("No tienes permisos para agregar productos.");
            return;
        }

        ProductoVenta producto =
                productoCombo.getSelectionModel().getSelectedItem();

        if (producto == null) {
            alerta("Selecciona un producto.");
            return;
        }

        int cantidad;

        try {
            cantidad = Integer.parseInt(cantidadField.getText().trim());

            if (cantidad <= 0) {
                alerta("La cantidad debe ser mayor que cero.");
                return;
            }

        } catch (NumberFormatException e) {
            alerta("Ingresa una cantidad válida.");
            return;
        }

        ItemVenta existente = buscarItem(producto.id());

        int cantidadFinal = cantidad;

        if (existente != null) {
            cantidadFinal += existente.getCantidad();
        }

        if (cantidadFinal > producto.stock()) {
            alerta("Stock insuficiente. Disponible: " + producto.stock());
            return;
        }

        if (existente != null) {
            existente.setCantidad(cantidadFinal);
        } else {
            carrito.add(new ItemVenta(producto, cantidad));
        }

        tablaDetalle.refresh();

        productoCombo.getSelectionModel().clearSelection();
        cantidadField.setText("1");

        estado("Producto agregado correctamente.");
    }

    private ItemVenta buscarItem(int idProducto) {

        for (ItemVenta item : carrito) {
            if (item.getProducto().id() == idProducto) {
                return item;
            }
        }

        return null;
    }

    @FXML
    public void quitar() {

        ItemVenta seleccionado =
                tablaDetalle.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            alerta("Selecciona un producto de la tabla.");
            return;
        }

        carrito.remove(seleccionado);

        estado("Producto eliminado del carrito.");
    }

    @FXML
    public void vaciar() {

        if (carrito.isEmpty()) {
            alerta("El carrito ya está vacío.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Vaciar carrito");
        confirmacion.setHeaderText("¿Deseas eliminar todos los productos?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            carrito.clear();

            estado("Carrito vacío.");
        }
    }

    @FXML
    public void actualizar() {

        if (!Sesion.tieneRol("ADMIN", "VENDEDOR")) {
            alerta("No tienes permisos para actualizar.");
            return;
        }

        try {
            cargarCombos();
            estado("Información actualizada correctamente.");

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarError("No se pudieron actualizar los datos", e);
        }
    }

    @FXML
    public void confirmar() {

        if (!Sesion.tieneRol("ADMIN", "VENDEDOR")) {
            alerta("No tienes permisos para confirmar ventas.");
            return;
        }

        if (carrito.isEmpty()) {
            alerta("Agrega productos antes de confirmar la venta.");
            return;
        }

        ClienteVenta cliente =
                clienteCombo.getSelectionModel().getSelectedItem();

        if (cliente == null) {
            alerta("Selecciona un cliente.");
            return;
        }

        String documento = tipoDocumentoCombo.getValue();
        String pago = metodoPagoCombo.getValue();

        if (documento == null || pago == null) {
            alerta("Selecciona el documento y el método de pago.");
            return;
        }

        if (Sesion.getUsuario() == null) {
            alerta("No existe una sesión de usuario activa.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Confirmar venta");
        confirmacion.setHeaderText("¿Deseas registrar esta venta?");
        confirmacion.setContentText(
                "Cliente: " + cliente.nombre()
                        + "\nDocumento: " + documento
                        + "\nMétodo de pago: " + pago
                        + "\nTotal: " + moneda.format(calcularTotal())
        );

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        try {

            int idVenta = service.confirmar(
                    cliente.id(),
                    Sesion.getUsuario().getId(),
                    List.copyOf(carrito),
                    documento,
                    pago
            );

            carrito.clear();

            cargarCombos();

            estado("Venta registrada correctamente. Número: " + idVenta);

            Alert exito = new Alert(Alert.AlertType.INFORMATION);

            exito.setTitle("Venta registrada");
            exito.setHeaderText("La venta fue registrada correctamente.");
            exito.setContentText("Número de venta: " + idVenta);

            exito.showAndWait();

        } catch (SQLException e) {

            e.printStackTrace();

            mostrarError(
                    "No se pudo registrar la venta. Verifica el stock y la conexión.",
                    e
            );
        }
    }

    private BigDecimal calcularTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (ItemVenta item : carrito) {
            total = total.add(item.getSubtotal());
        }

        return total;
    }

    private void actualizarTotal() {

        if (totalLabel != null) {
            totalLabel.setText(
                    "TOTAL: " + moneda.format(calcularTotal())
            );
        }
    }

    private void bloquearControles(boolean bloquear) {

        clienteCombo.setDisable(bloquear);
        productoCombo.setDisable(bloquear);
        tipoDocumentoCombo.setDisable(bloquear);
        metodoPagoCombo.setDisable(bloquear);

        cantidadField.setDisable(bloquear);

        agregarButton.setDisable(bloquear);
        quitarButton.setDisable(bloquear);
        vaciarButton.setDisable(bloquear);
        actualizarButton.setDisable(bloquear);
        confirmarButton.setDisable(bloquear);

        tablaDetalle.setDisable(bloquear);
    }

    private void estado(String mensaje) {

        if (estadoLabel != null) {
            estadoLabel.setText(mensaje);
        }

        System.out.println("[VENTAS] " + mensaje);
    }

    private void alerta(String mensaje) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("Módulo de ventas");
        alert.setHeaderText("Atención");
        alert.setContentText(mensaje);

        alert.showAndWait();
    }

    private void mostrarError(String mensaje, Exception e) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Error en ventas");
        alert.setHeaderText(mensaje);
        alert.setContentText(
                e.getMessage() == null
                        ? "Error desconocido."
                        : e.getMessage()
        );

        alert.showAndWait();
    }
}
