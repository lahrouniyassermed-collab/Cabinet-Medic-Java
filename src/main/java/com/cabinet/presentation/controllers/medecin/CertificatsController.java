package com.cabinet.presentation.controllers.medecin;

import com.cabinet.model.Certificat;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.service.ConsultationService;
import com.cabinet.service.PatientService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.List;

public class CertificatsController {

    @FXML private TableView<Certificat> tableCertificats;
    @FXML private TableColumn<Certificat, String> colId, colPatient, colDebut, colFin, colDuree, colNote;
    @FXML private Button btnSupprimer;

    private final ConsultationService consultationService = new ConsultationService();
    private final PatientService patientService = new PatientService();
    private ObservableList<Certificat> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colPatient.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomPatient()));
        colDebut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateDebut() != null ? c.getValue().getDateDebut().toString() : ""));
        colFin.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateFin() != null ? c.getValue().getDateFin().toString() : ""));
        colDuree.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getDuree())));
        colNote.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNoteMedecin()));

        tableCertificats.setItems(data);
        tableCertificats.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> btnSupprimer.setDisable(sel == null));
        loadData();
    }

    private void loadData() {
        try {
            List<Certificat> all = new ArrayList<>();
            for (var patient : patientService.getAllPatients()) {
                all.addAll(consultationService.getCertificatsParPatient(patient.getId()));
            }
            data.setAll(all);
        } catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
    }

    @FXML
    private void handleSupprimer() {
        Certificat sel = tableCertificats.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        if (AlertUtil.showConfirmation("Supprimer", "Supprimer ce certificat ?")) {
            try { consultationService.supprimerCertificat(sel.getId()); loadData(); }
            catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
        }
    }
}
