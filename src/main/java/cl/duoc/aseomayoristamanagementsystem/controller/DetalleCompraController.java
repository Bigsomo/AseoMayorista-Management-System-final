
package cl.duoc.aseomayoristamanagementsystem.controller;

import cl.duoc.aseomayoristamanagementsystem.dao.impl.CompraDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.model.Registro;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DetalleCompraController {

    @FXML private Label idCompraLabel;
    @FXML private Label proveedorLabel;
    @FXML private Label fechaLabel;
    @FXML private Label usuarioLabel;
    @FXML private Label totalLabel;

    @FXML private TableView<Registro> tablaDetalle;

    @FXML private TableColumn<Registro, Object> colCodigo;
    @FXML private TableColumn<Registro, Object> colProducto;
    @FXML private TableColumn<Registro, Object> colCantidad;
    @FXML private TableColumn<Registro, Object> colPrecio;
    @FXML private TableColumn<Registro, Object> colSubtotal;

    private final CompraDAOImpl compraDAO = new CompraDAOImpl();

    private final ObservableList<Registro> datos =
            FXCollections.observableArrayList();

    private final NumberFormat formatoMoneda =
            NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        configurarTabla();
    }

    private void configurarTabla() {

        configurarColumna(colCodigo, "codigo");
        configurarColumna(colProducto, "producto");
        configurarColumna(colCantidad, "cantidad");
        configurarColumna(colPrecio, "precio_unitario");
        configurarColumna(colSubtotal, "subtotal");

        tablaDetalle.setItems(datos);
    }

    private void configurarColumna(
            TableColumn<Registro, Object> columna,
            String campo) {

        columna.setCellValueFactory(
                celda -> new ReadOnlyObjectWrapper<>(
                        celda.getValue().get(campo)
                )
        );
    }

    public void cargarDetalle(Map<String, Object> compra) {

        idCompraLabel.setText(
                String.valueOf(compra.get("id_compra"))
        );

        proveedorLabel.setText(
                String.valueOf(compra.get("proveedor"))
        );

        fechaLabel.setText(
                String.valueOf(compra.get("fecha"))
        );

        usuarioLabel.setText(
                String.valueOf(compra.get("usuario"))
        );

        totalLabel.setText(
                formatoMoneda.format(
                        new BigDecimal(compra.get("total").toString())
                )
        );

        try {
            int idCompra = ((Number) compra.get("id_compra")).intValue();

            List<Registro> detalles =
                    compraDAO.listarDetalleCompra(idCompra);

            datos.setAll(detalles);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void cerrar() {
        Stage ventana = (Stage) tablaDetalle.getScene().getWindow();
        ventana.close();
    }
}
