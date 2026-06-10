package com.cabinet.presentation.controllers.medecin;

import com.cabinet.model.Consultation;
import com.cabinet.model.DossierMedical;
import com.cabinet.model.Utilisateur;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.presentation.util.SessionManager;
import com.cabinet.service.ConsultationService;
import com.cabinet.service.PatientService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class DossiersController {

    @FXML private TableView<DossierMedical> tableDossiers;
    @FXML private TableColumn<DossierMedical, String> colId, colPatient, colDate;
    @FXML private TableView<Consultation> tableConsultations;
    @FXML private TableColumn<Consultation, String> colConsDate, colConsMedecin, colConsStatut, colConsObs;
    @FXML private TextField searchField;
    @FXML private Button btnVoirDossier, btnDemarrer;

    private final PatientService patientService = new PatientService();
    private final ConsultationService consultationService = new ConsultationService();
    private ObservableList<DossierMedical> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colPatient.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomPatient()));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateDeCreation() != null ? c.getValue().getDateDeCreation().toString() : ""));

        colConsDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate() != null ? c.getValue().getDate().toString() : ""));
        colConsMedecin.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomMedecin()));
        colConsStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut() != null ? c.getValue().getStatut().name() : ""));
        colConsObs.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getObservationMedecin()));

        FilteredList<DossierMedical> filtered = new FilteredList<>(data, p -> true);
        searchField.textProperty().addListener((obs, old, val) -> filtered.setPredicate(d -> {
            if (val == null || val.isBlank()) return true;
            return d.getNomPatient() != null && d.getNomPatient().toLowerCase().contains(val.toLowerCase());
        }));
        tableDossiers.setItems(filtered);

        tableDossiers.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            boolean h = sel != null;
            btnVoirDossier.setDisable(!h);
            btnDemarrer.setDisable(!h);
            if (sel != null) loadConsultations(sel.getId());
        });
        loadData();
    }

    private void loadData() {
        try {
            List<DossierMedical> all = patientService.getAllPatients().stream()
                .map(p -> { try { return patientService.getDossierByPatient(p.getId()); } catch (Exception e) { return null; } })
                .filter(d -> d != null)
                .toList();
            data.setAll(all);
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }

    private void loadConsultations(Long dossierId) {
        try {
            tableConsultations.setItems(FXCollections.observableArrayList(consultationService.getConsultationsByDossier(dossierId)));
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }

    @FXML
    private void handleVoirDossier() {
        DossierMedical sel = tableDossiers.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        AlertUtil.showSuccess("Dossier Médical", "Patient: " + sel.getNomPatient() + "\nCréé le: " + sel.getDateDeCreation() + "\nConsultations: " + tableConsultations.getItems().size());
    }

    @FXML
    private void handleDemarrerConsultation() {
        DossierMedical sel = tableDossiers.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        Utilisateur u = SessionManager.getUtilisateurConnecte();
        if (AlertUtil.showConfirmation("Démarrer Consultation", "Démarrer une consultation pour " + sel.getNomPatient() + " ?")) {
            try {
                consultationService.demarrerConsultation(sel.getPatientId(), u.getId());
                loadConsultations(sel.getId());
                AlertUtil.showSuccess("Succès", "Consultation démarrée.");
            } catch (Exception e) {
                AlertUtil.showError("Erreur", e.getMessage());
            }
        }
    }
}
