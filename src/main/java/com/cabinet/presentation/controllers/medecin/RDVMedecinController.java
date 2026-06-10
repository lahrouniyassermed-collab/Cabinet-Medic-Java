package com.cabinet.presentation.controllers.medecin;

import com.cabinet.model.RDV;
import com.cabinet.model.Utilisateur;
import com.cabinet.model.enums.StatutRDV;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.presentation.util.SessionManager;
import com.cabinet.service.RDVService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;

public class RDVMedecinController {

    @FXML private TableView<RDV> tableRDV;
    @FXML private TableColumn<RDV, String> colId, colPatient, colDate, colHeure, colMotif, colStatut;
    @FXML private DatePicker datePicker;
    @FXML private Button btnTerminer;

    private final RDVService rdvService = new RDVService();
    private ObservableList<RDV> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colPatient.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomPatient()));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate() != null ? c.getValue().getDate().toString() : ""));
        colHeure.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHeure() != null ? c.getValue().getHeure().toString() : ""));
        colMotif.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMotif()));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut() != null ? c.getValue().getStatut().name() : ""));

        tableRDV.setItems(data);
        tableRDV.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> btnTerminer.setDisable(sel == null));

        tableRDV.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(RDV item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) { setStyle(""); return; }
                switch (item.getStatut() != null ? item.getStatut() : StatutRDV.PLANIFIE) {
                    case CONFIRME -> setStyle("-fx-background-color: #d4edda;");
                    case ANNULE -> setStyle("-fx-background-color: #f8d7da;");
                    case TERMINE -> setStyle("-fx-background-color: #e2e3e5;");
                    default -> setStyle("");
                }
            }
        });

        datePicker.valueProperty().addListener((obs, old, val) -> { if (val != null) loadByDate(val); });
        loadAll();
    }

    private void loadAll() {
        try {
            Utilisateur u = SessionManager.getUtilisateurConnecte();
            if (u != null) data.setAll(rdvService.getRDVByMedecin(u.getId()));
        } catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
    }

    private void loadByDate(LocalDate date) {
        try {
            Utilisateur u = SessionManager.getUtilisateurConnecte();
            if (u == null) return;
            List<RDV> all = rdvService.getRDVByMedecin(u.getId());
            data.setAll(all.stream().filter(r -> date.equals(r.getDate())).toList());
        } catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
    }

    @FXML private void handleTous() { datePicker.setValue(null); loadAll(); }

    @FXML
    private void handleTerminer() {
        RDV sel = tableRDV.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try { rdvService.terminerRDV(sel.getId()); loadAll(); }
        catch (Exception e) { AlertUtil.showError("Erreur", e.getMessage()); }
    }
}
