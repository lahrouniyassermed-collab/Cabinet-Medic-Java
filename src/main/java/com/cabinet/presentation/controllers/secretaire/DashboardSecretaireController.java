package com.cabinet.presentation.controllers.secretaire;

import com.cabinet.model.RDV;
import com.cabinet.model.enums.StatutFacture;
import com.cabinet.service.FactureService;
import com.cabinet.service.NotificationService;
import com.cabinet.service.PatientService;
import com.cabinet.service.RDVService;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.presentation.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class DashboardSecretaireController {

    @FXML private Label totalPatientsLabel;
    @FXML private Label rdvAujourdhuiLabel;
    @FXML private Label facturesEnAttenteLabel;
    @FXML private Label notifNonLuesLabel;

    @FXML private TableView<RDV> tableRdvAujourdhui;
    @FXML private TableColumn<RDV, String> colRdvPatient;
    @FXML private TableColumn<RDV, String> colRdvHeure;
    @FXML private TableColumn<RDV, String> colRdvMotif;
    @FXML private TableColumn<RDV, String> colRdvStatut;

    private final PatientService patientService = new PatientService();
    private final RDVService rdvService = new RDVService();
    private final FactureService factureService = new FactureService();
    private final NotificationService notificationService = new NotificationService();

    @FXML
    public void initialize() {
        setupTable();
        loadStats();
        loadTodayRDV();
    }

    private void setupTable() {
        colRdvPatient.setCellValueFactory(new PropertyValueFactory<>("nomPatient"));
        colRdvHeure.setCellValueFactory(new PropertyValueFactory<>("heure"));
        colRdvMotif.setCellValueFactory(new PropertyValueFactory<>("motif"));
        colRdvStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
    }

    private void loadStats() {
        try {
            int totalPatients = patientService.countPatients();
            totalPatientsLabel.setText(String.valueOf(totalPatients));
        } catch (Exception e) {
            totalPatientsLabel.setText("?");
        }

        try {
            int rdvAujourdhui = rdvService.countRDVAujourdhui();
            rdvAujourdhuiLabel.setText(String.valueOf(rdvAujourdhui));
        } catch (Exception e) {
            rdvAujourdhuiLabel.setText("?");
        }

        try {
            long enAttente = factureService.getAllFactures().stream()
                    .filter(f -> f.getStatut() == StatutFacture.EN_ATTENTE)
                    .count();
            facturesEnAttenteLabel.setText(String.valueOf(enAttente));
        } catch (Exception e) {
            facturesEnAttenteLabel.setText("?");
        }

        try {
            var user = SessionManager.getUtilisateurConnecte();
            if (user != null) {
                int nonLues = notificationService.countNonLues(user.getId());
                notifNonLuesLabel.setText(String.valueOf(nonLues));
            } else {
                notifNonLuesLabel.setText("0");
            }
        } catch (Exception e) {
            notifNonLuesLabel.setText("?");
        }
    }

    private void loadTodayRDV() {
        try {
            List<RDV> rdvs = rdvService.getRDVByDate(LocalDate.now());
            tableRdvAujourdhui.setItems(FXCollections.observableArrayList(rdvs));
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Impossible de charger les RDV du jour : " + e.getMessage());
        }
    }
}
