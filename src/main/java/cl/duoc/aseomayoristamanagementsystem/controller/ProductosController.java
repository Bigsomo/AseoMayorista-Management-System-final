
package cl.duoc.aseomayoristamanagementsystem.controller;

import cl.duoc.aseomayoristamanagementsystem.dao.impl.CategoriaDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.dao.impl.ProveedorDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.dao.impl.ProductoDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.model.Producto;
import cl.duoc.aseomayoristamanagementsystem.model.Registro;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.util.List;

public class ProductosController {

    @FXML private TableView<Producto> tablaProductos;

    @FXML private TableColumn<Producto, String> cCodigo;
    @FXML private TableColumn<Producto, String> cNombre;
    @FXML private TableColumn<Producto, String> cCategoria;
    @FXML private TableColumn<Producto, String> colProveedor;
    @FXML private TableColumn<Producto, Double> cPrecioCompra;
    @FXML private TableColumn<Producto, Double> cPrecioVenta;
    @FXML private TableColumn<Producto, Integer> cStock;

    @FXML private TextField txtBuscar;

    @FXML private Label lblEstado;

    @FXML private javafx.scene.layout.VBox panelFormulario;
    @FXML private Label lblTituloFormulario;
    @FXML private Button btnGuardarProducto;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecioCompra;
    @FXML private TextField txtPrecioVenta;
    @FXML private TextField txtStock;
    @FXML private TextField txtStockMinimo;

    @FXML private TextArea txtDescripcion;

    @FXML private ComboBox<Registro> cmbCategoria;
    @FXML private ComboBox<Registro> cmbProveedor;

    private final ProductoDAOImpl productoDAO = new ProductoDAOImpl();
    private final CategoriaDAOImpl categoriaDAO = new CategoriaDAOImpl() {
        @Override
        public List<Registro> listarMovimientos() {
            return List.of();
        }
    };
    private final ProveedorDAOImpl proveedorDAO = new ProveedorDAOImpl();

    private Producto productoEnEdicion = null;

    @FXML
    private void initialize() {
        configurarTabla();
        configurarCombos();
        cargarCombos();
        cargarProductos();

        panelFormulario.setVisible(false);
        panelFormulario.setManaged(false);
    }

    // CONFIGURAR TABLA
    private void configurarTabla() {

        cCodigo.setCellValueFactory(
                new PropertyValueFactory<>("codigo"));

        cNombre.setCellValueFactory(
                new PropertyValueFactory<>("nombre"));

        cCategoria.setCellValueFactory(
                new PropertyValueFactory<>("categoria"));

        colProveedor.setCellValueFactory(
                new PropertyValueFactory<>("proveedor"));

        cPrecioCompra.setCellValueFactory(
                new PropertyValueFactory<>("precioCompra"));

        cPrecioVenta.setCellValueFactory(
                new PropertyValueFactory<>("precioVenta"));

        cStock.setCellValueFactory(
                new PropertyValueFactory<>("stock"));
    }

    // CONFIGURAR COMBOBOX
    private void configurarCombos() {

        cmbCategoria.setConverter(new StringConverter<>() {
            @Override
            public String toString(Registro registro) {
                return registro == null ? "" :
                        String.valueOf(registro.get("nombre"));
            }

            @Override
            public Registro fromString(String texto) {
                return null;
            }
        });

        cmbProveedor.setConverter(new StringConverter<>() {
            @Override
            public String toString(Registro registro) {
                return registro == null ? "" :
                        String.valueOf(registro.get("razon_social"));
            }

            @Override
            public Registro fromString(String texto) {
                return null;
            }
        });
    }

    // CARGAR CATEGORÍAS Y PROVEEDORES
    private void cargarCombos() {

        try {
            List<Registro> categorias = categoriaDAO.listar();
            List<Registro> proveedores = proveedorDAO.listar();

            categorias.removeIf(r ->
                    r.get("activo") != null &&
                            ((Number) r.get("activo")).intValue() == 0);

            proveedores.removeIf(r ->
                    r.get("activo") != null &&
                            ((Number) r.get("activo")).intValue() == 0);

            cmbCategoria.setItems(
                    FXCollections.observableArrayList(categorias));

            cmbProveedor.setItems(
                    FXCollections.observableArrayList(proveedores));

        } catch (SQLException e) {
            mostrarError("No se pudieron cargar las categorías y proveedores.",
                    e.getMessage());
        }
    }

    // CARGAR PRODUCTOS
    @FXML
    public void cargarProductos() {

        try {
            ObservableList<Producto> datos =
                    FXCollections.observableArrayList(
                            productoDAO.listarActivos());

            tablaProductos.setItems(datos);

            lblEstado.setText(
                    "Productos registrados: " + datos.size());

        } catch (SQLException e) {
            mostrarError("No fue posible cargar los productos.",
                    e.getMessage());
        }
    }

    // ACTUALIZAR TABLA
    @FXML
    public void actualizar() {
        cargarCombos();
        cargarProductos();
    }

    // NUEVO PRODUCTO
    @FXML
    public void nuevo() {

        productoEnEdicion = null;
        limpiarCampos();

        lblTituloFormulario.setText("Registrar nuevo producto");
        btnGuardarProducto.setText("Guardar producto");

        panelFormulario.setVisible(true);
        panelFormulario.setManaged(true);
    }

    // EDITAR PRODUCTO SELECCIONADO
    @FXML
    public void editar() {

        Producto seleccionado =
                tablaProductos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAdvertencia(
                    "Producto no seleccionado",
                    "Seleccione un producto de la tabla para editar.");
            return;
        }

        productoEnEdicion = seleccionado;

        cargarProductoEnFormulario(seleccionado);

        lblTituloFormulario.setText("Editar producto");
        btnGuardarProducto.setText("Guardar cambios");

        panelFormulario.setVisible(true);
        panelFormulario.setManaged(true);
    }

    // CARGAR DATOS EN EL FORMULARIO
    private void cargarProductoEnFormulario(Producto producto) {

        txtCodigo.setText(producto.getCodigo());
        txtNombre.setText(producto.getNombre());
        txtDescripcion.setText(producto.getDescripcion());

        txtPrecioCompra.setText(
                String.valueOf(producto.getPrecioCompra()));

        txtPrecioVenta.setText(
                String.valueOf(producto.getPrecioVenta()));

        txtStock.setText(String.valueOf(producto.getStock()));

        txtStockMinimo.setText(
                String.valueOf(producto.getStockMinimo()));

        cmbCategoria.getItems().stream()
                .filter(r -> ((Number) r.get("id_categoria")).intValue()
                        == producto.getIdCategoria())
                .findFirst()
                .ifPresent(r -> cmbCategoria.setValue(r));

        cmbProveedor.getSelectionModel().clearSelection();

        if (producto.getIdProveedor() != null) {
            cmbProveedor.getItems().stream()
                    .filter(r -> ((Number) r.get("id_proveedor")).intValue()
                            == producto.getIdProveedor())
                    .findFirst()
                    .ifPresent(r -> cmbProveedor.setValue(r));
        }
    }

    // GUARDAR PRODUCTO NUEVO O EDITADO
    @FXML
    public void guardarProducto() {

        try {
            if (txtCodigo.getText().trim().isEmpty()
                    || txtNombre.getText().trim().isEmpty()) {

                mostrarAdvertencia(
                        "Campos obligatorios",
                        "Debe ingresar el código y el nombre del producto.");
                return;
            }

            if (cmbCategoria.getValue() == null) {
                mostrarAdvertencia(
                        "Categoría obligatoria",
                        "Seleccione una categoría.");
                return;
            }

            double precioCompra =
                    Double.parseDouble(txtPrecioCompra.getText().trim());

            double precioVenta =
                    Double.parseDouble(txtPrecioVenta.getText().trim());

            int stock =
                    Integer.parseInt(txtStock.getText().trim());

            int stockMinimo =
                    Integer.parseInt(txtStockMinimo.getText().trim());

            if (precioCompra < 0 || precioVenta < 0
                    || stock < 0 || stockMinimo < 0) {

                mostrarAdvertencia(
                        "Valores inválidos",
                        "Los precios y cantidades no pueden ser negativos.");
                return;
            }

            Registro categoria = cmbCategoria.getValue();
            Registro proveedor = cmbProveedor.getValue();

            int idCategoria =
                    ((Number) categoria.get("id_categoria")).intValue();

            Integer idProveedor = proveedor == null ? null :
                    ((Number) proveedor.get("id_proveedor")).intValue();

            String nombreCategoria =
                    String.valueOf(categoria.get("nombre"));

            String nombreProveedor = proveedor == null
                    ? "Sin proveedor"
                    : String.valueOf(proveedor.get("razon_social"));

            Producto producto = new Producto(
                    productoEnEdicion == null
                            ? 0 : productoEnEdicion.getIdProducto(),
                    txtCodigo.getText().trim(),
                    txtNombre.getText().trim(),
                    txtDescripcion.getText().trim(),
                    nombreCategoria,
                    nombreProveedor,
                    idCategoria,
                    idProveedor,
                    precioCompra,
                    precioVenta,
                    stock,
                    stockMinimo
            );

            if (productoEnEdicion == null) {
                productoDAO.insertar(producto);

                mostrarInformacion(
                        "Producto registrado",
                        "El producto fue guardado correctamente.");
            } else {
                productoDAO.actualizar(producto);

                mostrarInformacion(
                        "Producto actualizado",
                        "Los cambios fueron guardados correctamente.");
            }

            cancelarFormulario();
            cargarProductos();

        } catch (NumberFormatException e) {
            mostrarAdvertencia(
                    "Datos numéricos incorrectos",
                    "Revise los precios, el stock y el stock mínimo.");
        } catch (SQLException e) {
            mostrarError(
                    "No fue posible guardar el producto.",
                    e.getMessage());
        }
    }

    // CANCELAR FORMULARIO
    @FXML
    private void cancelarFormulario() {

        panelFormulario.setVisible(false);
        panelFormulario.setManaged(false);

        limpiarCampos();
        productoEnEdicion = null;

        lblTituloFormulario.setText("Registrar nuevo producto");
        btnGuardarProducto.setText("Guardar producto");
    }

    // LIMPIAR CAMPOS
    private void limpiarCampos() {

        txtCodigo.clear();
        txtNombre.clear();
        txtDescripcion.clear();
        txtPrecioCompra.clear();
        txtPrecioVenta.clear();
        txtStock.clear();
        txtStockMinimo.clear();

        cmbCategoria.getSelectionModel().clearSelection();
        cmbProveedor.getSelectionModel().clearSelection();
    }

    // ELIMINAR PRODUCTO
    @FXML
    public void eliminar() {

        Producto seleccionado =
                tablaProductos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAdvertencia(
                    "Producto no seleccionado",
                    "Seleccione un producto para eliminar.");
            return;
        }

        Alert confirmacion =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Eliminar producto");
        confirmacion.setHeaderText("¿Desea eliminar este producto?");
        confirmacion.setContentText(
                "Producto: " + seleccionado.getNombre());

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {
                productoDAO.eliminar(seleccionado.getIdProducto());

                mostrarInformacion(
                        "Producto eliminado",
                        "El producto fue desactivado correctamente.");

                cargarProductos();

            } catch (SQLException e) {
                mostrarError(
                        "No fue posible eliminar el producto.",
                        e.getMessage());
            }
        }
    }

    // BUSCAR PRODUCTOS
    @FXML
    public void buscar() {

        String texto = txtBuscar.getText();

        if (texto == null || texto.trim().isEmpty()) {
            cargarProductos();
            return;
        }

        try {
            String filtro = texto.trim().toLowerCase();

            ObservableList<Producto> resultado =
                    FXCollections.observableArrayList(
                            productoDAO.listarActivos().stream()
                                    .filter(p ->
                                            p.getCodigo().toLowerCase().contains(filtro)
                                                    || p.getNombre().toLowerCase().contains(filtro)
                                                    || p.getCategoria().toLowerCase().contains(filtro)
                                                    || p.getProveedor().toLowerCase().contains(filtro))
                                    .toList()
                    );

            tablaProductos.setItems(resultado);

            lblEstado.setText(
                    "Resultados encontrados: " + resultado.size());

        } catch (SQLException e) {
            mostrarError("Error al buscar productos.", e.getMessage());
        }
    }

    // LIMPIAR BÚSQUEDA
    @FXML
    public void limpiarBusqueda() {
        txtBuscar.clear();
        cargarProductos();
    }

    // MENSAJES
    private void mostrarAdvertencia(String titulo, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Atención");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarInformacion(String titulo, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Información");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarError(String titulo, String detalle) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(titulo);
        alerta.setContentText(detalle);
        alerta.showAndWait();
    }
}
