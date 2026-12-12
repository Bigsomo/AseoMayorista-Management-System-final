package cl.duoc.aseomayoristamanagementsystem.controller;

import cl.duoc.aseomayoristamanagementsystem.model.ClienteVenta;
import cl.duoc.aseomayoristamanagementsystem.model.ProductoVenta;
import cl.duoc.aseomayoristamanagementsystem.model.Sesion;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DashboardController {
    @FXML private Label usuarioLabel;
    @FXML private BorderPane rootPane;
    @FXML private Button productosButton;
    @FXML private Button categoriasButton;
    @FXML private Button proveedoresButton;
    @FXML private Button clientesButton;
    @FXML private Button inventarioButton;
    @FXML private Button comprasButton;
    @FXML private Button ventasButton;
    @FXML private Button reportesButton;
    @FXML private Button usuariosButton;

    private static final Map<String, String[]> PERMISOS = Map.of(
            "productos", new String[]{"ADMIN", "VENDEDOR", "BODEGA"},
            "categorias", new String[]{"ADMIN", "BODEGA"},
            "proveedores", new String[]{"ADMIN", "BODEGA"},
            "clientes", new String[]{"ADMIN", "VENDEDOR"},
            "inventario", new String[]{"ADMIN", "BODEGA"},
            "compras", new String[]{"ADMIN", "BODEGA"},
            "ventas", new String[]{"ADMIN", "VENDEDOR"},
            "reportes", new String[]{"ADMIN", "VENDEDOR", "BODEGA"},
            "usuarios", new String[]{"ADMIN"}
    );

    @FXML
    public void initialize() {
        if (Sesion.getUsuario() != null) {
            usuarioLabel.setText(Sesion.getUsuario().getNombre()
                    + " | " + Sesion.getUsuario().getRol());
        }

        configurarPermiso(productosButton, "productos");
        configurarPermiso(categoriasButton, "categorias");
        configurarPermiso(proveedoresButton, "proveedores");
        configurarPermiso(clientesButton, "clientes");
        configurarPermiso(inventarioButton, "inventario");
        configurarPermiso(comprasButton, "compras");
        configurarPermiso(ventasButton, "ventas");
        configurarPermiso(reportesButton, "reportes");
        configurarPermiso(usuariosButton, "usuarios");
    }

    private void configurarPermiso(Button boton, String modulo) {
        if (boton == null) {
            return;
        }
        boolean autorizado = Sesion.tieneRol(PERMISOS.get(modulo));
        boton.setDisable(!autorizado);
        boton.setOpacity(autorizado ? 1.0 : 0.45);
        boton.setTooltip(new javafx.scene.control.Tooltip(
                autorizado ? "Abrir módulo" : "No tiene privilegios para este módulo"));
    }

    public void abrir(String vista) {
        String[] rolesPermitidos = PERMISOS.get(vista);
        if (rolesPermitidos == null || !Sesion.tieneRol(rolesPermitidos)) {
            mostrarAviso("Tu usuario no tiene privilegios para acceder a este módulo.");
            return;
        }
        try {
            var recurso = Objects.requireNonNull(
                    getClass().getResource("/fxml/" + vista + ".fxml"),
                    "No se encontró /fxml/" + vista + ".fxml"
            );

            var loader = new FXMLLoader(recurso);
            Parent contenido = loader.load();

            rootPane.setCenter(contenido);

        } catch (Exception exception) {

            // Se conserva el detalle completo para identificar errores FXML, Java o SQL.
            StringWriter detalle = new StringWriter();
            exception.printStackTrace(new PrintWriter(detalle));

            System.err.println("Error al abrir el módulo " + vista + ":");
            System.err.println(detalle);

            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error al abrir módulo");
            alerta.setHeaderText("No se pudo abrir la vista: " + vista);
            alerta.setContentText(exception.getMessage());
            alerta.showAndWait();
        }
        try {
            var recurso = Objects.requireNonNull(
                    getClass().getResource("/fxml/" + vista + ".fxml"),
                    "No se encontró /fxml/" + vista + ".fxml"
            );
            var loader = new FXMLLoader(recurso);
            var contenido = loader.load();
            rootPane.setCenter((Node) contenido);
        } catch (Exception exception) {
            // Se conserva el detalle completo para identificar errores FXML, Java o SQL.
            StringWriter detalle = new StringWriter();
            exception.printStackTrace(new PrintWriter(detalle));
            System.err.println("Error al abrir el módulo " + vista + ":");
            System.err.println(detalle);

            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Error al abrir módulo");
            error.setHeaderText("No se pudo abrir el módulo: " + vista);
            error.setContentText("Revise el detalle técnico para identificar la causa. "
                    + "Si necesita soporte, copie el texto de la sección Detalles.");

            TextArea detallesTecnicos = new TextArea(detalle.toString());
            detallesTecnicos.setEditable(false);
            detallesTecnicos.setWrapText(false);
            detallesTecnicos.setMaxWidth(Double.MAX_VALUE);
            detallesTecnicos.setMaxHeight(Double.MAX_VALUE);
            error.getDialogPane().setExpandableContent(detallesTecnicos);
            error.getDialogPane().setExpanded(true);
            error.showAndWait();
        }
    }

    private void mostrarAviso(String mensaje) {
        new Alert(Alert.AlertType.WARNING, mensaje).showAndWait();
    }

    @FXML public void inicio() { rootPane.setCenter(null); }
    @FXML public List<ProductoVenta> productos() { abrir("productos");
        return null;
    }
    @FXML public void categorias() { abrir("categorias"); }
    @FXML public void proveedores() { abrir("proveedores"); }
    @FXML public List<ClienteVenta> clientes() {
        abrir("clientes");
        return null;
    }
    @FXML public void inventario() { abrir("inventario"); }
    @FXML public void compras() { abrir("compras"); }
    @FXML public void ventas() { abrir("ventas"); }
    @FXML public void reportes() { abrir("reportes"); }
    @FXML public void usuarios() { abrir("usuarios"); }

    @FXML
    public void cerrarSesion() {
        Sesion.cerrar();
        try {
            Stage stage = (Stage) rootPane.getScene().getWindow();
            var login = FXMLLoader.load(Objects.requireNonNull(
                    getClass().getResource("/fxml/login.fxml")));
            Scene scene = new Scene((Parent)login, 520, 420);
            scene.getStylesheets().add(Objects.requireNonNull(
                    getClass().getResource("/css/styles.css")).toExternalForm());
            stage.setScene(scene);
        } catch (Exception exception) {
            exception.printStackTrace();
            mostrarAviso("No se pudo volver al inicio de sesión.");
        }
    }
}
