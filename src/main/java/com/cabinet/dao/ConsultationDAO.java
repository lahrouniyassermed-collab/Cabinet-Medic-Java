package com.cabinet.dao;

import com.cabinet.model.Consultation;
import com.cabinet.model.enums.StatutConsultation;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConsultationDAO {

    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public List<Consultation> findByDossier(Long dossierId) throws SQLException {
        List<Consultation> list = new ArrayList<>();
        String sql = """
            SELECT c.*, u.nom as nom_medecin FROM consultations c
            JOIN utilisateurs u ON c.medecin_id = u.id
            WHERE c.dossier_medical_id = ?
            ORDER BY c.date DESC
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, dossierId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Consultation> findByMedecin(Long medecinId) throws SQLException {
        List<Consultation> list = new ArrayList<>();
        String sql = """
            SELECT c.*, u.nom as nom_medecin FROM consultations c
            JOIN utilisateurs u ON c.medecin_id = u.id
            WHERE c.medecin_id = ?
            ORDER BY c.date DESC
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Consultation findById(Long id) throws SQLException {
        String sql = "SELECT c.*, u.nom as nom_medecin FROM consultations c JOIN utilisateurs u ON c.medecin_id = u.id WHERE c.id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        }
        return null;
    }

    public void save(Consultation c) throws SQLException {
        String sql = """
            INSERT INTO consultations (date_creation, dossier_medical_id, medecin_id, date, statut, observation_medecin, cree_par)
            VALUES (CURRENT_DATE, ?, ?, CURRENT_DATE, ?, ?, 'MEDECIN')
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, c.getDossierMedicalId());
            ps.setLong(2, c.getMedecinId());
            ps.setString(3, c.getStatut() != null ? c.getStatut().name() : StatutConsultation.EN_COURS.name());
            ps.setString(4, c.getObservationMedecin());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) c.setId(keys.getLong(1));
        }
    }

    public void update(Consultation c) throws SQLException {
        String sql = """
            UPDATE consultations SET statut=?, observation_medecin=?,
                date_derniere_modification=CURRENT_TIMESTAMP WHERE id=?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getStatut().name());
            ps.setString(2, c.getObservationMedecin());
            ps.setLong(3, c.getId());
            ps.executeUpdate();
        }
    }

    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM consultations WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public int countToday(Long medecinId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM consultations WHERE medecin_id=? AND date=CURRENT_DATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Consultation map(ResultSet rs) throws SQLException {
        Consultation c = new Consultation();
        c.setId(rs.getLong("id"));
        c.setDossierMedicalId(rs.getLong("dossier_medical_id"));
        c.setMedecinId(rs.getLong("medecin_id"));
        c.setNomMedecin(rs.getString("nom_medecin"));
        var d = rs.getDate("date");
        if (d != null) c.setDate(d.toLocalDate());
        String statut = rs.getString("statut");
        if (statut != null) c.setStatut(StatutConsultation.valueOf(statut));
        c.setObservationMedecin(rs.getString("observation_medecin"));
        var dc = rs.getDate("date_creation");
        if (dc != null) c.setDateCreation(dc.toLocalDate());
        return c;
    }
}
