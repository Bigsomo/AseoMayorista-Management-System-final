
package cl.duoc.aseomayoristamanagementsystem.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class FormularioProductoController {

    @FXML private Label lblTitulo;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecioCompra;
    @FXML private TextField txtPrecioVenta;
    @FXML private TextField txtStock;
    @FXML private TextField txtStockMinimo;

    @FXML private ComboBox<?> cmbCategoria;
    @FXML private ComboBox<?> cmbProveedor;

    @FXML private TextArea txtDescripcion;

    @FXML private Button btnGuardar;

    @FXML
    private void initialize() {
        // Inicialización del formulario
    }

    public void configurarNuevoProducto() {
        lblTitulo.setText("Registrar nuevo producto");
        btnGuardar.setText("Guardar producto");
        limpiarFormulario();
    }

    public void configurarEditarProducto() {
        lblTitulo.setText("Editar producto");
        btnGuardar.setText("Actualizar producto");
    }

    @FXML
    private void guardarProducto() {
        // Aquí conectaremos la validación y el DAO
        // para insertar o actualizar el producto.
    }

    @FXML
    private void cancelar() {
        Stage ventana = (Stage) txtCodigo.getScene().getWindow();
        ventana.close();
    }

    private void limpiarFormulario() {
        txtCodigo.clear();
        txtNombre.clear();
        txtPrecioCompra.clear();
        txtPrecioVenta.clear();
        txtStock.clear();
        txtStockMinimo.clear();
        txtDescripcion.clear();

        cmbCategoria.getSelectionModel().clearSelection();
        cmbProveedor.getSelectionModel().clearSelection();
    }
}
