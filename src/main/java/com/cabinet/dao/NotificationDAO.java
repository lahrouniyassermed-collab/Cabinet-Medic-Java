package com.cabinet.dao;

import com.cabinet.model.Notification;
import com.cabinet.model.enums.PrioriteNotification;
import com.cabinet.model.enums.TypeNotification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public List<Notification> findByUtilisateur(Long utilisateurId) throws SQLException {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE utilisateur_id=? ORDER BY date DESC, time DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, utilisateurId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Notification> findNonLues(Long utilisateurId) throws SQLException {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE utilisateur_id=? AND lu=FALSE ORDER BY date DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, utilisateurId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void save(Notification n) throws SQLException {
        String sql = """
            INSERT INTO notifications (date_creation, utilisateur_id, titre, message, date, time, type, priorite, lu, cree_par)
            VALUES (CURRENT_DATE, ?, ?, ?, CURRENT_DATE, CURRENT_TIME, ?, ?, FALSE, 'SYSTEM')
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, n.getUtilisateurId());
            ps.setString(2, n.getTitre());
            ps.setString(3, n.getMessage());
            ps.setString(4, n.getType() != null ? n.getType().name() : TypeNotification.INFO.name());
            ps.setString(5, n.getPriorite() != null ? n.getPriorite().name() : PrioriteNotification.NORMALE.name());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) n.setId(keys.getLong(1));
        }
    }

    public void marquerLue(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE notifications SET lu=TRUE WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public void marquerToutesLues(Long utilisateurId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE notifications SET lu=TRUE WHERE utilisateur_id=?")) {
            ps.setLong(1, utilisateurId);
            ps.executeUpdate();
        }
    }

    public int countNonLues(Long utilisateurId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM notifications WHERE utilisateur_id=? AND lu=FALSE")) {
            ps.setLong(1, utilisateurId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Notification map(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getLong("id"));
        n.setUtilisateurId(rs.getLong("utilisateur_id"));
        n.setTitre(rs.getString("titre"));
        n.setMessage(rs.getString("message"));
        var d = rs.getDate("date");
        if (d != null) n.setDate(d.toLocalDate());
        var t = rs.getTime("time");
        if (t != null) n.setTime(t.toLocalTime());
        String type = rs.getString("type");
        if (type != null) n.setType(TypeNotification.valueOf(type));
        String prio = rs.getString("priorite");
        if (prio != null) n.setPriorite(PrioriteNotification.valueOf(prio));
        n.setLu(rs.getBoolean("lu"));
        return n;
    }
}
