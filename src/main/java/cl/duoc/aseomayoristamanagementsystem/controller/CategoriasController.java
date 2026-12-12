
package cl.duoc.aseomayoristamanagementsystem.controller;

import cl.duoc.aseomayoristamanagementsystem.dao.impl.CategoriaDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.model.Registro;
import javafx.beans.property.ReadOnlyObjectWrapper;
import com.mysql.cj.result.ValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.MapValueFactory;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.beans.property.ReadOnlyObjectWrapper;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CategoriasController extends ModuleController {



    private final CategoriaDAOImpl categoriaDAO = new CategoriaDAOImpl() {
        @Override
        public List<Registro> listarMovimientos() {
            return List.of();
        }
    };

    private ObservableList<Map<String, Object>> datos =
            FXCollections.observableArrayList();

    @FXML
    @Override
    public void initialize() throws SQLException {
        super.initialize();

        modulo = "Categorías";
        tituloLabel.setText("Gestión de categorías");

        configurarTabla();
        actualizar();
    }




    @FXML
    @Override
    public void actualizar() {

        try {

            List<Registro> registros = categoriaDAO.listar();

            System.out.println("================================");
            System.out.println("CARGA DE CATEGORÍAS");
            System.out.println("Registros encontrados: " + registros.size());

            ObservableList<Map<String, Object>> resultado =
                    FXCollections.observableArrayList();

            for (Registro registro : registros) {

                System.out.println("Categoría: " + registro.getValores());

                resultado.add(registro.getValores());
            }

            tabla.setItems(resultado);
            tabla.refresh();

            estadoLabel.setText(
                    "Categorías encontradas: " + resultado.size());

            System.out.println("Registros cargados en tabla: "
                    + tabla.getItems().size());

            System.out.println("================================");

        } catch (SQLException e) {

            e.printStackTrace();

            mostrarError(
                    "Error al cargar categorías",
                    e.getMessage());
        }
    }


    // BUSCAR CATEGORÍAS
    @FXML
    public void buscar() {

        String texto = filtroField.getText();

        if (texto == null || texto.trim().isEmpty()) {
            actualizar();
            return;
        }

        String filtro = texto.trim().toLowerCase();

        try {

            List<Registro> registros = categoriaDAO.listar();

            ObservableList<Map<String, Object>> resultado =
                    FXCollections.observableArrayList();

            for (Registro registro : registros) {

                Object activo = registro.get("activo");

                if (activo instanceof Number
                        && ((Number) activo).intValue() != 1) {
                    continue;
                }

                String nombre = String.valueOf(registro.get("nombre"));
                String descripcion =
                        String.valueOf(registro.get("descripcion"));

                if (nombre.toLowerCase().contains(filtro)
                        || descripcion.toLowerCase().contains(filtro)) {

                    resultado.add(registro.getValores());
                }
            }

            tabla.setItems(resultado);

            estadoLabel.setText(
                    "Resultados encontrados: " + resultado.size());

        } catch (SQLException e) {

            mostrarError("Error en la búsqueda", e.getMessage());
        }
    }

    // NUEVA CATEGORÍA
    @FXML
    @Override
    public void nuevo() {

        Map<String, Object> datosFormulario =
                abrirFormulario(null);

        if (datosFormulario == null) {
            return;
        }

        try {

            datosFormulario.put("activo", 1);

            categoriaDAO.insertar(datosFormulario);

            mostrarInformacion(
                    "Categoría registrada",
                    "La categoría fue guardada correctamente.");

            actualizar();

        } catch (SQLException e) {

            mostrarError(
                    "No se pudo registrar la categoría",
                    e.getMessage());
        }
    }

    private void configurarTabla() {

        TableColumn<Map<String, Object>, Object> colId =
                (TableColumn<Map<String, Object>, Object>)
                        (TableColumn<?, ?>) tabla.getColumns().get(0);

        TableColumn<Map<String, Object>, Object> colNombre =
                (TableColumn<Map<String, Object>, Object>)
                        (TableColumn<?, ?>) tabla.getColumns().get(1);

        TableColumn<Map<String, Object>, Object> colEstado =
                (TableColumn<Map<String, Object>, Object>)
                        (TableColumn<?, ?>) tabla.getColumns().get(2);

        colId.setCellValueFactory(
                celda -> new javafx.beans.property.ReadOnlyObjectWrapper<>(
                        celda.getValue().get("id_categoria")));

        colNombre.setCellValueFactory(
                celda -> new javafx.beans.property.ReadOnlyObjectWrapper<>(
                        celda.getValue().get("nombre")));

        colEstado.setCellValueFactory(
                celda -> new javafx.beans.property.ReadOnlyObjectWrapper<>(
                        celda.getValue().get("activo")));
    }

    // EDITAR CATEGORÍA
    @FXML
    @Override
    public void editar() {

        Map<String, Object> seleccionada =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {

            mostrarAdvertencia(
                    "Seleccione una categoría",
                    "Debe seleccionar una categoría de la tabla.");

            return;
        }

        Map<String, Object> datosFormulario =
                abrirFormulario(seleccionada);

        if (datosFormulario == null) {
            return;
        }

        try {

            int id = ((Number)
                    seleccionada.get("id_categoria")).intValue();

            categoriaDAO.actualizar(id, datosFormulario);

            mostrarInformacion(
                    "Categoría actualizada",
                    "Los cambios se guardaron correctamente.");

            actualizar();

        } catch (SQLException e) {

            mostrarError(
                    "No se pudo actualizar la categoría",
                    e.getMessage());
        }
    }

    // ELIMINAR CATEGORÍA
    @FXML
    @Override
    public void eliminar() {

        Map<String, Object> seleccionada =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {

            mostrarAdvertencia(
                    "Seleccione una categoría",
                    "Debe seleccionar una categoría para eliminar.");

            return;
        }

        Alert confirmacion =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Eliminar categoría");
        confirmacion.setHeaderText("¿Desea eliminar esta categoría?");
        confirmacion.setContentText(
                "Categoría: " + seleccionada.get("nombre"));

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        try {

            int id = ((Number)
                    seleccionada.get("id_categoria")).intValue();

            Map<String, Object> cambios = new LinkedHashMap<>();
            cambios.put("activo", 0);

            // Baja lógica para conservar relaciones con productos.
            categoriaDAO.actualizar(id, cambios);

            mostrarInformacion(
                    "Categoría desactivada",
                    "La categoría fue desactivada correctamente.");

            actualizar();

        } catch (SQLException e) {

            mostrarError(
                    "No se pudo eliminar la categoría",
                    e.getMessage());
        }
    }

    // FORMULARIO NUEVO / EDITAR
    private Map<String, Object> abrirFormulario(
            Map<String, Object> categoria) {

        Dialog<Map<String, Object>> dialog = new Dialog<>();

        dialog.setTitle(
                categoria == null
                        ? "Nueva categoría"
                        : "Editar categoría");

        dialog.setHeaderText(
                categoria == null
                        ? "Ingrese los datos de la categoría"
                        : "Modifique los datos de la categoría");

        ButtonType guardarButton =
                new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);

        dialog.getDialogPane().getButtonTypes().addAll(
                guardarButton,
                ButtonType.CANCEL);

        TextField txtNombre = new TextField();
        TextArea txtDescripcion = new TextArea();

        txtNombre.setPromptText("Nombre de categoría");
        txtDescripcion.setPromptText("Descripción");
        txtDescripcion.setPrefRowCount(3);

        if (categoria != null) {

            txtNombre.setText(
                    String.valueOf(categoria.get("nombre")));

            Object descripcion = categoria.get("descripcion");

            txtDescripcion.setText(
                    descripcion == null ? "" : descripcion.toString());
        }

        GridPane formulario = new GridPane();

        formulario.setHgap(10);
        formulario.setVgap(12);

        formulario.addRow(0,
                new Label("Nombre:"), txtNombre);

        formulario.addRow(1,
                new Label("Descripción:"), txtDescripcion);

        dialog.getDialogPane().setContent(formulario);

        dialog.setResultConverter(button -> {

            if (button == guardarButton) {

                if (txtNombre.getText().trim().isEmpty()) {

                    mostrarAdvertencia(
                            "Nombre obligatorio",
                            "Debe ingresar el nombre de la categoría.");

                    return null;
                }

                Map<String, Object> resultado =
                        new LinkedHashMap<>();

                resultado.put(
                        "nombre",
                        txtNombre.getText().trim());

                resultado.put(
                        "descripcion",
                        txtDescripcion.getText().trim());

                return resultado;
            }

            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    // MENSAJES
    private void mostrarInformacion(
            String titulo, String mensaje) {

        Alert alerta =
                new Alert(Alert.AlertType.INFORMATION);

        alerta.setTitle("Información");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarAdvertencia(
            String titulo, String mensaje) {

        Alert alerta =
                new Alert(Alert.AlertType.WARNING);

        alerta.setTitle("Atención");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarError(
            String titulo, String mensaje) {

        Alert alerta =
                new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("Error");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
