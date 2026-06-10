package com.cabinet.presentation.controllers.medecin;

import com.cabinet.model.RDV;
import com.cabinet.model.Utilisateur;
import com.cabinet.presentation.util.SessionManager;
import com.cabinet.service.ConsultationService;
import com.cabinet.service.PatientService;
import com.cabinet.service.RDVService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.LocalDate;
import java.util.List;

public class DashboardMedecinController {

    @FXML private Label rdvAujourdhuiLabel;
    @FXML private Label consultationsLabel;
    @FXML private Label totalPatientsLabel;
    @FXML private TableView<RDV> tableRdvAujRDV;
    @FXML private TableColumn<RDV, String> colPatient, colHeure, colMotif, colStatut;

    private final RDVService rdvService = new RDVService();
    private final ConsultationService consultationService = new ConsultationService();
    private final PatientService patientService = new PatientService();

    @FXML
    public void initialize() {
        Utilisateur u = SessionManager.getUtilisateurConnecte();
        if (u == null) return;

        colPatient.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomPatient()));
        colHeure.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHeure() != null ? c.getValue().getHeure().toString() : ""));
        colMotif.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMotif()));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut() != null ? c.getValue().getStatut().name() : ""));

        try {
            List<RDV> rdvAujourd = rdvService.getRDVByDate(LocalDate.now());
            rdvAujourdhuiLabel.setText(String.valueOf(rdvAujourd.size()));
            tableRdvAujRDV.setItems(FXCollections.observableArrayList(rdvAujourd));

            int cs = consultationService.countConsultationsAujourdhui(u.getId());
            consultationsLabel.setText(String.valueOf(cs));

            int total = patientService.countPatients();
            totalPatientsLabel.setText(String.valueOf(total));
        } catch (Exception e) {
            rdvAujourdhuiLabel.setText("—");
        }
    }
}
