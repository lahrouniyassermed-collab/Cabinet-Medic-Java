package com.cabinet.dao;

import com.cabinet.model.Certificat;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CertificatDAO {

    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public List<Certificat> findByConsultation(Long consultationId) throws SQLException {
        List<Certificat> list = new ArrayList<>();
        String sql = "SELECT c.*, p.nom as nom_patient FROM certificats c JOIN patients p ON c.patient_id = p.id WHERE c.consultation_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, consultationId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Certificat> findByPatient(Long patientId) throws SQLException {
        List<Certificat> list = new ArrayList<>();
        String sql = "SELECT c.*, p.nom as nom_patient FROM certificats c JOIN patients p ON c.patient_id = p.id WHERE c.patient_id=? ORDER BY c.date_debut DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void save(Certificat c) throws SQLException {
        String sql = "INSERT INTO certificats (date_creation, consultation_id, patient_id, date_debut, date_fin, duree, note_medecin, cree_par) VALUES (CURRENT_DATE, ?, ?, ?, ?, ?, ?, 'MEDECIN')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, c.getConsultationId());
            ps.setLong(2, c.getPatientId());
            ps.setObject(3, c.getDateDebut());
            ps.setObject(4, c.getDateFin());
            ps.setInt(5, c.getDuree());
            ps.setString(6, c.getNoteMedecin());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) c.setId(keys.getLong(1));
        }
    }

    public void update(Certificat c) throws SQLException {
        String sql = "UPDATE certificats SET date_debut=?, date_fin=?, duree=?, note_medecin=?, date_derniere_modification=CURRENT_TIMESTAMP WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, c.getDateDebut());
            ps.setObject(2, c.getDateFin());
            ps.setInt(3, c.getDuree());
            ps.setString(4, c.getNoteMedecin());
            ps.setLong(5, c.getId());
            ps.executeUpdate();
        }
    }

    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM certificats WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Certificat map(ResultSet rs) throws SQLException {
        Certificat c = new Certificat();
        c.setId(rs.getLong("id"));
        c.setConsultationId(rs.getLong("consultation_id"));
        c.setPatientId(rs.getLong("patient_id"));
        c.setNomPatient(rs.getString("nom_patient"));
        var dd = rs.getDate("date_debut");
        if (dd != null) c.setDateDebut(dd.toLocalDate());
        var df = rs.getDate("date_fin");
        if (df != null) c.setDateFin(df.toLocalDate());
        c.setDuree(rs.getInt("duree"));
        c.setNoteMedecin(rs.getString("note_medecin"));
        return c;
    }
}
