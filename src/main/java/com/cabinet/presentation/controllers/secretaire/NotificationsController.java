package com.cabinet.presentation.controllers.secretaire;

import com.cabinet.model.Notification;
import com.cabinet.model.enums.PrioriteNotification;
import com.cabinet.model.enums.TypeNotification;
import com.cabinet.presentation.util.AlertUtil;
import com.cabinet.presentation.util.SessionManager;
import com.cabinet.service.NotificationService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;

public class NotificationsController {

    @FXML private TableView<Notification> tableNotifications;
    @FXML private TableColumn<Notification, String> colNotifTitre;
    @FXML private TableColumn<Notification, String> colNotifMessage;
    @FXML private TableColumn<Notification, TypeNotification> colNotifType;
    @FXML private TableColumn<Notification, PrioriteNotification> colNotifPriorite;
    @FXML private TableColumn<Notification, LocalDate> colNotifDate;
    @FXML private TableColumn<Notification, Boolean> colNotifLu;

    private final NotificationService notificationService = new NotificationService();
    private ObservableList<Notification> notificationsList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupColumns();
        setupRowFactory();
        loadNotifications();
    }

    private void setupColumns() {
        colNotifTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colNotifMessage.setCellValueFactory(new PropertyValueFactory<>("message"));
        colNotifType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colNotifPriorite.setCellValueFactory(new PropertyValueFactory<>("priorite"));
        colNotifDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colNotifLu.setCellValueFactory(new PropertyValueFactory<>("lu"));
        tableNotifications.setItems(notificationsList);
    }

    private void setupRowFactory() {
        tableNotifications.setRowFactory(tv -> new TableRow<Notification>() {
            @Override
            protected void updateItem(Notification item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (!item.isLu()) {
                    setStyle("-fx-font-weight: bold; -fx-background-color: #cfe2ff;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    private void loadNotifications() {
        try {
            var user = SessionManager.getUtilisateurConnecte();
            if (user != null) {
                notificationsList.setAll(notificationService.getNotificationsUtilisateur(user.getId()));
            }
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Impossible de charger les notifications : " + e.getMessage());
        }
    }

    @FXML
    public void handleMarquerToutesLues() {
        try {
            var user = SessionManager.getUtilisateurConnecte();
            if (user != null) {
                notificationService.marquerToutesLues(user.getId());
                loadNotifications();
                AlertUtil.showSuccess("Succès", "Toutes les notifications ont été marquées comme lues.");
            }
        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Impossible de marquer les notifications : " + e.getMessage());
        }
    }

    @FXML
    public void handleActualiser() {
        loadNotifications();
    }
}
