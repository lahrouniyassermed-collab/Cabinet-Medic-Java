package com.cabinet.presentation.controllers.medecin;

import com.cabinet.model.Ordonnance;
import com.cabinet.model.Prescription;
import com.cabinet.model.Utilisateur;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.presentation.util.SessionManager;
import com.cabinet.service.ConsultationService;
import com.cabinet.service.PatientService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.List;

public class OrdonnancesController {

    @FXML private TableView<Ordonnance> tableOrdonnances;
    @FXML private TableColumn<Ordonnance, String> colId, colPatient, colDate;
    @FXML private TableView<Prescription> tablePrescriptions;
    @FXML private TableColumn<Prescription, String> colMed, colQte, colFreq, colDuree;
    @FXML private Button btnSupprimer;

    private final ConsultationService consultationService = new ConsultationService();
    private final PatientService patientService = new PatientService();
    private ObservableList<Ordonnance> data = FXCollections.observableArrayList();
    private ObservableList<Prescription> prescData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colPatient.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomPatient()));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate() != null ? c.getValue().getDate().toString() : ""));

        colMed.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomMedicament()));
        colQte.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantite())));
        colFreq.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFrequence()));
        colDuree.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getDureeEnJours())));

        tableOrdonnances.setItems(data);
        tablePrescriptions.setItems(prescData);

        tableOrdonnances.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            btnSupprimer.setDisable(sel == null);
            if (sel != null) prescData.setAll(sel.getPrescriptions());
        });
        loadData();
    }

    private void loadData() {
        try {
            Utilisateur u = SessionManager.getUtilisateurConnecte();
            if (u == null) return;
            List<Ordonnance> all = new ArrayList<>();
            for (var patient : patientService.getAllPatients()) {
                all.addAll(consultationService.getOrdonnancesParPatient(patient.getId()));
            }
            data.setAll(all);
        } catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
    }

    @FXML
    private void handleSupprimer() {
        Ordonnance sel = tableOrdonnances.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        if (AlertUtil.showConfirmation("Supprimer", "Supprimer cette ordonnance ?")) {
            try {
                new com.cabinet.dao.OrdonnanceDAO().delete(sel.getId());
                loadData();
            } catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
        }
    }
}
