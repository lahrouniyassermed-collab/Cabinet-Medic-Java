package com.cabinet.presentation.controllers.secretaire;

import com.cabinet.model.Patient;
import com.cabinet.model.RDV;
import com.cabinet.model.Utilisateur;
import com.cabinet.model.enums.StatutRDV;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.service.PatientService;
import com.cabinet.service.RDVService;
import com.cabinet.service.UtilisateurService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class RDVController {

    @FXML private DatePicker datePicker;
    @FXML private TableView<RDV> tableRDV;
    @FXML private TableColumn<RDV, Long> colRdvId;
    @FXML private TableColumn<RDV, String> colRdvPatient;
    @FXML private TableColumn<RDV, String> colRdvMedecin;
    @FXML private TableColumn<RDV, LocalDate> colRdvDate;
    @FXML private TableColumn<RDV, LocalTime> colRdvHeure;
    @FXML private TableColumn<RDV, String> colRdvMotif;
    @FXML private TableColumn<RDV, StatutRDV> colRdvStatut;

    private final RDVService rdvService = new RDVService();
    private final PatientService patientService = new PatientService();
    private final UtilisateurService utilisateurService = new UtilisateurService();
    private ObservableList<RDV> rdvList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupColumns();
        setupRowFactory();
        setupDatePickerListener();
        loadAllRDV();
    }

    private void setupColumns() {
        colRdvId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colRdvPatient.setCellValueFactory(new PropertyValueFactory<>("nomPatient"));
        colRdvMedecin.setCellValueFactory(new PropertyValueFactory<>("nomMedecin"));
        colRdvDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colRdvHeure.setCellValueFactory(new PropertyValueFactory<>("heure"));
        colRdvMotif.setCellValueFactory(new PropertyValueFactory<>("motif"));
        colRdvStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        tableRDV.setItems(rdvList);
    }

    private void setupRowFactory() {
        tableRDV.setRowFactory(tv -> new TableRow<RDV>() {
            @Override
            protected void updateItem(RDV item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("row-confirme", "row-planifie", "row-annule", "row-termine");
                if (item == null || empty) {
                    setStyle("");
                } else if (item.getStatut() == StatutRDV.CONFIRME) {
                    setStyle("-fx-background-color: #d4edda;");
                } else if (item.getStatut() == StatutRDV.PLANIFIE) {
                    setStyle("-fx-background-color: #fff3cd;");
                } else if (item.getStatut() == StatutRDV.ANNULE) {
                    setStyle("-fx-background-color: #f8d7da;");
                } else if (item.getStatut() == StatutRDV.TERMINE) {
                    setStyle("-fx-background-color: #e2e3e5;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    private void setupDatePickerListener() {
        datePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadRDVByDate(newVal);
            }
        });
    }

    private void loadAllRDV() {
        try {
            rdvList.setAll(rdvService.getAllRDV());
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Impossible de charger les rendez-vous : " + e.getMessage());
        }
    }

    private void loadRDVByDate(LocalDate date) {
        try {
            rdvList.setAll(rdvService.getRDVByDate(date));
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Impossible de filtrer les rendez-vous : " + e.getMessage());
        }
    }

    @FXML
    public void handleTousRDV() {
        datePicker.setValue(null);
        loadAllRDV();
    }

    @FXML
    public void handlePlanifier() {
        try {
            List<Patient> patients = patientService.getAllPatients();
            List<Utilisateur> medecins = utilisateurService.getMedecins();

            Dialog<RDV> dialog = new Dialog<>();
            dialog.setTitle("Planifier un rendez-vous");
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20));

            ChoiceBox<Patient> patientChoice = new ChoiceBox<>(FXCollections.observableArrayList(patients));
            ChoiceBox<Utilisateur> medecinChoice = new ChoiceBox<>(FXCollections.observableArrayList(medecins));
            DatePicker datePicker = new DatePicker(LocalDate.now());
            TextField heureField = new TextField();
            heureField.setPromptText("HH:mm");
            TextField motifField = new TextField();
            motifField.setPromptText("Motif de la consultation");

            grid.add(new Label("Patient :"), 0, 0);
            grid.add(patientChoice, 1, 0);
            grid.add(new Label("Médecin :"), 0, 1);
            grid.add(medecinChoice, 1, 1);
            grid.add(new Label("Date :"), 0, 2);
            grid.add(datePicker, 1, 2);
            grid.add(new Label("Heure (HH:mm) :"), 0, 3);
            grid.add(heureField, 1, 3);
            grid.add(new Label("Motif :"), 0, 4);
            grid.add(motifField, 1, 4);

            dialog.getDialogPane().setContent(grid);

            dialog.setResultConverter(buttonType -> {
                if (buttonType == ButtonType.OK) {
                    Patient patient = patientChoice.getValue();
                    Utilisateur medecin = medecinChoice.getValue();
                    if (patient == null) {
                        AlertUtil.showError("Erreur", "Veuillez sélectionner un patient.");
                        return null;
                    }
                    if (medecin == null) {
                        AlertUtil.showError("Erreur", "Veuillez sélectionner un médecin.");
                        return null;
                    }
                    LocalTime heure;
                    try {
                        heure = LocalTime.parse(heureField.getText().trim(), DateTimeFormatter.ofPattern("HH:mm"));
                    } catch (Exception e) {
                        AlertUtil.showError("Format invalide", "L'heure doit être au format HH:mm.");
                        return null;
                    }
                    RDV rdv = new RDV();
                    rdv.setPatientId(patient.getId());
                    rdv.setNomPatient(patient.getNom());
                    rdv.setMedecinId(medecin.getId());
                    rdv.setNomMedecin(medecin.getNom());
                    rdv.setDate(datePicker.getValue());
                    rdv.setHeure(heure);
                    rdv.setMotif(motifField.getText().trim());
                    return rdv;
                }
                return null;
            });

            Optional<RDV> result = dialog.showAndWait();
            result.ifPresent(rdv -> {
                try {
                    rdvService.planifierRDV(rdv);
                    loadAllRDV();
                    AlertUtil.showSuccess("Succès", "Rendez-vous planifié avec succès.");
                } catch (Exception e) {
                    AlertUtil.showError("Erreur", "Impossible de planifier le rendez-vous : " + e.getMessage());
                }
            });
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Erreur lors du chargement des données : " + e.getMessage());
        }
    }

    @FXML
    public void handleConfirmer() {
        RDV selected = tableRDV.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Sélection requise", "Veuillez sélectionner un rendez-vous à confirmer.");
            return;
        }
        try {
            rdvService.confirmerRDV(selected.getId());
            loadAllRDV();
            AlertUtil.showSuccess("Succès", "Rendez-vous confirmé.");
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Impossible de confirmer le rendez-vous : " + e.getMessage());
        }
    }

    @FXML
    public void handleAnnuler() {
        RDV selected = tableRDV.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Sélection requise", "Veuillez sélectionner un rendez-vous à annuler.");
            return;
        }
        if (AlertUtil.showConfirmation("Confirmation", "Êtes-vous sûr de vouloir annuler ce rendez-vous ?")) {
            try {
                rdvService.annulerRDV(selected.getId());
                loadAllRDV();
                AlertUtil.showSuccess("Succès", "Rendez-vous annulé.");
            } catch (Exception e) {
                AlertUtil.showError("Erreur", "Impossible d'annuler le rendez-vous : " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleSupprimer() {
        RDV selected = tableRDV.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Sélection requise", "Veuillez sélectionner un rendez-vous à supprimer.");
            return;
        }
        if (AlertUtil.showConfirmation("Confirmation", "Êtes-vous sûr de vouloir supprimer ce rendez-vous ?")) {
            try {
                rdvService.supprimerRDV(selected.getId());
                loadAllRDV();
                AlertUtil.showSuccess("Succès", "Rendez-vous supprimé.");
            } catch (Exception e) {
                AlertUtil.showError("Erreur", "Impossible de supprimer le rendez-vous : " + e.getMessage());
            }
        }
    }
}
