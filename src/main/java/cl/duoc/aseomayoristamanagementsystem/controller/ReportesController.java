package cl.duoc.aseomayoristamanagementsystem.controller;

import cl.duoc.aseomayoristamanagementsystem.dao.impl.ReporteDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.model.Sesion;
import cl.duoc.aseomayoristamanagementsystem.repository.ReporteRepository;
import cl.duoc.aseomayoristamanagementsystem.service.ReporteService;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReportesController {

    @FXML private DatePicker desdePicker;
    @FXML private DatePicker hastaPicker;

    @FXML private Label ventasLabel;
    @FXML private Label comprasLabel;
    @FXML private Label productosLabel;
    @FXML private Label stockBajoLabel;
    @FXML private Label estadoLabel;

    @FXML private TableView<Map<String, Object>> ventasTabla;
    @FXML private TableView<Map<String, Object>> comprasTabla;
    @FXML private TableView<Map<String, Object>> stockTabla;
    @FXML private TableView<Map<String, Object>> productosTabla;

    private final ReporteService service = new ReporteService(
            new ReporteRepository(new ReporteDAOImpl()));

    private final Locale localeChile = new Locale("es", "CL");
    private final java.text.NumberFormat moneda =
            java.text.NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    @FXML
    public void initialize() {
        LocalDate hoy = LocalDate.now();
        desdePicker.setValue(hoy.withDayOfMonth(1));
        hastaPicker.setValue(hoy);

        configurarTablas();
        actualizar();
    }

    private void configurarTablas() {
        agregarColumna(ventasTabla, "N°", "id_venta", 65);
        agregarColumna(ventasTabla, "Fecha", "fecha", 145);
        agregarColumna(ventasTabla, "Documento", "tipo_documento", 100);
        agregarColumna(ventasTabla, "Pago", "metodo_pago", 100);
        agregarColumna(ventasTabla, "Cliente", "cliente", 190);
        agregarColumna(ventasTabla, "Vendedor", "usuario", 150);
        agregarColumna(ventasTabla, "Total", "total", 120);
        agregarColumna(ventasTabla, "Estado", "estado", 100);

        agregarColumna(comprasTabla, "N°", "id_compra", 65);
        agregarColumna(comprasTabla, "Fecha", "fecha", 145);
        agregarColumna(comprasTabla, "Proveedor", "proveedor", 230);
        agregarColumna(comprasTabla, "Usuario", "usuario", 160);
        agregarColumna(comprasTabla, "Total", "total", 130);
        agregarColumna(comprasTabla, "Estado", "estado", 110);

        agregarColumna(stockTabla, "Código", "codigo", 100);
        agregarColumna(stockTabla, "Producto", "nombre", 220);
        agregarColumna(stockTabla, "Categoría", "categoria", 160);
        agregarColumna(stockTabla, "Stock", "stock", 90);
        agregarColumna(stockTabla, "Mínimo", "stock_minimo", 90);
        agregarColumna(stockTabla, "Faltantes", "unidades_faltantes", 100);

        agregarColumna(productosTabla, "Código", "codigo", 110);
        agregarColumna(productosTabla, "Producto", "nombre", 250);
        agregarColumna(productosTabla, "Unidades vendidas", "unidades_vendidas", 150);
        agregarColumna(productosTabla, "Monto vendido", "monto_vendido", 150);
    }

    private void agregarColumna(TableView<Map<String, Object>> tabla,
                                String titulo, String clave, double ancho) {
        TableColumn<Map<String, Object>, Object> columna =
                new TableColumn<>(titulo);
        columna.setPrefWidth(ancho);
        columna.setCellValueFactory(datos ->
                new ReadOnlyObjectWrapper<>(datos.getValue().get(clave)));
        columna.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Object valor, boolean vacio) {
                super.updateItem(valor, vacio);
                if (vacio || valor == null) {
                    setText(null);
                } else if (valor instanceof BigDecimal decimal) {
                    setText(moneda.format(decimal));
                } else if (valor instanceof java.sql.Timestamp timestamp) {
                    setText(timestamp.toLocalDateTime().format(
                            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")));
                } else if (valor instanceof java.sql.Date fecha) {
                    setText(fecha.toLocalDate().format(FECHA));
                } else {
                    setText(valor.toString());
                }
            }
        });
        tabla.getColumns().add(columna);
    }

    @FXML
    public void actualizar() {
        if (Sesion.getUsuario() == null ||
                !Sesion.tieneRol("ADMIN", "VENDEDOR", "BODEGA")) {
            estadoLabel.setText("No tiene permisos para consultar reportes.");
            return;
        }

        LocalDate desde = desdePicker.getValue();
        LocalDate hasta = hastaPicker.getValue();

        if (desde == null || hasta == null) {
            estadoLabel.setText("Seleccione ambas fechas.");
            return;
        }
        if (desde.isAfter(hasta)) {
            estadoLabel.setText("La fecha inicial no puede ser posterior a la fecha final.");
            return;
        }

        try {
            Map<String, Object> kpi = service.indicadores(desde, hasta);

            ventasLabel.setText(moneda.format(decimal(kpi.get("total_ventas")))
                    + "\n" + entero(kpi.get("cantidad_ventas")) + " ventas");
            comprasLabel.setText(moneda.format(decimal(kpi.get("total_compras")))
                    + "\n" + entero(kpi.get("cantidad_compras")) + " compras");
            productosLabel.setText(entero(kpi.get("productos_activos")) + " productos activos");
            stockBajoLabel.setText(entero(kpi.get("productos_bajo_minimo"))
                    + " productos requieren reposición");

            ventasTabla.setItems(FXCollections.observableArrayList(
                    service.ventas(desde, hasta)));
            comprasTabla.setItems(FXCollections.observableArrayList(
                    service.compras(desde, hasta)));
            stockTabla.setItems(FXCollections.observableArrayList(
                    service.productosBajoMinimo()));
            productosTabla.setItems(FXCollections.observableArrayList(
                    service.productosMasVendidos(desde, hasta)));

            estadoLabel.setText("Reportes actualizados: " + desde.format(FECHA)
                    + " al " + hasta.format(FECHA));
        } catch (SQLException ex) {
            ex.printStackTrace();
            estadoLabel.setText("Error al consultar reportes: " + ex.getMessage());
            new Alert(Alert.AlertType.ERROR,
                    "No fue posible cargar los reportes.\n" + ex.getMessage(),
                    ButtonType.OK).showAndWait();
        }
    }

    @FXML
    public void esteMes() {
        LocalDate hoy = LocalDate.now();
        desdePicker.setValue(hoy.withDayOfMonth(1));
        hastaPicker.setValue(hoy);
        actualizar();
    }

    @FXML
    public void limpiarFechas() {
        desdePicker.setValue(LocalDate.of(2000, 1, 1));
        hastaPicker.setValue(LocalDate.now());
        actualizar();
    }

    private BigDecimal decimal(Object valor) {
        if (valor instanceof BigDecimal b) return b;
        if (valor instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
        return BigDecimal.ZERO;
    }

    private String entero(Object valor) {
        if (valor instanceof Number n) return String.valueOf(n.intValue());
        return "0";
    }
}
