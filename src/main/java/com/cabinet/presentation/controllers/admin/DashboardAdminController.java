package com.cabinet.presentation.controllers.admin;

import com.cabinet.service.ActeService;
import com.cabinet.service.UtilisateurService;
import com.cabinet.model.enums.TypeUtilisateur;
import javafx.fxml.FXML;
import javafx.scene.control.Label;


public class DashboardAdminController {

    @FXML private Label totalUsersLabel;
    @FXML private Label totalMedecinsLabel;
    @FXML private Label totalSecretairesLabel;
    @FXML private Label totalActesLabel;
    @FXML private Label sysInfoLabel;

    private final UtilisateurService utilisateurService = new UtilisateurService();
    private final ActeService acteService = new ActeService();

    @FXML
    public void initialize() {
        try {
            int totalUsers = utilisateurService.getAllUtilisateurs().size();
            int medecins = utilisateurService.getMedecins().size();
            int secretaires = utilisateurService.getSecretaires().size();
            int actes = acteService.getAllActes().size();

            totalUsersLabel.setText(String.valueOf(totalUsers));
            totalMedecinsLabel.setText(String.valueOf(medecins));
            totalSecretairesLabel.setText(String.valueOf(secretaires));
            totalActesLabel.setText(String.valueOf(actes));

            sysInfoLabel.setText("Système opérationnel | Base de données connectée");
        } catch (Exception e) {
            sysInfoLabel.setText("Erreur de chargement: " + e.getMessage());
        }
    }
}
