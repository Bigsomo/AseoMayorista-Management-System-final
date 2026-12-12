
package cl.duoc.aseomayoristamanagementsystem.controller;

import cl.duoc.aseomayoristamanagementsystem.dao.impl.CompraDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.model.Registro;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyObjectWrapper;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ComprasController extends ModuleController {

    private final CompraDAOImpl compraDAO = new CompraDAOImpl();

    private final ObservableList<Map<String, Object>> datos =
            FXCollections.observableArrayList();

    public ComprasController() {
        modulo = "Compras";
    }

    @FXML
    @Override
    public void initialize() throws SQLException {
        super.initialize();
        configurarTabla();
        actualizar();
    }

    private void configurarTabla() {

        tabla.getColumns().clear();

        agregarColumna("ID", "id_compra", 70);
        agregarColumna("Fecha", "fecha", 150);
        agregarColumna("Proveedor", "proveedor", 200);
        agregarColumna("Usuario", "usuario", 170);
        agregarColumna("Total", "total", 120);
        agregarColumna("Estado", "estado", 120);

        tabla.setItems(datos);
    }

    private void agregarColumna(String titulo, String campo, int ancho) {

        TableColumn<Map<String, Object>, Object> columna =
                new TableColumn<>(titulo);

        columna.setPrefWidth(ancho);

        columna.setCellValueFactory(celda ->
                new ReadOnlyObjectWrapper<>(
                        celda.getValue().get(campo)
                )
        );

        tabla.getColumns().add(columna);
    }

    @FXML
    @Override
    public void actualizar() {

        try {

            datos.clear();

            List<Registro> compras = compraDAO.listarCompras();

            String filtro = filtroField.getText();

            for (Registro compra : compras) {

                Map<String, Object> fila =
                        new LinkedHashMap<>(compra.getValores());

                if (filtro == null || filtro.isBlank()
                        || fila.toString().toLowerCase()
                        .contains(filtro.toLowerCase())) {

                    datos.add(fila);
                }
            }

            estadoLabel.setText(
                    "Compras registradas: " + datos.size()
            );

        } catch (SQLException e) {

            e.printStackTrace();
            mostrarError("Error al cargar compras", e.getMessage());
        }
    }

    private void mostrarError(String errorAlCargarCompras, String message) {

    }


    @FXML
    public void nuevo() {

        try {

            String ruta = "/fxml/FormularioCompra.fxml";

            System.out.println("Buscando FXML: " + ruta);

            java.net.URL recurso = getClass().getResource(ruta);

            System.out.println("Recurso encontrado: " + recurso);

            if (recurso == null) {
                throw new IllegalStateException(
                        "JavaFX no encuentra el archivo FXML."
                );
            }

            javafx.fxml.FXMLLoader loader =
                    new javafx.fxml.FXMLLoader(recurso);

            javafx.scene.Parent root = loader.load();

            System.out.println("Formulario cargado correctamente.");

            javafx.stage.Stage ventana = new javafx.stage.Stage();

            ventana.setTitle("Registrar nueva compra");
            ventana.initModality(
                    javafx.stage.Modality.APPLICATION_MODAL
            );

            ventana.setScene(new javafx.scene.Scene(root));
            ventana.showAndWait();

            actualizar();

        } catch (Exception e) {

            System.err.println("===== ERROR FORMULARIO COMPRA =====");

            e.printStackTrace();

            System.err.println("===== FIN DEL ERROR =====");

            javafx.scene.control.Alert alerta =
                    new javafx.scene.control.Alert(
                            javafx.scene.control.Alert.AlertType.ERROR
                    );

            alerta.setTitle("Error al abrir compra");
            alerta.setHeaderText("Revisa la consola del proyecto");
            alerta.setContentText(
                    e.getClass().getName() + ": " +
                            String.valueOf(e.getMessage())
            );

            alerta.showAndWait();
        }
    }


    @FXML
    @Override
    public void editar() {

        Map<String, Object> seleccion =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccion == null) {
            mostrarAlerta(
                    "Seleccionar compra",
                    "Primero debes seleccionar una compra."
            );
            return;
        }

        int idCompra =
                ((Number) seleccion.get("id_compra")).intValue();

        String estado =
                String.valueOf(seleccion.get("estado")).trim();

        if ("ANULADA".equalsIgnoreCase(estado)) {

            mostrarAlerta(
                    "Compra anulada",
                    "No se puede modificar la compra N° " + idCompra
            );

            return;
        }

        mostrarAlerta(
                "Compra registrada",
                "La compra N° " + idCompra
                        + " no se puede editar. Si existe un error, "
                        + "debe anularse y registrarse una nueva compra."
        );
    }

    private void mostrarAlerta(String titulo, String mensaje) {

        javafx.scene.control.Alert alerta =
                new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.INFORMATION
                );

        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    @FXML
    @Override
    public void eliminar() {

        Map<String, Object> seleccion =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccion == null) {
            mostrarInformacion(
                    "Seleccionar compra",
                    "Primero debes seleccionar una compra."
            );
            return;
        }

        int idCompra =
                ((Number) seleccion.get("id_compra")).intValue();

        String estado = String.valueOf(seleccion.get("estado"));

        if (!"REGISTRADA".equalsIgnoreCase(estado)) {
            mostrarInformacion(
                    "Compra no disponible",
                    "Esta compra ya fue anulada."
            );
            return;
        }

        javafx.scene.control.Alert confirmacion =
                new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.CONFIRMATION
                );

        confirmacion.setTitle("Anular compra");
        confirmacion.setHeaderText("¿Deseas anular la compra N° " + idCompra + "?");
        confirmacion.setContentText(
                "Se revertirá el stock de los productos y la compra quedará "
                        + "registrada con estado ANULADA."
        );

        java.util.Optional<javafx.scene.control.ButtonType> resultado =
                confirmacion.showAndWait();

        if (resultado.isEmpty()
                || resultado.get() != javafx.scene.control.ButtonType.OK) {
            return;
        }

        try {

            compraDAO.anularCompra(idCompra);

            mostrarInformacion(
                    "Compra anulada",
                    "La compra N° " + idCompra
                            + " fue anulada correctamente y el stock fue revertido."
            );

            actualizar();

        } catch (SQLException e) {

            e.printStackTrace();

            mostrarError(
                    "Error al anular compra",
                    e.getMessage()
            );
        }
    }


    private void mostrarInformacion(String eliminarCompra, String s) {

    }
    @FXML
    public void verDetalle() {

        Map<String, Object> seleccion =
                tabla.getSelectionModel().getSelectedItem();

        if (seleccion == null) {
            mostrarInformacion(
                    "Aviso",
                    "Selecciona una compra para ver su detalle."
            );
            return;
        }

        try {
            String ruta = "/fxml/DetalleCompra.fxml";

            java.net.URL recurso = getClass().getResource(ruta);

            if (recurso == null) {
                throw new IllegalStateException(
                        "No se encuentra DetalleCompra.fxml"
                );
            }

            javafx.fxml.FXMLLoader loader =
                    new javafx.fxml.FXMLLoader(recurso);

            javafx.scene.Parent root = loader.load();

            DetalleCompraController controller =
                    loader.getController();

            controller.cargarDetalle(seleccion);

            javafx.stage.Stage ventana = new javafx.stage.Stage();

            ventana.setTitle("Detalle de compra");
            ventana.initModality(
                    javafx.stage.Modality.APPLICATION_MODAL
            );

            ventana.setScene(new javafx.scene.Scene(root));
            ventana.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();

            mostrarError(
                    "Error al abrir detalle",
                    e.getMessage()
            );
        }
    }

}
