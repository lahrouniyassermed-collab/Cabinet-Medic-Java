package com.cabinet.service;

import com.cabinet.dao.NotificationDAO;
import com.cabinet.model.Notification;
import com.cabinet.model.enums.PrioriteNotification;
import com.cabinet.model.enums.TypeNotification;

import java.sql.SQLException;
import java.util.List;

public class NotificationService {

    private final NotificationDAO notificationDAO = new NotificationDAO();

    public List<Notification> getNotificationsUtilisateur(Long userId) throws SQLException {
        return notificationDAO.findByUtilisateur(userId);
    }

    public List<Notification> getNotificationsNonLues(Long userId) throws SQLException {
        return notificationDAO.findNonLues(userId);
    }

    public int countNonLues(Long userId) throws SQLException {
        return notificationDAO.countNonLues(userId);
    }

    public void marquerLue(Long id) throws SQLException {
        notificationDAO.marquerLue(id);
    }

    public void marquerToutesLues(Long userId) throws SQLException {
        notificationDAO.marquerToutesLues(userId);
    }

    public void creerNotification(Long userId, String titre, String message, TypeNotification type, PrioriteNotification priorite) throws SQLException {
        Notification n = new Notification();
        n.setUtilisateurId(userId);
        n.setTitre(titre);
        n.setMessage(message);
        n.setType(type);
        n.setPriorite(priorite);
        notificationDAO.save(n);
    }
}
