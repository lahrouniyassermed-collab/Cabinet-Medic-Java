package com.cabinet.presentation.controllers.admin;

import com.cabinet.dao.RoleDAO;
import com.cabinet.model.Role;
import com.cabinet.presentation.util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.Optional;

public class RolesController {

    @FXML private TableView<Role> tableRoles;
    @FXML private TableColumn<Role, String> colId, colLibelle, colPrivileges;
    @FXML private Button btnModifier, btnSupprimer;

    private final RoleDAO roleDAO = new RoleDAO();
    private ObservableList<Role> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colLibelle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLibelle()));
        colPrivileges.setCellValueFactory(c -> new SimpleStringProperty(String.join(", ", c.getValue().getPrivileges())));
        tableRoles.setItems(data);

        tableRoles.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            boolean h = sel != null;
            btnModifier.setDisable(!h);
            btnSupprimer.setDisable(!h);
        });
        loadData();
    }

    private void loadData() {
        try { data.setAll(roleDAO.findAll()); }
        catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
    }

    @FXML
    private void handleAjouter() {
        showDialog(null).ifPresent(r -> {
            try { roleDAO.save(r); loadData(); AlertUtil.showSuccess("Succès", "Rôle ajouté."); }
            catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
        });
    }

    @FXML
    private void handleModifier() {
        Role sel = tableRoles.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        showDialog(sel).ifPresent(r -> {
            try { roleDAO.update(r); loadData(); }
            catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
        });
    }

    @FXML
    private void handleSupprimer() {
        Role sel = tableRoles.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        if (AlertUtil.showConfirmation("Supprimer", "Supprimer le rôle " + sel.getLibelle() + " ?")) {
            try { roleDAO.delete(sel.getId()); loadData(); }
            catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
        }
    }

    private Optional<Role> showDialog(Role existing) {
        Dialog<Role> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Ajouter Rôle" : "Modifier Rôle");
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));
        TextField libelleField = new TextField(existing != null ? existing.getLibelle() : "");
        TextField privsField = new TextField(existing != null ? String.join(",", existing.getPrivileges()) : "");
        grid.add(new Label("Libellé *:"), 0, 0); grid.add(libelleField, 1, 0);
        grid.add(new Label("Privilèges (séparés par ,):"), 0, 1); grid.add(privsField, 1, 1);
        privsField.setPrefWidth(250);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Role r = existing != null ? existing : new Role();
                r.setLibelle(libelleField.getText().trim());
                if (!privsField.getText().isBlank()) {
                    r.setPrivileges(FXCollections.observableArrayList(privsField.getText().split(",")));
                }
                return r;
            }
            return null;
        });
        return dialog.showAndWait();
    }
}
