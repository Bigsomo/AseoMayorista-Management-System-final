
package cl.duoc.aseomayoristamanagementsystem.controller;

import cl.duoc.aseomayoristamanagementsystem.dao.impl.ProveedorDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.model.Registro;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.beans.property.ReadOnlyObjectWrapper;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ProveedoresController extends ModuleController {

    private final ProveedorDAOImpl proveedorDAO = new ProveedorDAOImpl();

    private final ObservableList<Map<String, Object>> datos =
            FXCollections.observableArrayList();

    public ProveedoresController() {
        modulo = "Proveedores";
    }

    @FXML
    @Override
    public void initialize() {
        try {
            super.initialize();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        configurarTabla();
        actualizar();
    }

    private void configurarTabla() {

        tabla.getColumns().clear();

        agregarColumna("ID", "id_proveedor", 65);
        agregarColumna("RUT", "rut", 120);
        agregarColumna("Razón social", "razon_social", 220);
        agregarColumna("Teléfono", "telefono", 120);
        agregarColumna("Correo", "email", 180);
        agregarColumna("Dirección", "direccion", 200);
        agregarColumna("Estado", "activo", 80);

        tabla.setItems(datos);
    }

    private void agregarColumna(String titulo, String campo, int ancho) {

        TableColumn<Map<String, Object>, Object> columna =
                new TableColumn<>(titulo);

        columna.setPrefWidth(ancho);

        columna.setCellValueFactory(
                celda -> new ReadOnlyObjectWrapper<>(
                        celda.getValue().get(campo)
                )
        );

        tabla.getColumns().add(columna);
    }

    // =========================
    // ACTUALIZAR Y BUSCAR
    // =========================

    @FXML
    @Override
    public void actualizar() {

        try {
            datos.clear();

            List<Registro> registros = proveedorDAO.listar();

            String filtro = filtroField.getText();

            for (Registro registro : registros) {

                Map<String, Object> fila = registro.getValores();

                if (filtro == null || filtro.isBlank()
                        || fila.toString().toLowerCase()
                        .contains(filtro.toLowerCase())) {

                    datos.add(fila);
                }
            }

            estadoLabel.setText(
                    "Proveedores cargados: " + datos.size()
            );

        } catch (SQLException e) {
            mostrarError("Error al cargar proveedores", e.getMessage());
        }
    }

    // =========================
    // AGREGAR PROVEEDOR
    // =========================

    @FXML
    @Override
    public void nuevo() {

        Optional<Map<String, Object>> resultado =
                mostrarFormulario(null);

        if (resultado.isPresent()) {

            try {
                proveedorDAO.insertar(resultado.get());

                actualizar();

                mostrarInformacion(
                        "Proveedor agregado",
                        "El proveedor se registró correctamente."
                );

            } catch (SQLException e) {
                mostrarError("Error al agregar proveedor", e.getMessage());
            }
        }
    }

    // =========================
    // EDITAR PROVEEDOR
    // =========================

    @FXML
    @Override
    public void editar() {

        Map<String, Object> seleccionado =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarInformacion(
                    "Seleccionar proveedor",
                    "Primero debes seleccionar un proveedor de la tabla."
            );
            return;
        }

        Optional<Map<String, Object>> resultado =
                mostrarFormulario(seleccionado);

        if (resultado.isPresent()) {

            try {
                int id = ((Number)
                        seleccionado.get("id_proveedor")).intValue();

                proveedorDAO.actualizar(id, resultado.get());

                actualizar();

                mostrarInformacion(
                        "Proveedor actualizado",
                        "Los datos se modificaron correctamente."
                );

            } catch (SQLException e) {
                mostrarError("Error al editar proveedor", e.getMessage());
            }
        }
    }

    // =========================
    // FORMULARIO
    // =========================

    private Optional<Map<String, Object>> mostrarFormulario(
            Map<String, Object> proveedor) {

        boolean editar = proveedor != null;

        Dialog<Map<String, Object>> dialog = new Dialog<>();

        dialog.setTitle(editar ? "Editar proveedor" : "Nuevo proveedor");
        dialog.setHeaderText(
                editar ? "Modificar información del proveedor"
                        : "Ingresar información del nuevo proveedor"
        );

        ButtonType guardarButton =
                new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);

        dialog.getDialogPane().getButtonTypes().addAll(
                guardarButton,
                ButtonType.CANCEL
        );

        TextField rutField = new TextField();
        TextField razonSocialField = new TextField();
        TextField telefonoField = new TextField();
        TextField emailField = new TextField();
        TextField direccionField = new TextField();

        rutField.setPromptText("Ej: 12345678-9");
        razonSocialField.setPromptText("Razón social");
        telefonoField.setPromptText("Teléfono");
        emailField.setPromptText("Correo electrónico");
        direccionField.setPromptText("Dirección");

        if (editar) {
            rutField.setText(String.valueOf(proveedor.get("rut")));
            razonSocialField.setText(String.valueOf(proveedor.get("razon_social")));
            telefonoField.setText(valor(proveedor, "telefono"));
            emailField.setText(valor(proveedor, "email"));
            direccionField.setText(valor(proveedor, "direccion"));
        }

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        grid.addRow(0, new Label("RUT:"), rutField);
        grid.addRow(1, new Label("Razón social:"), razonSocialField);
        grid.addRow(2, new Label("Teléfono:"), telefonoField);
        grid.addRow(3, new Label("Correo:"), emailField);
        grid.addRow(4, new Label("Dirección:"), direccionField);

        dialog.getDialogPane().setContent(grid);

        Button botonGuardar =
                (Button) dialog.getDialogPane().lookupButton(guardarButton);

        botonGuardar.addEventFilter(
                javafx.event.ActionEvent.ACTION,
                evento -> {

                    if (rutField.getText().isBlank()
                            || razonSocialField.getText().isBlank()) {

                        evento.consume();

                        mostrarInformacion(
                                "Campos obligatorios",
                                "Debes ingresar el RUT y la razón social."
                        );
                    }
                }
        );

        dialog.setResultConverter(boton -> {

            if (boton == guardarButton) {

                Map<String, Object> datosProveedor =
                        new LinkedHashMap<>();

                datosProveedor.put("rut", rutField.getText().trim());
                datosProveedor.put("razon_social",
                        razonSocialField.getText().trim());
                datosProveedor.put("telefono",
                        telefonoField.getText().trim());
                datosProveedor.put("email",
                        emailField.getText().trim());
                datosProveedor.put("direccion",
                        direccionField.getText().trim());

                if (!editar) {
                    datosProveedor.put("activo", 1);
                }

                return datosProveedor;
            }

            return null;
        });

        return dialog.showAndWait();
    }

    private String valor(Map<String, Object> mapa, String campo) {
        Object valor = mapa.get(campo);
        return valor == null ? "" : valor.toString();
    }

    // =========================
    // ELIMINAR PROVEEDOR
    // =========================

    @FXML
    @Override
    public void eliminar() {

        Map<String, Object> seleccionado =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarInformacion(
                    "Seleccionar proveedor",
                    "Selecciona un proveedor antes de eliminar."
            );
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Eliminar proveedor");
        confirmacion.setHeaderText("¿Deseas eliminar este proveedor?");
        confirmacion.setContentText(
                String.valueOf(seleccionado.get("razon_social"))
        );

        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent()
                && respuesta.get() == ButtonType.OK) {

            try {
                int id = ((Number)
                        seleccionado.get("id_proveedor")).intValue();

                proveedorDAO.eliminar(id);

                actualizar();

                mostrarInformacion(
                        "Proveedor eliminado",
                        "El registro fue eliminado correctamente."
                );

            } catch (SQLException e) {
                mostrarError("Error al eliminar proveedor", e.getMessage());
            }
        }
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
