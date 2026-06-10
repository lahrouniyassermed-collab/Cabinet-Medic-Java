package com.cabinet.presentation.controllers.admin;

import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.presentation.util.NavigationUtil;
import com.cabinet.presentation.util.SessionManager;
import com.cabinet.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class AdminMainController {

    @FXML private StackPane contentArea;
    @FXML private Label userNameLabel;

    @FXML
    public void initialize() {
        if (SessionManager.getUtilisateurConnecte() != null) {
            userNameLabel.setText(SessionManager.getUtilisateurConnecte().getNom());
        }
        showDashboard();
    }

    @FXML
    public void showDashboard() { loadPage("/fxml/admin/dashboard.fxml"); }

    @FXML
    public void showUtilisateurs() { loadPage("/fxml/admin/utilisateurs.fxml"); }

    @FXML
    public void showRoles() { loadPage("/fxml/admin/roles.fxml"); }

    @FXML
    public void showActes() { loadPage("/fxml/admin/actes.fxml"); }

    @FXML
    public void showMedicaments() { loadPage("/fxml/admin/medicaments.fxml"); }

    @FXML
    public void handleDeconnexion() {
        if (AlertUtil.showConfirmation("Déconnexion", "Voulez-vous vraiment vous déconnecter ?")) {
            AuthService.getInstance().deconnecter();
            try {
                Stage stage = (Stage) contentArea.getScene().getWindow();
                NavigationUtil.navigate(stage, "/fxml/login.fxml", "Connexion");
                stage.setMaximized(false);
                stage.setWidth(800);
                stage.setHeight(540);
                stage.centerOnScreen();
            } catch (Exception e) {
                AlertUtil.showError("Erreur", e.getMessage());
            }
        }
    }

    private void loadPage(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent page = loader.load();
            contentArea.getChildren().setAll(page);
        } catch (Exception e) {
            AlertUtil.showError("Erreur de chargement", "Impossible de charger la page: " + e.getMessage());
        }
    }
}
