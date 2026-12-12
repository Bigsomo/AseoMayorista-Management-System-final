
package cl.duoc.aseomayoristamanagementsystem.controller;

import cl.duoc.aseomayoristamanagementsystem.dao.impl.InventarioDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.dao.impl.ProductoDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.model.Producto;
import cl.duoc.aseomayoristamanagementsystem.model.Sesion;
import cl.duoc.aseomayoristamanagementsystem.dao.impl.CompraDAOImpl;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

public class FormularioMovimientoController {
    private final CompraDAOImpl compraDAO = new CompraDAOImpl();
    @FXML
    private ComboBox<Producto> productoCombo;

    @FXML
    private ComboBox<String> tipoCombo;

    @FXML
    private TextField cantidadField;

    @FXML
    private TextArea observacionField;

    private final ProductoDAOImpl productoDAO = new ProductoDAOImpl();
    private final InventarioDAOImpl inventarioDAO = new InventarioDAOImpl();

    @FXML
    public void initialize() {

        tipoCombo.setItems(FXCollections.observableArrayList(
                "ENTRADA",
                "SALIDA",
                "AJUSTE"
        ));

        tipoCombo.setValue("ENTRADA");

        cargarProductos();
    }

    private void cargarProductos() {

        try {

            List<Producto> productos = productoDAO.listarActivos();

            productoCombo.setItems(
                    FXCollections.observableArrayList(productos)
            );

            productoCombo.setCellFactory(lista -> new ListCell<>() {
                @Override
                protected void updateItem(Producto producto, boolean vacio) {
                    super.updateItem(producto, vacio);

                    if (vacio || producto == null) {
                        setText(null);
                    } else {
                        setText(producto.getCodigo() + " - "
                                + producto.getNombre()
                                + " (Stock: " + producto.getStock() + ")");
                    }
                }
            });

            productoCombo.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(Producto producto, boolean vacio) {
                    super.updateItem(producto, vacio);

                    if (vacio || producto == null) {
                        setText("Seleccione un producto");
                    } else {
                        setText(producto.getCodigo() + " - "
                                + producto.getNombre());
                    }
                }
            });

        } catch (SQLException e) {

            mostrarError("Error al cargar productos", e.getMessage());
        }
    }


    @FXML
    private void guardar() {

        try {

            Producto producto = productoCombo.getValue();

            if (producto == null) {
                mostrarError("Validación", "Seleccione un producto.");
                return;
            }

            String tipo = tipoCombo.getValue();

            if (tipo == null || tipo.isBlank()) {
                mostrarError("Validación", "Seleccione el tipo de movimiento.");
                return;
            }

            String textoCantidad = cantidadField.getText().trim();

            if (!textoCantidad.matches("\\d+")) {
                mostrarError("Validación", "Ingrese una cantidad válida.");
                return;
            }

            int cantidad = Integer.parseInt(textoCantidad);

            if (cantidad <= 0) {
                mostrarError("Validación", "La cantidad debe ser mayor que cero.");
                return;
            }

            if (Sesion.getUsuario() == null) {
                mostrarError("Sesión", "No hay un usuario autenticado.");
                return;
            }

            int idUsuario = Sesion.getUsuario().getId();

            String observacion = observacionField.getText();

            inventarioDAO.registrarMovimiento(
                    producto.getIdProducto(),
                    idUsuario,
                    tipo,
                    cantidad,
                    observacion
            );

            mostrarInformacion(
                    "Movimiento registrado",
                    "El movimiento se guardó correctamente y el stock fue actualizado."
            );

            cerrarVentana();

        } catch (NumberFormatException e) {

            mostrarError("Validación", "La cantidad ingresada es demasiado grande.");

        } catch (SQLException e) {

            mostrarError("Error al guardar movimiento", e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) productoCombo.getScene().getWindow();
        ventana.close();
    }

    private void mostrarError(String titulo, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarInformacion(String titulo, String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
