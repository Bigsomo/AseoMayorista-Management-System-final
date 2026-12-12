package cl.duoc.aseomayoristamanagementsystem.controller;

import cl.duoc.aseomayoristamanagementsystem.dao.impl.UsuarioDAOImpl;
import cl.duoc.aseomayoristamanagementsystem.model.Sesion;
import cl.duoc.aseomayoristamanagementsystem.service.AutenticacionService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.Objects;

/** Controla la autenticación y el acceso inicial al panel principal. */
public class LoginController {

    @FXML private TextField usuarioField;
    @FXML private PasswordField passwordField;
    @FXML private Label mensajeLabel;

    private final AutenticacionService autenticacion =
            new AutenticacionService(new UsuarioDAOImpl());

    @FXML
    public void ingresar() {
        try {
            String usuario = usuarioField.getText() == null
                    ? ""
                    : usuarioField.getText().trim();
            String contrasena = passwordField.getText() == null
                    ? ""
                    : passwordField.getText();

            var resultado = autenticacion.login(usuario, contrasena);
            if (resultado.isEmpty()) {
                mensajeLabel.setText("Usuario o contraseña incorrectos.");
                passwordField.clear();
                return;
            }

            Sesion.iniciar(resultado.get());
            abrirPanelPrincipal();
        } catch (Exception excepcion) {
            mensajeLabel.setText("No se pudo iniciar sesión: " + excepcion.getMessage());
            excepcion.printStackTrace();
        }
    }

    /** Cambia la escena después de validar las credenciales. */
    private void abrirPanelPrincipal() throws Exception {
        Stage escenario = (Stage) usuarioField.getScene().getWindow();
        var recurso = Objects.requireNonNull(
                getClass().getResource("/fxml/dashboard.fxml"),
                "No se encontró el panel principal."
        );
        var raiz = FXMLLoader.load(recurso);
        var escena = new Scene((Parent) raiz, 1200, 760);
        escena.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/css/styles.css")
        ).toExternalForm());

        escenario.setScene(escena);
        escenario.setTitle("AseoMayorista | Panel principal");
        escenario.centerOnScreen();
    }
}
