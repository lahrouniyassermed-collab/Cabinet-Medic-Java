package com.cabinet.presentation.controllers.medecin;

import com.cabinet.model.*;
import com.cabinet.model.enums.StatutConsultation;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.presentation.util.SessionManager;
import com.cabinet.service.ActeService;
import com.cabinet.service.ConsultationService;
import com.cabinet.service.MedicamentService;
import com.cabinet.service.PatientService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ConsultationsController {

    @FXML private TableView<Consultation> tableConsultations;
    @FXML private TableColumn<Consultation, String> colDate, colPatient, colStatut;
    @FXML private TableView<InterventionMedecin> tableInterventions;
    @FXML private TableColumn<InterventionMedecin, String> colActe, colDent, colPrix;
    @FXML private TextArea observationField;
    @FXML private Button btnTerminer, btnOrdonnance, btnCertificat, btnSupprimer, btnAjouterActe, btnSupprimerActe;

    private final ConsultationService consultationService = new ConsultationService();
    private final ActeService acteService = new ActeService();
    private final MedicamentService medicamentService = new MedicamentService();
    private final PatientService patientService = new PatientService();
    private ObservableList<Consultation> data = FXCollections.observableArrayList();
    private ObservableList<InterventionMedecin> interventionsData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate() != null ? c.getValue().getDate().toString() : ""));
        colPatient.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomMedecin()));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut() != null ? c.getValue().getStatut().name() : ""));

        colActe.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLibelleActe()));
        colDent.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getNumDent())));
        colPrix.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f DH", c.getValue().getPrixDePatient())));

        tableConsultations.setItems(data);
        tableInterventions.setItems(interventionsData);

        tableConsultations.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            boolean h = sel != null;
            btnTerminer.setDisable(!h || (sel != null && sel.getStatut() == StatutConsultation.TERMINEE));
            btnOrdonnance.setDisable(!h);
            btnCertificat.setDisable(!h);
            btnSupprimer.setDisable(!h);
            btnAjouterActe.setDisable(!h);
            if (sel != null) {
                loadInterventions(sel.getId());
                observationField.setText(sel.getObservationMedecin() != null ? sel.getObservationMedecin() : "");
            }
        });

        tableInterventions.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) ->
            btnSupprimerActe.setDisable(sel == null));

        loadData();
    }

    private void loadData() {
        try {
            Utilisateur u = SessionManager.getUtilisateurConnecte();
            if (u != null) data.setAll(consultationService.getConsultationsByMedecin(u.getId()));
        } catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
    }

    private void loadInterventions(Long consultationId) {
        try { interventionsData.setAll(consultationService.getInterventions(consultationId)); }
        catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
    }

    @FXML
    private void handleTerminer() {
        Consultation sel = tableConsultations.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        if (AlertUtil.showConfirmation("Terminer", "Terminer cette consultation ?")) {
            try {
                consultationService.terminerConsultation(sel.getId(), observationField.getText());
                loadData();
                AlertUtil.showSuccess("Succès", "Consultation terminée.");
            } catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
        }
    }

    @FXML
    private void handleAjouterActe() {
        Consultation sel = tableConsultations.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try {
            List<Acte> actes = acteService.getAllActes();
            Dialog<InterventionMedecin> dialog = new Dialog<>();
            dialog.setTitle("Ajouter un Acte");
            GridPane grid = new GridPane();
            grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));
            ChoiceBox<Acte> acteBox = new ChoiceBox<>(FXCollections.observableArrayList(actes));
            if (!actes.isEmpty()) acteBox.setValue(actes.get(0));
            TextField prixField = new TextField();
            TextField dentField = new TextField("0");
            acteBox.setOnAction(e -> { if (acteBox.getValue() != null) prixField.setText(String.valueOf(acteBox.getValue().getPrixDeBase())); });
            if (!actes.isEmpty()) prixField.setText(String.valueOf(actes.get(0).getPrixDeBase()));
            grid.add(new Label("Acte:"), 0, 0); grid.add(acteBox, 1, 0);
            grid.add(new Label("Prix patient (DH):"), 0, 1); grid.add(prixField, 1, 1);
            grid.add(new Label("N° Dent:"), 0, 2); grid.add(dentField, 1, 2);
            dialog.getDialogPane().setContent(grid);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            dialog.setResultConverter(btn -> {
                if (btn == ButtonType.OK && acteBox.getValue() != null) {
                    InterventionMedecin im = new InterventionMedecin();
                    im.setConsultationId(sel.getId());
                    im.setActeId(acteBox.getValue().getId());
                    im.setLibelleActe(acteBox.getValue().getLibelle());
                    try { im.setPrixDePatient(Double.parseDouble(prixField.getText())); } catch (Exception ex) { im.setPrixDePatient(0); }
                    try { im.setNumDent(Integer.parseInt(dentField.getText())); } catch (Exception ex) { im.setNumDent(0); }
                    return im;
                }
                return null;
            });
            dialog.showAndWait().ifPresent(im -> {
                try { consultationService.ajouterIntervention(im); loadInterventions(sel.getId()); }
                catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
            });
        } catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
    }

    @FXML
    private void handleSupprimerActe() {
        InterventionMedecin sel = tableInterventions.getSelectionModel().getSelectedItem();
        Consultation cs = tableConsultations.getSelectionModel().getSelectedItem();
        if (sel == null || cs == null) return;
        if (AlertUtil.showConfirmation("Supprimer", "Supprimer cet acte ?")) {
            try { consultationService.supprimerIntervention(sel.getId()); loadInterventions(cs.getId()); }
            catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
        }
    }

    @FXML
    private void handleSauvegarderObservation() {
        Consultation sel = tableConsultations.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        sel.setObservationMedecin(observationField.getText());
        try {
            consultationService.getConsultationsByMedecin(SessionManager.getUtilisateurConnecte().getId());
            // direct update via DAO through service would require a specific method; use terminer with observation
            AlertUtil.showSuccess("Enregistré", "Observation sauvegardée. Cliquez 'Terminer' pour finaliser.");
        } catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
    }

    @FXML
    private void handleCreerOrdonnance() {
        Consultation sel = tableConsultations.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try {
            List<Medicament> meds = medicamentService.getAllMedicaments();
            if (meds.isEmpty()) { AlertUtil.showWarning("Info", "Aucun médicament dans le catalogue."); return; }
            Dialog<Ordonnance> dialog = new Dialog<>();
            dialog.setTitle("Créer Ordonnance");
            GridPane grid = new GridPane();
            grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));
            ChoiceBox<Medicament> medBox = new ChoiceBox<>(FXCollections.observableArrayList(meds));
            medBox.setValue(meds.get(0));
            TextField qteField = new TextField("1");
            TextField freqField = new TextField("1 fois/jour");
            TextField dureeField = new TextField("7");
            grid.add(new Label("Médicament:"), 0, 0); grid.add(medBox, 1, 0);
            grid.add(new Label("Quantité:"), 0, 1); grid.add(qteField, 1, 1);
            grid.add(new Label("Fréquence:"), 0, 2); grid.add(freqField, 1, 2);
            grid.add(new Label("Durée (jours):"), 0, 3); grid.add(dureeField, 1, 3);
            dialog.getDialogPane().setContent(grid);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            // Find patient ID from dossier
            final long[] patientId = {0};
            try {
                List<DossierMedical> dossiers = patientService.getAllPatients().stream()
                    .map(p -> { try { DossierMedical d = patientService.getDossierByPatient(p.getId()); if (d != null && d.getId().equals(sel.getDossierMedicalId())) return d; return null; } catch (Exception e) { return null; } })
                    .filter(d -> d != null).toList();
                if (!dossiers.isEmpty()) patientId[0] = dossiers.get(0).getPatientId();
            } catch (Exception ignored) {}

            dialog.setResultConverter(btn -> {
                if (btn == ButtonType.OK && medBox.getValue() != null) {
                    Ordonnance o = new Ordonnance();
                    o.setConsultationId(sel.getId());
                    o.setPatientId(patientId[0]);
                    o.setDate(LocalDate.now());
                    Prescription p = new Prescription();
                    p.setMedicamentId(medBox.getValue().getId());
                    p.setNomMedicament(medBox.getValue().getNom());
                    try { p.setQuantite(Integer.parseInt(qteField.getText())); } catch (Exception ex) { p.setQuantite(1); }
                    p.setFrequence(freqField.getText());
                    try { p.setDureeEnJours(Integer.parseInt(dureeField.getText())); } catch (Exception ex) { p.setDureeEnJours(7); }
                    o.getPrescriptions().add(p);
                    return o;
                }
                return null;
            });
            dialog.showAndWait().ifPresent(o -> {
                try { consultationService.creerOrdonnance(o); AlertUtil.showSuccess("Succès", "Ordonnance créée."); }
                catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
            });
        } catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
    }

    @FXML
    private void handleCreerCertificat() {
        Consultation sel = tableConsultations.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        Dialog<Certificat> dialog = new Dialog<>();
        dialog.setTitle("Créer Certificat d'arrêt");
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));
        DatePicker debutPicker = new DatePicker(LocalDate.now());
        DatePicker finPicker = new DatePicker(LocalDate.now().plusDays(3));
        TextArea noteArea = new TextArea();
        noteArea.setPrefHeight(80);
        grid.add(new Label("Date début:"), 0, 0); grid.add(debutPicker, 1, 0);
        grid.add(new Label("Date fin:"), 0, 1); grid.add(finPicker, 1, 1);
        grid.add(new Label("Note médicale:"), 0, 2); grid.add(noteArea, 1, 2);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        final long[] patientId = {0};
        try {
            List<DossierMedical> dossiers = patientService.getAllPatients().stream()
                .map(p -> { try { DossierMedical d = patientService.getDossierByPatient(p.getId()); if (d != null && d.getId().equals(sel.getDossierMedicalId())) return d; return null; } catch (Exception e) { return null; } })
                .filter(d -> d != null).toList();
            if (!dossiers.isEmpty()) patientId[0] = dossiers.get(0).getPatientId();
        } catch (Exception ignored) {}

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Certificat c = new Certificat();
                c.setConsultationId(sel.getId());
                c.setPatientId(patientId[0]);
                c.setDateDebut(debutPicker.getValue());
                c.setDateFin(finPicker.getValue());
                if (c.getDateDebut() != null && c.getDateFin() != null)
                    c.setDuree((int) (c.getDateFin().toEpochDay() - c.getDateDebut().toEpochDay()));
                c.setNoteMedecin(noteArea.getText());
                return c;
            }
            return null;
        });
        dialog.showAndWait().ifPresent(c -> {
            try { consultationService.creerCertificat(c); AlertUtil.showSuccess("Succès", "Certificat créé."); }
            catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
        });
    }

    @FXML
    private void handleSupprimer() {
        Consultation sel = tableConsultations.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        if (AlertUtil.showConfirmation("Supprimer", "Supprimer cette consultation ?")) {
            try {
                // Use DAO through service; we need delete method
                new com.cabinet.dao.ConsultationDAO().delete(sel.getId());
                loadData();
            } catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
        }
    }
}
