package cl.duoc.aseomayoristamanagementsystem.controller;
import cl.duoc.aseomayoristamanagementsystem.model.Sesion; import javafx.fxml.FXML; import javafx.scene.control.*; import javafx.scene.layout.*; import java.sql.SQLException; import java.util.*;
public class ModuleController
{
    @FXML protected Label tituloLabel,estadoLabel;
    @FXML protected TableView<Map<String,Object>> tabla;
    @FXML protected TextField filtroField;
    protected String modulo="Módulo";
    @FXML public void initialize() throws SQLException {
        if(tituloLabel!=null)tituloLabel.setText(modulo);
        if(estadoLabel!=null)estadoLabel.setText("Sesión: "+(Sesion.getUsuario()==null?"":Sesion.getUsuario().getNombre()));
    }
    @FXML public void actualizar() throws SQLException {
        if(estadoLabel!=null)estadoLabel.setText("Vista actualizada");
    }
    @FXML public void nuevo()
    {
        if(estadoLabel!=null)estadoLabel.setText("Formulario de nuevo registro: completar datos en el módulo");
    }
    @FXML public void editar()
    {
        if(estadoLabel!=null)estadoLabel.setText("Seleccione un registro para editar");
    }
    @FXML public void eliminar()
    {
        if(estadoLabel!=null)estadoLabel.setText("Seleccione un registro para eliminar");
    }
}
