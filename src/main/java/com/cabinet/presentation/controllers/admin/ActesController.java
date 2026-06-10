package com.cabinet.presentation.controllers.admin;

import com.cabinet.model.Acte;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.service.ActeService;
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

public class ActesController {

    @FXML private TableView<Acte> tableActes;
    @FXML private TableColumn<Acte, String> colId, colLibelle, colCategorie, colPrix;
    @FXML private TextField searchField;
    @FXML private Button btnModifier, btnSupprimer;

    private final ActeService service = new ActeService();
    private ObservableList<Acte> data = FXCollections.observableArrayList();

    private static final List<String> CATEGORIES = List.of(
        "Consultation", "Prophylaxie", "Chirurgie", "Soins conservateurs",
        "Prothèse", "Endodontie", "Esthétique", "Radiologie"
    );

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colLibelle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLibelle()));
        colCategorie.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategorie()));
        colPrix.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f DH", c.getValue().getPrixDeBase())));

        FilteredList<Acte> filtered = new FilteredList<>(data, p -> true);
        searchField.textProperty().addListener((obs, old, val) -> filtered.setPredicate(a -> {
            if (val == null || val.isBlank()) return true;
            String q = val.toLowerCase();
            return a.getLibelle().toLowerCase().contains(q) || (a.getCategorie() != null && a.getCategorie().toLowerCase().contains(q));
        }));
        tableActes.setItems(filtered);

        tableActes.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            boolean h = sel != null;
            btnModifier.setDisable(!h);
            btnSupprimer.setDisable(!h);
        });
        loadData();
    }

    private void loadData() {
        try { data.setAll(service.getAllActes()); }
        catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
    }

    @FXML
    private void handleAjouter() {
        showDialog(null).ifPresent(a -> {
            try { service.ajouterActe(a); loadData(); AlertUtil.showSuccess("Succès", "Acte ajouté."); }
            catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
        });
    }

    @FXML
    private void handleModifier() {
        Acte sel = tableActes.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        showDialog(sel).ifPresent(a -> {
            try { service.modifierActe(a); loadData(); }
            catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
        });
    }

    @FXML
    private void handleSupprimer() {
        Acte sel = tableActes.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        if (AlertUtil.showConfirmation("Supprimer", "Supprimer l'acte " + sel.getLibelle() + " ?")) {
            try { service.supprimerActe(sel.getId()); loadData(); }
            catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
        }
    }

    private Optional<Acte> showDialog(Acte existing) {
        Dialog<Acte> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Ajouter Acte" : "Modifier Acte");
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));

        TextField libelleField = new TextField(existing != null ? existing.getLibelle() : "");
        libelleField.setPrefWidth(220);
        ChoiceBox<String> catBox = new ChoiceBox<>(FXCollections.observableArrayList(CATEGORIES));
        catBox.setValue(existing != null ? existing.getCategorie() : CATEGORIES.get(0));
        TextField prixField = new TextField(existing != null ? String.valueOf(existing.getPrixDeBase()) : "");

        grid.add(new Label("Libellé *:"), 0, 0); grid.add(libelleField, 1, 0);
        grid.add(new Label("Catégorie:"), 0, 1); grid.add(catBox, 1, 1);
        grid.add(new Label("Prix de base (DH) *:"), 0, 2); grid.add(prixField, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    Acte a = existing != null ? existing : new Acte();
                    a.setLibelle(libelleField.getText().trim());
                    a.setCategorie(catBox.getValue());
                    a.setPrixDeBase(Double.parseDouble(prixField.getText().trim()));
                    return a;
                } catch (NumberFormatException ex) {
                    AlertUtil.showError("Erreur", "Le prix doit être un nombre valide.");
                    return null;
                }
            }
            return null;
        });
        return dialog.showAndWait();
    }
}
