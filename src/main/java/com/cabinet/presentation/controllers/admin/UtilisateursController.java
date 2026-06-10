package com.cabinet.presentation.controllers.admin;

import com.cabinet.dao.RoleDAO;
import com.cabinet.model.*;
import com.cabinet.model.enums.Sexe;
import com.cabinet.model.enums.TypeUtilisateur;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.service.UtilisateurService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.List;
import java.util.Optional;

public class UtilisateursController {

    @FXML private TableView<Utilisateur> tableUtilisateurs;
    @FXML private TableColumn<Utilisateur, String> colId, colNom, colLogin, colEmail, colType, colRole, colStatut;
    @FXML private TextField searchField;
    @FXML private Button btnReinitMdp, btnToggle, btnSupprimer;

    private final UtilisateurService service = new UtilisateurService();
    private ObservableList<Utilisateur> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        colLogin.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLogin()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTypeUtilisateur() != null ? c.getValue().getTypeUtilisateur().name() : ""));
        colRole.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole() != null ? c.getValue().getRole().getLibelle() : "—"));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isActif() ? "Actif" : "Inactif"));

        FilteredList<Utilisateur> filtered = new FilteredList<>(data, p -> true);
        searchField.textProperty().addListener((obs, old, val) -> filtered.setPredicate(u -> {
            if (val == null || val.isBlank()) return true;
            String q = val.toLowerCase();
            return u.getNom().toLowerCase().contains(q) || u.getLogin().toLowerCase().contains(q);
        }));
        tableUtilisateurs.setItems(filtered);

        tableUtilisateurs.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            boolean hasSelection = sel != null;
            btnReinitMdp.setDisable(!hasSelection);
            btnToggle.setDisable(!hasSelection);
            btnSupprimer.setDisable(!hasSelection);
        });

        loadData();
    }

    private void loadData() {
        try {
            data.setAll(service.getAllUtilisateurs());
        } catch (Exception e) {
            AlertUtil.showError("Erreur", e.getMessage());
        }
    }

    @FXML
    private void handleAjouter() {
        Dialog<Utilisateur> dialog = buildUserDialog(null);
        Optional<Utilisateur> result = dialog.showAndWait();
        result.ifPresent(u -> {
            try {
                service.ajouterUtilisateur(u, u.getMotDePasse());
                loadData();
                AlertUtil.showSuccess("Succès", "Utilisateur ajouté avec succès.");
            } catch (Exception e) {
                AlertUtil.showError("Erreur", e.getMessage());
            }
        });
    }

    @FXML
    private void handleReinitMdp() {
        Utilisateur selected = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        TextInputDialog d = new TextInputDialog("newPassword123");
        d.setTitle("Réinitialiser mot de passe");
        d.setHeaderText("Nouveau mot de passe pour " + selected.getNom());
        d.setContentText("Nouveau mot de passe:");
        d.showAndWait().ifPresent(pwd -> {
            try {
                service.reinitialiserMotDePasse(selected.getId(), pwd);
                AlertUtil.showSuccess("Succès", "Mot de passe réinitialisé.");
            } catch (Exception e) {
                AlertUtil.showError("Erreur", e.getMessage());
            }
        });
    }

    @FXML
    private void handleToggleActif() {
        Utilisateur selected = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        String action = selected.isActif() ? "désactiver" : "activer";
        if (AlertUtil.showConfirmation("Confirmation", "Voulez-vous " + action + " cet utilisateur ?")) {
            try {
                service.toggleActif(selected.getId());
                loadData();
            } catch (Exception e) {
                AlertUtil.showError("Erreur", e.getMessage());
            }
        }
    }

    @FXML
    private void handleSupprimer() {
        Utilisateur selected = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (AlertUtil.showConfirmation("Supprimer", "Supprimer l'utilisateur " + selected.getNom() + " ?")) {
            try {
                service.supprimerUtilisateur(selected.getId());
                loadData();
            } catch (Exception e) {
                AlertUtil.showError("Erreur", e.getMessage());
            }
        }
    }

    private Dialog<Utilisateur> buildUserDialog(Utilisateur existing) {
        Dialog<Utilisateur> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Ajouter Utilisateur" : "Modifier Utilisateur");

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nomField = new TextField(existing != null ? existing.getNom() : "");
        TextField loginField = new TextField(existing != null ? existing.getLogin() : "");
        TextField emailField = new TextField(existing != null ? existing.getEmail() : "");
        TextField telField = new TextField(existing != null ? existing.getTel() : "");
        PasswordField pwdField = new PasswordField();
        ChoiceBox<TypeUtilisateur> typeBox = new ChoiceBox<>(FXCollections.observableArrayList(TypeUtilisateur.values()));
        typeBox.setValue(existing != null ? existing.getTypeUtilisateur() : TypeUtilisateur.MEDECIN);
        TextField specialiteField = new TextField(existing instanceof Medecin m ? m.getSpecialite() : "");

        grid.add(new Label("Nom *:"), 0, 0); grid.add(nomField, 1, 0);
        grid.add(new Label("Login *:"), 0, 1); grid.add(loginField, 1, 1);
        grid.add(new Label("Email:"), 0, 2); grid.add(emailField, 1, 2);
        grid.add(new Label("Téléphone:"), 0, 3); grid.add(telField, 1, 3);
        grid.add(new Label("Mot de passe *:"), 0, 4); grid.add(pwdField, 1, 4);
        grid.add(new Label("Type *:"), 0, 5); grid.add(typeBox, 1, 5);
        grid.add(new Label("Spécialité (médecin):"), 0, 6); grid.add(specialiteField, 1, 6);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                TypeUtilisateur type = typeBox.getValue();
                Utilisateur u;
                if (type == TypeUtilisateur.MEDECIN) {
                    Medecin m = new Medecin();
                    m.setSpecialite(specialiteField.getText());
                    u = m;
                } else if (type == TypeUtilisateur.SECRETAIRE) {
                    u = new Secretaire();
                } else {
                    u = new Admin();
                }
                u.setNom(nomField.getText().trim());
                u.setLogin(loginField.getText().trim());
                u.setEmail(emailField.getText().trim());
                u.setTel(telField.getText().trim());
                u.setMotDePasse(pwdField.getText());
                u.setTypeUtilisateur(type);
                if (existing != null) u.setId(existing.getId());
                return u;
            }
            return null;
        });
        return dialog;
    }
}
