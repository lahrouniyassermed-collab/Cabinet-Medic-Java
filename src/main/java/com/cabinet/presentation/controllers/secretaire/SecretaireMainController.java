package com.cabinet.presentation.controllers.secretaire;

import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.presentation.util.NavigationUtil;
import com.cabinet.presentation.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class SecretaireMainController {

    @FXML private Label userNameLabel;
    @FXML private StackPane contentArea;

    @FXML
    public void initialize() {
        var user = SessionManager.getUtilisateurConnecte();
        if (user != null) {
            userNameLabel.setText(user.getNom());
        }
        showDashboard();
    }

    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node view = loader.load();
            contentArea.getChildren().setAll(view);
        } catch (Exception e) {
            AlertUtil.showError("Erreur de navigation", "Impossible de charger la vue : " + e.getMessage());
        }
    }

    @FXML
    public void showDashboard() {
        loadView("/fxml/secretaire/dashboard.fxml");
    }

    @FXML
    public void showPatients() {
        loadView("/fxml/secretaire/patients.fxml");
    }

    @FXML
    public void showRDV() {
        loadView("/fxml/secretaire/rdv.fxml");
    }

    @FXML
    public void showFactures() {
        loadView("/fxml/secretaire/factures.fxml");
    }

    @FXML
    public void showNotifications() {
        loadView("/fxml/secretaire/notifications.fxml");
    }

    @FXML
    public void showSituationsFinancieres() {
        loadView("/fxml/secretaire/situations-financieres.fxml");
    }

    @FXML
    public void handleDeconnexion() {
        try {
            Stage stage = (Stage) contentArea.getScene().getWindow();
            NavigationUtil.navigate(stage, "/fxml/login.fxml", "Connexion");
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Impossible de se déconnecter : " + e.getMessage());
        }
    }
}
