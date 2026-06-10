package com.cabinet.presentation.controllers.secretaire;

import com.cabinet.model.SituationFinanciere;
import com.cabinet.model.enums.StatutSF;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.service.FactureService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class SituationsFinancieresController {

    @FXML private TableView<SituationFinanciere> tableSF;
    @FXML private TableColumn<SituationFinanciere, String> colSFPatient;
    @FXML private TableColumn<SituationFinanciere, Double> colSFTotalActes;
    @FXML private TableColumn<SituationFinanciere, Double> colSFTotalPaye;
    @FXML private TableColumn<SituationFinanciere, Double> colSFCredit;
    @FXML private TableColumn<SituationFinanciere, StatutSF> colSFStatut;

    private final FactureService factureService = new FactureService();
    private ObservableList<SituationFinanciere> sfList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupColumns();
        setupRowFactory();
        loadSituations();
    }

    private void setupColumns() {
        colSFPatient.setCellValueFactory(new PropertyValueFactory<>("nomPatient"));
        colSFTotalActes.setCellValueFactory(new PropertyValueFactory<>("totaleDesActes"));
        colSFTotalPaye.setCellValueFactory(new PropertyValueFactory<>("totalePaye"));
        colSFCredit.setCellValueFactory(new PropertyValueFactory<>("credit"));
        colSFStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        tableSF.setItems(sfList);
    }

    private void setupRowFactory() {
        tableSF.setRowFactory(tv -> new TableRow<SituationFinanciere>() {
            @Override
            protected void updateItem(SituationFinanciere item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (item.getStatut() == StatutSF.SOLDE) {
                    setStyle("-fx-background-color: #d4edda;");
                } else if (item.getCredit() > 0) {
                    setStyle("-fx-background-color: #f8d7da;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    private void loadSituations() {
        try {
            sfList.setAll(factureService.getAllSituationsFinancieres());
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Impossible de charger les situations financières : " + e.getMessage());
        }
    }
}
