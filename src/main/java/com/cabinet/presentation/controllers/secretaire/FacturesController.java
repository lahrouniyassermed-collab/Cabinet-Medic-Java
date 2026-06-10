package com.cabinet.presentation.controllers.secretaire;

import com.cabinet.model.Facture;
import com.cabinet.model.Patient;
import com.cabinet.model.enums.StatutFacture;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.service.FactureService;
import com.cabinet.service.PatientService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class FacturesController {

    @FXML private TextField searchField;
    @FXML private TableView<Facture> tableFactures;
    @FXML private TableColumn<Facture, Long> colFactId;
    @FXML private TableColumn<Facture, String> colFactPatient;
    @FXML private TableColumn<Facture, Double> colFactTotal;
    @FXML private TableColumn<Facture, Double> colFactPaye;
    @FXML private TableColumn<Facture, Double> colFactReste;
    @FXML private TableColumn<Facture, StatutFacture> colFactStatut;
    @FXML private TableColumn<Facture, LocalDateTime> colFactDate;

    private final FactureService factureService = new FactureService();
    private final PatientService patientService = new PatientService();
    private ObservableList<Facture> facturesList = FXCollections.observableArrayList();
    private FilteredList<Facture> filteredFactures;

    @FXML
    public void initialize() {
        setupColumns();
        setupRowFactory();
        setupSearch();
        loadFactures();
    }

    private void setupColumns() {
        colFactId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFactPatient.setCellValueFactory(new PropertyValueFactory<>("nomPatient"));
        colFactTotal.setCellValueFactory(new PropertyValueFactory<>("totalFacture"));
        colFactPaye.setCellValueFactory(new PropertyValueFactory<>("totalPaye"));
        colFactReste.setCellValueFactory(new PropertyValueFactory<>("reste"));
        colFactStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colFactDate.setCellValueFactory(new PropertyValueFactory<>("dateFacture"));
    }

    private void setupRowFactory() {
        tableFactures.setRowFactory(tv -> new TableRow<Facture>() {
            @Override
            protected void updateItem(Facture item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (item.getStatut() == StatutFacture.PAYE) {
                    setStyle("-fx-background-color: #d4edda;");
                } else if (item.getStatut() == StatutFacture.PARTIELLEMENT_PAYE) {
                    setStyle("-fx-background-color: #fff3cd;");
                } else if (item.getStatut() == StatutFacture.EN_ATTENTE) {
                    setStyle("-fx-background-color: #f8d7da;");
                } else if (item.getStatut() == StatutFacture.ANNULE) {
                    setStyle("-fx-background-color: #e2e3e5;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    private void setupSearch() {
        filteredFactures = new FilteredList<>(facturesList, f -> true);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredFactures.setPredicate(facture -> {
                if (newVal == null || newVal.isBlank()) return true;
                String lower = newVal.toLowerCase();
                return facture.getNomPatient() != null && facture.getNomPatient().toLowerCase().contains(lower)
                        || (facture.getStatut() != null && facture.getStatut().name().toLowerCase().contains(lower));
            });
        });
        tableFactures.setItems(filteredFactures);
    }

    private void loadFactures() {
        try {
            facturesList.setAll(factureService.getAllFactures());
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Impossible de charger les factures : " + e.getMessage());
        }
    }

    @FXML
    public void handleNouvelle() {
        try {
            List<Patient> patients = patientService.getAllPatients();

            Dialog<Facture> dialog = new Dialog<>();
            dialog.setTitle("Nouvelle facture");
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20));

            ChoiceBox<Patient> patientChoice = new ChoiceBox<>(FXCollections.observableArrayList(patients));
            TextField totalField = new TextField();
            totalField.setPromptText("Montant total (DH)");
            TextField payeField = new TextField("0");
            payeField.setPromptText("Montant payé initialement (DH)");

            grid.add(new Label("Patient :"), 0, 0);
            grid.add(patientChoice, 1, 0);
            grid.add(new Label("Total (DH) :"), 0, 1);
            grid.add(totalField, 1, 1);
            grid.add(new Label("Payé initialement (DH) :"), 0, 2);
            grid.add(payeField, 1, 2);

            dialog.getDialogPane().setContent(grid);

            dialog.setResultConverter(buttonType -> {
                if (buttonType == ButtonType.OK) {
                    Patient patient = patientChoice.getValue();
                    if (patient == null) {
                        AlertUtil.showError("Erreur", "Veuillez sélectionner un patient.");
                        return null;
                    }
                    double total, paye;
                    try {
                        total = Double.parseDouble(totalField.getText().trim());
                        paye = Double.parseDouble(payeField.getText().trim());
                    } catch (NumberFormatException e) {
                        AlertUtil.showError("Format invalide", "Veuillez entrer des montants valides.");
                        return null;
                    }
                    Facture f = new Facture();
                    f.setPatientId(patient.getId());
                    f.setNomPatient(patient.getNom());
                    f.setTotalFacture(total);
                    f.setTotalPaye(paye);
                    f.setDateFacture(LocalDateTime.now());
                    return f;
                }
                return null;
            });

            Optional<Facture> result = dialog.showAndWait();
            result.ifPresent(f -> {
                try {
                    factureService.creerFacture(f);
                    loadFactures();
                    AlertUtil.showSuccess("Succès", "Facture créée avec succès.");
                } catch (Exception e) {
                    AlertUtil.showError("Erreur", "Impossible de créer la facture : " + e.getMessage());
                }
            });
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Erreur lors du chargement des données : " + e.getMessage());
        }
    }

    @FXML
    public void handleEnregistrerPaiement() {
        Facture selected = tableFactures.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Sélection requise", "Veuillez sélectionner une facture.");
            return;
        }
        TextInputDialog inputDialog = new TextInputDialog();
        inputDialog.setTitle("Enregistrer un paiement");
        inputDialog.setHeaderText("Facture de : " + selected.getNomPatient());
        inputDialog.setContentText("Montant payé (DH) :");

        Optional<String> result = inputDialog.showAndWait();
        result.ifPresent(value -> {
            try {
                double montant = Double.parseDouble(value.trim());
                factureService.enregistrerPaiement(selected.getId(), montant);
                loadFactures();
                AlertUtil.showSuccess("Succès", "Paiement enregistré avec succès.");
            } catch (NumberFormatException e) {
                AlertUtil.showError("Format invalide", "Veuillez entrer un montant valide.");
            } catch (Exception e) {
                AlertUtil.showError("Erreur", "Impossible d'enregistrer le paiement : " + e.getMessage());
            }
        });
    }

    @FXML
    public void handleAnnuler() {
        Facture selected = tableFactures.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Sélection requise", "Veuillez sélectionner une facture à annuler.");
            return;
        }
        if (AlertUtil.showConfirmation("Confirmation", "Êtes-vous sûr de vouloir annuler cette facture ?")) {
            try {
                factureService.annulerFacture(selected.getId());
                loadFactures();
                AlertUtil.showSuccess("Succès", "Facture annulée.");
            } catch (Exception e) {
                AlertUtil.showError("Erreur", "Impossible d'annuler la facture : " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleSupprimer() {
        Facture selected = tableFactures.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Sélection requise", "Veuillez sélectionner une facture à supprimer.");
            return;
        }
        if (AlertUtil.showConfirmation("Confirmation", "Êtes-vous sûr de vouloir supprimer cette facture ?")) {
            try {
                factureService.supprimerFacture(selected.getId());
                loadFactures();
                AlertUtil.showSuccess("Succès", "Facture supprimée.");
            } catch (Exception e) {
                AlertUtil.showError("Erreur", "Impossible de supprimer la facture : " + e.getMessage());
            }
        }
    }
}
