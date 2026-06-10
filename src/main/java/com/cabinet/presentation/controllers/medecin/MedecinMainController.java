package com.cabinet.presentation.controllers.medecin;

import com.cabinet.model.Medecin;
import com.cabinet.model.Utilisateur;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.presentation.util.NavigationUtil;
import com.cabinet.presentation.util.SessionManager;
import com.cabinet.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MedecinMainController {

    @FXML private StackPane contentArea;
    @FXML private Label userNameLabel;
    @FXML private Label specialiteLabel;

    @FXML
    public void initialize() {
        Utilisateur u = SessionManager.getUtilisateurConnecte();
        if (u != null) {
            userNameLabel.setText(u.getNom());
            if (u instanceof Medecin m && m.getSpecialite() != null) {
                specialiteLabel.setText(m.getSpecialite());
            }
        }
        showDashboard();
    }

    @FXML public void showDashboard() { loadPage("/fxml/medecin/dashboard.fxml"); }
    @FXML public void showDossiers() { loadPage("/fxml/medecin/dossiers.fxml"); }
    @FXML public void showConsultations() { loadPage("/fxml/medecin/consultations.fxml"); }
    @FXML public void showOrdonnances() { loadPage("/fxml/medecin/ordonnances.fxml"); }
    @FXML public void showCertificats() { loadPage("/fxml/medecin/certificats.fxml"); }
    @FXML public void showRDV() { loadPage("/fxml/medecin/rdv-medecin.fxml"); }

    @FXML
    public void handleDeconnexion() {
        if (AlertUtil.showConfirmation("Déconnexion", "Voulez-vous vraiment vous déconnecter ?")) {
            AuthService.getInstance().deconnecter();
            try {
                Stage stage = (Stage) contentArea.getScene().getWindow();
                NavigationUtil.navigate(stage, "/fxml/login.fxml", "Connexion");
                stage.setMaximized(false);
                stage.setWidth(800); stage.setHeight(540);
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
            AlertUtil.showError("Erreur de chargement", e.getMessage());
        }
    }
}
