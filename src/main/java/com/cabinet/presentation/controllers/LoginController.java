package com.cabinet.presentation.controllers;

import com.cabinet.model.Utilisateur;
import com.cabinet.model.enums.TypeUtilisateur;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.presentation.util.NavigationUtil;
import com.cabinet.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField loginField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
        passwordField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) handleLogin();
        });
    }

    @FXML
    private void handleLogin() {
        String login = loginField.getText().trim();
        String password = passwordField.getText();

        if (login.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs.");
            return;
        }

        try {
            Utilisateur user = AuthService.getInstance().connecter(login, password);
            Stage stage = (Stage) loginButton.getScene().getWindow();
            redirectByRole(user, stage);
        } catch (Exception e) {
            showError(e.getMessage());
            passwordField.clear();
        }
    }

    private void redirectByRole(Utilisateur user, Stage stage) throws Exception {
        if (user.getTypeUtilisateur() == TypeUtilisateur.ADMIN) {
            NavigationUtil.navigate(stage, "/fxml/admin/admin-main.fxml", "Administration");
        } else if (user.getTypeUtilisateur() == TypeUtilisateur.MEDECIN) {
            NavigationUtil.navigate(stage, "/fxml/medecin/medecin-main.fxml", "Espace Médecin");
        } else if (user.getTypeUtilisateur() == TypeUtilisateur.SECRETAIRE) {
            NavigationUtil.navigate(stage, "/fxml/secretaire/secretaire-main.fxml", "Espace Secrétaire");
        }
        stage.setMaximized(true);
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
