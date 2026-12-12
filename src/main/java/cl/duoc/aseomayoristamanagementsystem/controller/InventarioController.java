
package cl.duoc.aseomayoristamanagementsystem.controller;

import cl.duoc.aseomayoristamanagementsystem.dao.impl.ProductoDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.model.Producto;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InventarioController extends ModuleController {

    private final ProductoDAOImpl productoDAO = new ProductoDAOImpl();

    private final ObservableList<Map<String, Object>> datos =
            FXCollections.observableArrayList();

    public InventarioController() {
        modulo = "Inventario";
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

        agregarColumna("ID", "id_producto", 60);
        agregarColumna("Código", "codigo", 110);
        agregarColumna("Producto", "nombre", 240);
        agregarColumna("Categoría", "categoria", 140);
        agregarColumna("Proveedor", "proveedor", 170);
        agregarColumna("Stock actual", "stock", 100);
        agregarColumna("Stock mínimo", "stock_minimo", 100);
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

            List<Producto> productos = productoDAO.listarActivos();

            String filtro = filtroField.getText();

            for (Producto producto : productos) {

                Map<String, Object> fila = new LinkedHashMap<>();

                fila.put("id_producto", producto.getIdProducto());
                fila.put("codigo", producto.getCodigo());
                fila.put("nombre", producto.getNombre());
                fila.put("categoria", producto.getCategoria());
                fila.put("proveedor", producto.getProveedor());
                fila.put("stock", producto.getStock());
                fila.put("stock_minimo", producto.getStockMinimo());

                String estado;

                if (producto.getStock() <= 0) {
                    estado = "SIN STOCK";
                } else if (producto.getStock() <= producto.getStockMinimo()) {
                    estado = "STOCK BAJO";
                } else {
                    estado = "DISPONIBLE";
                }

                fila.put("estado", estado);

                if (filtro == null || filtro.isBlank()
                        || fila.toString().toLowerCase()
                        .contains(filtro.toLowerCase())) {
                    datos.add(fila);
                }
            }

            estadoLabel.setText(
                    "Productos en inventario: " + datos.size()
            );

            System.out.println(
                    "PRODUCTOS ENCONTRADOS: " + productos.size()
            );

            System.out.println(
                    "PRODUCTOS CARGADOS: " + datos.size()
            );

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarError("Error al cargar inventario", e.getMessage());
        }
    }


    @FXML
    @Override
    public void nuevo() {
        try {
            String ruta = "/fxml/FormularioMovimiento.fxml";

            java.net.URL recurso = getClass().getResource(ruta);

            if (recurso == null) {
                mostrarError(
                        "Formulario no encontrado",
                        "No se encuentra el archivo: " + ruta
                );
                return;
            }

            javafx.fxml.FXMLLoader loader =
                    new javafx.fxml.FXMLLoader(recurso);

            javafx.scene.Parent root = loader.load();

            javafx.stage.Stage ventana =
                    new javafx.stage.Stage();

            ventana.setTitle("Registrar movimiento de inventario");

            ventana.initModality(
                    javafx.stage.Modality.APPLICATION_MODAL
            );

            ventana.setScene(new javafx.scene.Scene(root));
            ventana.setResizable(false);
            ventana.showAndWait();

            actualizar();

        } catch (Exception e) {
            e.printStackTrace();

            mostrarError(
                    "Error al abrir formulario",
                    e.getMessage()
            );
        }
    }


    @FXML
    @Override
    public void editar() {
        mostrarInformacion(
                "Inventario",
                "La modificación de existencias se realizará mediante ajustes de inventario."
        );
    }

    @FXML
    @Override
    public void eliminar() {
        mostrarInformacion(
                "Inventario",
                "Los productos no se eliminarán desde esta pantalla."
        );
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
