
package cl.duoc.aseomayoristamanagementsystem.controller;

import cl.duoc.aseomayoristamanagementsystem.dao.impl.ClienteDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.model.Registro;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ClientesController extends ModuleController {

    private final ClienteDAOImpl clienteDAO = new ClienteDAOImpl();

    private final ObservableList<Map<String, Object>> datos =
            FXCollections.observableArrayList();

    public ClientesController() {
        modulo = "Clientes";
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

    // =========================
    // CONFIGURAR TABLA
    // =========================

    private void configurarTabla() {

        tabla.getColumns().clear();

        agregarColumna("ID", "id_cliente", 65);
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
    // CARGAR Y BUSCAR CLIENTES
    // =========================

    @FXML
    @Override
    public void actualizar() {

        try {
            datos.clear();

            List<Registro> registros = clienteDAO.listar();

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
                    "Clientes cargados: " + datos.size()
            );

            System.out.println("CLIENTES ENCONTRADOS: "
                    + registros.size());

            System.out.println("CLIENTES CARGADOS: "
                    + datos.size());

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarError("Error al cargar clientes", e.getMessage());
        }
    }

    // =========================
    // AGREGAR CLIENTE
    // =========================

    @FXML
    @Override
    public void nuevo() {

        Optional<Map<String, Object>> resultado =
                mostrarFormulario(null);

        if (resultado.isPresent()) {

            try {
                clienteDAO.insertar(resultado.get());

                actualizar();

                mostrarInformacion(
                        "Cliente agregado",
                        "El cliente se registró correctamente."
                );

            } catch (SQLException e) {
                mostrarError("Error al agregar cliente", e.getMessage());
            }
        }
    }

    // =========================
    // EDITAR CLIENTE
    // =========================

    @FXML
    @Override
    public void editar() {

        Map<String, Object> seleccionado =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarInformacion(
                    "Seleccionar cliente",
                    "Primero debes seleccionar un cliente de la tabla."
            );
            return;
        }

        Optional<Map<String, Object>> resultado =
                mostrarFormulario(seleccionado);

        if (resultado.isPresent()) {

            try {
                int id = ((Number)
                        seleccionado.get("id_cliente")).intValue();

                clienteDAO.actualizar(id, resultado.get());

                actualizar();

                mostrarInformacion(
                        "Cliente actualizado",
                        "Los datos se modificaron correctamente."
                );

            } catch (SQLException e) {
                mostrarError("Error al editar cliente", e.getMessage());
            }
        }
    }

    // =========================
    // FORMULARIO CLIENTE
    // =========================

    private Optional<Map<String, Object>> mostrarFormulario(
            Map<String, Object> cliente) {

        boolean editar = cliente != null;

        Dialog<Map<String, Object>> dialog = new Dialog<>();

        dialog.setTitle(editar ? "Editar cliente" : "Nuevo cliente");

        dialog.setHeaderText(
                editar ? "Modificar información del cliente"
                        : "Ingresar información del nuevo cliente"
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

            rutField.setText(valor(cliente, "rut"));
            razonSocialField.setText(valor(cliente, "razon_social"));
            telefonoField.setText(valor(cliente, "telefono"));
            emailField.setText(valor(cliente, "email"));
            direccionField.setText(valor(cliente, "direccion"));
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

                Map<String, Object> datosCliente =
                        new LinkedHashMap<>();

                datosCliente.put("rut", rutField.getText().trim());

                datosCliente.put(
                        "razon_social",
                        razonSocialField.getText().trim()
                );

                datosCliente.put(
                        "telefono",
                        telefonoField.getText().trim()
                );

                datosCliente.put(
                        "email",
                        emailField.getText().trim()
                );

                datosCliente.put(
                        "direccion",
                        direccionField.getText().trim()
                );

                if (!editar) {
                    datosCliente.put("activo", 1);
                }

                return datosCliente;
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
    // ELIMINAR CLIENTE
    // =========================

    @FXML
    @Override
    public void eliminar() {

        Map<String, Object> seleccionado =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {

            mostrarInformacion(
                    "Seleccionar cliente",
                    "Selecciona un cliente antes de eliminar."
            );

            return;
        }

        Alert confirmacion =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Eliminar cliente");
        confirmacion.setHeaderText("¿Deseas eliminar este cliente?");

        confirmacion.setContentText(
                valor(seleccionado, "razon_social")
        );

        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent()
                && respuesta.get() == ButtonType.OK) {

            try {

                int id = ((Number)
                        seleccionado.get("id_cliente")).intValue();

                clienteDAO.eliminar(id);

                actualizar();

                mostrarInformacion(
                        "Cliente eliminado",
                        "El cliente fue eliminado correctamente."
                );

            } catch (SQLException e) {
                mostrarError("Error al eliminar cliente", e.getMessage());
            }
        }
    }

    // =========================
    // MENSAJES
    // =========================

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
