package com.cabinet.dao;

import com.cabinet.model.Facture;
import com.cabinet.model.enums.StatutFacture;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FactureDAO {

    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public List<Facture> findAll() throws SQLException {
        List<Facture> list = new ArrayList<>();
        String sql = """
            SELECT f.*, p.nom as nom_patient FROM factures f
            JOIN patients p ON f.patient_id = p.id
            ORDER BY f.date_facture DESC
        """;
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Facture> findByPatient(Long patientId) throws SQLException {
        List<Facture> list = new ArrayList<>();
        String sql = """
            SELECT f.*, p.nom as nom_patient FROM factures f
            JOIN patients p ON f.patient_id = p.id
            WHERE f.patient_id = ?
            ORDER BY f.date_facture DESC
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Facture findById(Long id) throws SQLException {
        String sql = "SELECT f.*, p.nom as nom_patient FROM factures f JOIN patients p ON f.patient_id = p.id WHERE f.id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        }
        return null;
    }

    public void save(Facture f) throws SQLException {
        String sql = """
            INSERT INTO factures (date_creation, patient_id, situation_financiere_id, total_facture, total_paye, reste, statut, date_facture, cree_par)
            VALUES (CURRENT_DATE, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, 'SECRETAIRE')
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, f.getPatientId());
            ps.setObject(2, f.getSituationFinanciereId());
            ps.setDouble(3, f.getTotalFacture());
            ps.setDouble(4, f.getTotalPaye());
            ps.setDouble(5, f.getReste());
            ps.setString(6, f.getStatut() != null ? f.getStatut().name() : StatutFacture.EN_ATTENTE.name());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) f.setId(keys.getLong(1));
        }
    }

    public void update(Facture f) throws SQLException {
        String sql = """
            UPDATE factures SET total_facture=?, total_paye=?, reste=?, statut=?,
                date_derniere_modification=CURRENT_TIMESTAMP WHERE id=?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, f.getTotalFacture());
            ps.setDouble(2, f.getTotalPaye());
            ps.setDouble(3, f.getReste());
            ps.setString(4, f.getStatut().name());
            ps.setLong(5, f.getId());
            ps.executeUpdate();
        }
    }

    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM factures WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public double getTotalRevenusMois() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_paye), 0) FROM factures WHERE MONTH(date_facture) = MONTH(CURRENT_DATE) AND YEAR(date_facture) = YEAR(CURRENT_DATE)";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        }
        return 0;
    }

    private Facture map(ResultSet rs) throws SQLException {
        Facture f = new Facture();
        f.setId(rs.getLong("id"));
        f.setPatientId(rs.getLong("patient_id"));
        f.setNomPatient(rs.getString("nom_patient"));
        f.setTotalFacture(rs.getDouble("total_facture"));
        f.setTotalPaye(rs.getDouble("total_paye"));
        f.setReste(rs.getDouble("reste"));
        String statut = rs.getString("statut");
        if (statut != null) f.setStatut(StatutFacture.valueOf(statut));
        var ts = rs.getTimestamp("date_facture");
        if (ts != null) f.setDateFacture(ts.toLocalDateTime());
        var dc = rs.getDate("date_creation");
        if (dc != null) f.setDateCreation(dc.toLocalDate());
        return f;
    }
}
