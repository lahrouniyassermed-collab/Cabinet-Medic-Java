package com.cabinet;

import com.cabinet.dao.DatabaseInitializer;
import com.cabinet.presentation.util.NavigationUtil;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        DatabaseInitializer.initialize();
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        NavigationUtil.navigate(primaryStage, "/fxml/login.fxml", "Connexion");
        primaryStage.setResizable(true);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
