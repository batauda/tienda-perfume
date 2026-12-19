package com.perfumeria;

import com.perfumeria.controller.PrincipalController;
import com.perfumeria.dao.ConexionBD;
import com.perfumeria.dao.PerfumeDAOImpl;
import com.perfumeria.exception.PersistenciaException;
import com.perfumeria.repository.PerfumeRepository;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        try {
            ConexionBD.inicializarEsquema();
            PerfumeRepository repositorio = new PerfumeRepository(new PerfumeDAOImpl());
            repositorio.cargarDesdeBD();

            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/view/principal.fxml"));
            Scene escena = new Scene(loader.load());
            PrincipalController controlador = loader.getController();
            controlador.setRepositorio(repositorio);

            stage.setTitle("Tienda de Perfumes");
            stage.setScene(escena);
            stage.show();
        } catch (PersistenciaException e) {
            mostrarErrorFatal("No se pudo conectar con MySQL. Verifique que el servidor esté encendido.\n\n" + e.getMessage());
        } catch (IOException e) {
            mostrarErrorFatal("No se pudo cargar la interfaz: " + e.getMessage());
        }
    }

    private void mostrarErrorFatal(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje);
        alerta.setHeaderText("Error al iniciar");
        alerta.showAndWait();
        Platform.exit();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
