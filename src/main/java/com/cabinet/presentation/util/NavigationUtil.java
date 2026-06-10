package com.cabinet.presentation.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class NavigationUtil {

    public static void navigate(Stage stage, String fxmlPath, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(NavigationUtil.class.getResource(fxmlPath));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        scene.getStylesheets().add(NavigationUtil.class.getResource("/css/style.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Cabinet Dentaire - " + title);
        stage.show();
    }

    public static <T> T openModal(String fxmlPath, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(NavigationUtil.class.getResource(fxmlPath));
        Parent root = loader.load();
        Stage modal = new Stage();
        modal.setTitle(title);
        modal.initModality(Modality.APPLICATION_MODAL);
        Scene scene = new Scene(root);
        scene.getStylesheets().add(NavigationUtil.class.getResource("/css/style.css").toExternalForm());
        modal.setScene(scene);
        modal.showAndWait();
        return loader.getController();
    }

    public static <T> T loadFXML(String fxmlPath) throws IOException {
        FXMLLoader loader = new FXMLLoader(NavigationUtil.class.getResource(fxmlPath));
        loader.load();
        return loader.getController();
    }
}
