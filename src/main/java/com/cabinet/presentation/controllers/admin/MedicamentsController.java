package com.cabinet.presentation.controllers.admin;

import com.cabinet.model.Medicament;
import com.cabinet.model.enums.FormeMedicament;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.service.MedicamentService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.Optional;

public class MedicamentsController {

    @FXML private TableView<Medicament> tableMedicaments;
    @FXML private TableColumn<Medicament, String> colNom, colLabo, colType, colForme, colPrix, colRemb, colStock;
    @FXML private TextField searchField;
    @FXML private Button btnModifier, btnSupprimer;

    private final MedicamentService service = new MedicamentService();
    private ObservableList<Medicament> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        colLabo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLaboratoire()));
        colType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType()));
        colForme.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getForme() != null ? c.getValue().getForme().name() : ""));
        colPrix.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f DH", c.getValue().getPrixUnitaire())));
        colRemb.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isRemboursable() ? "Oui" : "Non"));
        colStock.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getQuantite())));

        FilteredList<Medicament> filtered = new FilteredList<>(data, p -> true);
        searchField.textProperty().addListener((obs, old, val) -> filtered.setPredicate(m -> {
            if (val == null || val.isBlank()) return true;
            String q = val.toLowerCase();
            return m.getNom().toLowerCase().contains(q) || (m.getLaboratoire() != null && m.getLaboratoire().toLowerCase().contains(q));
        }));
        tableMedicaments.setItems(filtered);

        tableMedicaments.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            boolean h = sel != null;
            btnModifier.setDisable(!h);
            btnSupprimer.setDisable(!h);
        });
        loadData();
    }

    private void loadData() {
        try { data.setAll(service.getAllMedicaments()); }
        catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
    }

    @FXML
    private void handleAjouter() {
        showDialog(null).ifPresent(m -> {
            try { service.ajouterMedicament(m); loadData(); AlertUtil.showSuccess("Succès", "Médicament ajouté."); }
            catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
        });
    }

    @FXML
    private void handleModifier() {
        Medicament sel = tableMedicaments.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        showDialog(sel).ifPresent(m -> {
            try { service.modifierMedicament(m); loadData(); }
            catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
        });
    }

    @FXML
    private void handleSupprimer() {
        Medicament sel = tableMedicaments.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        if (AlertUtil.showConfirmation("Supprimer", "Supprimer le médicament " + sel.getNom() + " ?")) {
            try { service.supprimerMedicament(sel.getId()); loadData(); }
            catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
        }
    }

    private Optional<Medicament> showDialog(Medicament existing) {
        Dialog<Medicament> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Ajouter Médicament" : "Modifier Médicament");
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(20));

        TextField nomField = new TextField(existing != null ? existing.getNom() : "");
        nomField.setPrefWidth(200);
        TextField laboField = new TextField(existing != null ? existing.getLaboratoire() : "");
        TextField typeField = new TextField(existing != null ? existing.getType() : "");
        TextField qteField = new TextField(existing != null ? String.valueOf(existing.getQuantite()) : "0");
        ChoiceBox<FormeMedicament> formeBox = new ChoiceBox<>(FXCollections.observableArrayList(FormeMedicament.values()));
        formeBox.setValue(existing != null && existing.getForme() != null ? existing.getForme() : FormeMedicament.COMPRIME);
        TextField prixField = new TextField(existing != null ? String.valueOf(existing.getPrixUnitaire()) : "");
        CheckBox rembBox = new CheckBox();
        rembBox.setSelected(existing != null && existing.isRemboursable());
        TextField descField = new TextField(existing != null ? existing.getDescription() : "");

        grid.add(new Label("Nom *:"), 0, 0); grid.add(nomField, 1, 0);
        grid.add(new Label("Laboratoire:"), 0, 1); grid.add(laboField, 1, 1);
        grid.add(new Label("Type:"), 0, 2); grid.add(typeField, 1, 2);
        grid.add(new Label("Forme:"), 0, 3); grid.add(formeBox, 1, 3);
        grid.add(new Label("Quantité en stock:"), 0, 4); grid.add(qteField, 1, 4);
        grid.add(new Label("Prix unitaire (DH):"), 0, 5); grid.add(prixField, 1, 5);
        grid.add(new Label("Remboursable:"), 0, 6); grid.add(rembBox, 1, 6);
        grid.add(new Label("Description:"), 0, 7); grid.add(descField, 1, 7);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    Medicament m = existing != null ? existing : new Medicament();
                    m.setNom(nomField.getText().trim());
                    m.setLaboratoire(laboField.getText().trim());
                    m.setType(typeField.getText().trim());
                    m.setQuantite(Integer.parseInt(qteField.getText().trim().isEmpty() ? "0" : qteField.getText().trim()));
                    m.setForme(formeBox.getValue());
                    m.setPrixUnitaire(Double.parseDouble(prixField.getText().trim().isEmpty() ? "0" : prixField.getText().trim()));
                    m.setRemboursable(rembBox.isSelected());
                    m.setDescription(descField.getText().trim());
                    return m;
                } catch (NumberFormatException ex) {
                    AlertUtil.showError("Erreur", "Vérifiez les champs numériques.");
                    return null;
                }
            }
            return null;
        });
        return dialog.showAndWait();
    }
}
