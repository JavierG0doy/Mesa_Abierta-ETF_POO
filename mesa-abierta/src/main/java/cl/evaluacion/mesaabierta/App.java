package cl.evaluacion.mesaabierta;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start (Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader (App.class.getResource ("/cl/evaluacion/mesaabierta/view/principal-view.fxml"));
        stage.setTitle ("Mesa Abierta — Administración de Actividades");
        stage.setScene (new Scene (loader.load ()));
        stage.show ();
    }

    public static void main (String[] args) {
        launch (args);
    }
}