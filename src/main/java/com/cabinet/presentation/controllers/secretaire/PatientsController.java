package com.cabinet.presentation.controllers.secretaire;

import com.cabinet.model.Antecedent;
import com.cabinet.model.Patient;
import com.cabinet.model.enums.NiveauRisque;
import com.cabinet.model.enums.Sexe;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.service.PatientService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.util.Optional;

public class PatientsController {

    @FXML private TextField searchField;
    @FXML private TableView<Patient> tablePatients;
    @FXML private TableColumn<Patient, Long> colId;
    @FXML private TableColumn<Patient, String> colNom;
    @FXML private TableColumn<Patient, LocalDate> colDateNaissance;
    @FXML private TableColumn<Patient, Sexe> colSexe;
    @FXML private TableColumn<Patient, String> colTelephone;
    @FXML private TableColumn<Patient, String> colAssurance;

    @FXML private TableView<Antecedent> tableAntecedents;
    @FXML private TableColumn<Antecedent, Long> colAntecId;
    @FXML private TableColumn<Antecedent, String> colAntecCategorie;
    @FXML private TableColumn<Antecedent, NiveauRisque> colAntecNiveau;
    @FXML private TableColumn<Antecedent, String> colAntecDescription;

    private final PatientService patientService = new PatientService();
    private ObservableList<Patient> patientsList = FXCollections.observableArrayList();
    private FilteredList<Patient> filteredPatients;
    private ObservableList<Antecedent> antecedentsList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupColumns();
        setupSearch();
        setupSelectionListener();
        loadPatients();
    }

    private void setupColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colDateNaissance.setCellValueFactory(new PropertyValueFactory<>("dateNaissance"));
        colSexe.setCellValueFactory(new PropertyValueFactory<>("sexe"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colAssurance.setCellValueFactory(new PropertyValueFactory<>("assurance"));

        colAntecId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colAntecCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colAntecNiveau.setCellValueFactory(new PropertyValueFactory<>("niveauDeRisque"));
        colAntecDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        tableAntecedents.setItems(antecedentsList);
    }

    private void setupSearch() {
        filteredPatients = new FilteredList<>(patientsList, p -> true);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredPatients.setPredicate(patient -> {
                if (newVal == null || newVal.isBlank()) return true;
                String lower = newVal.toLowerCase();
                return patient.getNom() != null && patient.getNom().toLowerCase().contains(lower)
                        || (patient.getTelephone() != null && patient.getTelephone().contains(newVal))
                        || (patient.getAssurance() != null && patient.getAssurance().toLowerCase().contains(lower));
            });
        });
        tablePatients.setItems(filteredPatients);
    }

    private void setupSelectionListener() {
        tablePatients.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadAntecedents(newVal);
            } else {
                antecedentsList.clear();
            }
        });
    }

    private void loadPatients() {
        try {
            patientsList.setAll(patientService.getAllPatients());
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Impossible de charger les patients : " + e.getMessage());
        }
    }

    private void loadAntecedents(Patient patient) {
        try {
            antecedentsList.setAll(patientService.getAntecedentsByPatient(patient.getId()));
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Impossible de charger les antécédents : " + e.getMessage());
        }
    }

    @FXML
    public void handleAjouter() {
        Dialog<Patient> dialog = createPatientDialog(null);
        Optional<Patient> result = dialog.showAndWait();
        result.ifPresent(p -> {
            try {
                patientService.ajouterPatient(p);
                loadPatients();
                AlertUtil.showSuccess("Succès", "Patient ajouté avec succès.");
            } catch (Exception e) {
                AlertUtil.showError("Erreur", "Impossible d'ajouter le patient : " + e.getMessage());
            }
        });
    }

    @FXML
    public void handleModifier() {
        Patient selected = tablePatients.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Sélection requise", "Veuillez sélectionner un patient à modifier.");
            return;
        }
        Dialog<Patient> dialog = createPatientDialog(selected);
        Optional<Patient> result = dialog.showAndWait();
        result.ifPresent(p -> {
            try {
                patientService.modifierPatient(p);
                loadPatients();
                AlertUtil.showSuccess("Succès", "Patient modifié avec succès.");
            } catch (Exception e) {
                AlertUtil.showError("Erreur", "Impossible de modifier le patient : " + e.getMessage());
            }
        });
    }

    @FXML
    public void handleSupprimer() {
        Patient selected = tablePatients.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Sélection requise", "Veuillez sélectionner un patient à supprimer.");
            return;
        }
        if (AlertUtil.showConfirmation("Confirmation", "Êtes-vous sûr de vouloir supprimer ce patient ?")) {
            try {
                patientService.supprimerPatient(selected.getId());
                loadPatients();
                antecedentsList.clear();
                AlertUtil.showSuccess("Succès", "Patient supprimé avec succès.");
            } catch (Exception e) {
                AlertUtil.showError("Erreur", "Impossible de supprimer le patient : " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleVoirDossier() {
        Patient selected = tablePatients.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Sélection requise", "Veuillez sélectionner un patient.");
            return;
        }
        try {
            var dossier = patientService.getDossierByPatient(selected.getId());
            String info = "Patient : " + selected.getNom() + "\n"
                    + "Date de naissance : " + (selected.getDateNaissance() != null ? selected.getDateNaissance() : "N/A") + "\n"
                    + "Sexe : " + (selected.getSexe() != null ? selected.getSexe() : "N/A") + "\n"
                    + "Adresse : " + (selected.getAdresse() != null ? selected.getAdresse() : "N/A") + "\n"
                    + "Téléphone : " + (selected.getTelephone() != null ? selected.getTelephone() : "N/A") + "\n"
                    + "Assurance : " + (selected.getAssurance() != null ? selected.getAssurance() : "N/A") + "\n"
                    + (dossier != null ? "Dossier médical ID : " + dossier.getId() : "Pas de dossier médical");
            AlertUtil.showSuccess("Dossier du patient", info);
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Impossible de charger le dossier : " + e.getMessage());
        }
    }

    @FXML
    public void handleAjouterAntecedent() {
        Patient selected = tablePatients.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Sélection requise", "Veuillez sélectionner un patient.");
            return;
        }
        Dialog<Antecedent> dialog = createAntecedentDialog(selected.getId());
        Optional<Antecedent> result = dialog.showAndWait();
        result.ifPresent(a -> {
            try {
                patientService.ajouterAntecedent(a);
                loadAntecedents(selected);
                AlertUtil.showSuccess("Succès", "Antécédent ajouté avec succès.");
            } catch (Exception e) {
                AlertUtil.showError("Erreur", "Impossible d'ajouter l'antécédent : " + e.getMessage());
            }
        });
    }

    @FXML
    public void handleSupprimerAntecedent() {
        Antecedent selected = tableAntecedents.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showError("Sélection requise", "Veuillez sélectionner un antécédent à supprimer.");
            return;
        }
        if (AlertUtil.showConfirmation("Confirmation", "Êtes-vous sûr de vouloir supprimer cet antécédent ?")) {
            try {
                patientService.supprimerAntecedent(selected.getId());
                Patient patient = tablePatients.getSelectionModel().getSelectedItem();
                if (patient != null) loadAntecedents(patient);
                AlertUtil.showSuccess("Succès", "Antécédent supprimé avec succès.");
            } catch (Exception e) {
                AlertUtil.showError("Erreur", "Impossible de supprimer l'antécédent : " + e.getMessage());
            }
        }
    }

    private Dialog<Patient> createPatientDialog(Patient existing) {
        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Ajouter un patient" : "Modifier le patient");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nomField = new TextField();
        nomField.setPromptText("Nom complet");
        DatePicker dateNaissancePicker = new DatePicker();
        ChoiceBox<Sexe> sexeChoice = new ChoiceBox<>(FXCollections.observableArrayList(Sexe.values()));
        TextField adresseField = new TextField();
        adresseField.setPromptText("Adresse");
        TextField telephoneField = new TextField();
        telephoneField.setPromptText("Téléphone");
        TextField assuranceField = new TextField();
        assuranceField.setPromptText("Assurance");

        if (existing != null) {
            nomField.setText(existing.getNom());
            dateNaissancePicker.setValue(existing.getDateNaissance());
            sexeChoice.setValue(existing.getSexe());
            adresseField.setText(existing.getAdresse());
            telephoneField.setText(existing.getTelephone());
            assuranceField.setText(existing.getAssurance());
        }

        grid.add(new Label("Nom :"), 0, 0);
        grid.add(nomField, 1, 0);
        grid.add(new Label("Date de naissance :"), 0, 1);
        grid.add(dateNaissancePicker, 1, 1);
        grid.add(new Label("Sexe :"), 0, 2);
        grid.add(sexeChoice, 1, 2);
        grid.add(new Label("Adresse :"), 0, 3);
        grid.add(adresseField, 1, 3);
        grid.add(new Label("Téléphone :"), 0, 4);
        grid.add(telephoneField, 1, 4);
        grid.add(new Label("Assurance :"), 0, 5);
        grid.add(assuranceField, 1, 5);

        dialog.getDialogPane().setContent(grid);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.setDisable(nomField.getText().isBlank());
        nomField.textProperty().addListener((obs, o, n) -> okButton.setDisable(n == null || n.isBlank()));

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                Patient p = existing != null ? existing : new Patient();
                p.setNom(nomField.getText().trim());
                p.setDateNaissance(dateNaissancePicker.getValue());
                p.setSexe(sexeChoice.getValue());
                p.setAdresse(adresseField.getText().trim());
                p.setTelephone(telephoneField.getText().trim());
                p.setAssurance(assuranceField.getText().trim());
                return p;
            }
            return null;
        });

        return dialog;
    }

    private Dialog<Antecedent> createAntecedentDialog(Long patientId) {
        Dialog<Antecedent> dialog = new Dialog<>();
        dialog.setTitle("Ajouter un antécédent");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField categorieField = new TextField();
        categorieField.setPromptText("Catégorie");
        ChoiceBox<NiveauRisque> niveauChoice = new ChoiceBox<>(FXCollections.observableArrayList(NiveauRisque.values()));
        TextField descriptionField = new TextField();
        descriptionField.setPromptText("Description");

        grid.add(new Label("Catégorie :"), 0, 0);
        grid.add(categorieField, 1, 0);
        grid.add(new Label("Niveau de risque :"), 0, 1);
        grid.add(niveauChoice, 1, 1);
        grid.add(new Label("Description :"), 0, 2);
        grid.add(descriptionField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.setDisable(true);
        categorieField.textProperty().addListener((obs, o, n) -> okButton.setDisable(n == null || n.isBlank()));

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                Antecedent a = new Antecedent();
                a.setPatientId(patientId);
                a.setCategorie(categorieField.getText().trim());
                a.setNiveauDeRisque(niveauChoice.getValue());
                a.setDescription(descriptionField.getText().trim());
                return a;
            }
            return null;
        });

        return dialog;
    }
}
