package cl.duoc.aseomayoristamanagementsystem;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

/** Punto de entrada de la aplicación AseoMayorista. */
public class Main extends Application {

    @Override
    public void start(Stage escenario) throws Exception {
        var recurso = Objects.requireNonNull(
                getClass().getResource("/fxml/login.fxml"),
                "No se encontró la vista de inicio de sesión."
        );
        var raiz = FXMLLoader.load(recurso);
        var escena = new Scene((Parent) raiz, 520, 420);
        escena.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/css/styles.css")
        ).toExternalForm());

        escenario.setTitle("AseoMayorista | Inicio de sesión");
        escenario.setMinWidth(520);
        escenario.setMinHeight(420);
        escenario.setScene(escena);
        escenario.show();
    }

    public static void main(String[] argumentos) {
        launch(argumentos);
    }
}
