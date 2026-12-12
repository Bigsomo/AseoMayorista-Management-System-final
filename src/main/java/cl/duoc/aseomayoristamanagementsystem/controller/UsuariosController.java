package cl.duoc.aseomayoristamanagementsystem.controller;

import cl.duoc.aseomayoristamanagementsystem.dao.impl.UsuarioDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.model.Sesion;
import cl.duoc.aseomayoristamanagementsystem.model.Usuario;
import cl.duoc.aseomayoristamanagementsystem.service.UsuarioService;
import javafx.collections.FXCollections; import javafx.fxml.FXML; import javafx.scene.control.*;

public class UsuariosController
{
 @FXML private TableView<Usuario> tablaUsuarios;
 @FXML private TableColumn<Usuario,Number> colId;
 @FXML private TableColumn<Usuario,String> colNombre,colUsername,colRol,colEstado;
 @FXML private TextField nombreField,usernameField;
 @FXML private PasswordField passwordField;
 @FXML private ComboBox<String> rolCombo;
 @FXML private Label estadoLabel;
 private final UsuarioService service=new UsuarioService(new UsuarioDAOImpl());
 private Usuario seleccionado;
 @FXML public void initialize()
 {
  if(!Sesion.tieneRol("ADMIN"))
  {
   aviso("Solo ADMIN puede administrar usuarios.");
   return;
  }
  rolCombo.setItems(FXCollections.observableArrayList("ADMIN","VENDEDOR","BODEGA"));
  colId.setCellValueFactory(v->new javafx.beans.property.SimpleIntegerProperty(v.getValue().getId()));
  colNombre.setCellValueFactory(v->new javafx.beans.property.SimpleStringProperty(v.getValue().getNombre()));colUsername.setCellValueFactory(v->new javafx.beans.property.SimpleStringProperty(v.getValue().getUsername()));
  colRol.setCellValueFactory(v->new javafx.beans.property.SimpleStringProperty(v.getValue().getRol()));
  colEstado.setCellValueFactory(v->new javafx.beans.property.SimpleStringProperty(v.getValue().isActivo()?"Activo":"Inactivo"));tablaUsuarios.getSelectionModel().selectedItemProperty().addListener((o,a,b)->cargarSeleccion(b));actualizar();}
 @FXML public void actualizar()
 {
  try
  {
   tablaUsuarios.setItems(FXCollections.observableArrayList(service.listar()));
   estado("Usuarios cargados: "+tablaUsuarios.getItems().size());
  }
  catch(Exception e)
  {
   aviso("No se pudieron cargar usuarios: "+e.getMessage());
  }
 }
 @FXML public void nuevo(){seleccionado=null;
  tablaUsuarios.getSelectionModel().clearSelection();
  nombreField.clear();usernameField.clear();
  passwordField.clear();
  rolCombo.setValue("VENDEDOR");
  estado("Nuevo usuario: complete los datos.");
 }
 @FXML public void guardar()
 {
  try
  {
   if(!Sesion.tieneRol("ADMIN"))
    throw new IllegalStateException("Acceso denegado.");
   if(seleccionado==null)service.crear(nombreField.getText(),usernameField.getText(),passwordField.getText(),rolCombo.getValue());
   else service.actualizar(seleccionado.getId(),nombreField.getText(),usernameField.getText(),passwordField.getText(),rolCombo.getValue());
   actualizar();
   nuevo();
   estado("Usuario guardado correctamente.");
  }
  catch(Exception e)
  {
   aviso("No se pudo guardar: "+e.getMessage());
  }
 }
 @FXML public void cambiarEstado()
 {
  try
  {
   Usuario u=tablaUsuarios.getSelectionModel().getSelectedItem();
   if(u==null)
    throw new IllegalArgumentException("Seleccione un usuario.");
   if(u.getId()==Sesion.getUsuario().getId())
    throw new IllegalArgumentException("No puede desactivar su propia cuenta.");
   service.cambiarEstado(u.getId(),u.isActivo()?false:true);
   actualizar();
   estado("Estado actualizado.");
  }
  catch(Exception e){aviso(e.getMessage());
  }
 }
 private void cargarSeleccion(Usuario u)
 {
  if(u==null)return;
  seleccionado=u;
  nombreField.setText(u.getNombre());
  usernameField.setText(u.getUsername());
  passwordField.clear();
  rolCombo.setValue(u.getRol());
  estado("Editando usuario #"+u.getId()+". Deje contraseña vacía para conservarla.");
 }
 private void estado(String s){if(estadoLabel!=null)estadoLabel.setText(s);
 }
 private void aviso(String s)
 {
  estado(s);
  new Alert(Alert.AlertType.WARNING,s).showAndWait();
 }
}
