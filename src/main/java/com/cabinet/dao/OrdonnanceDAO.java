package com.cabinet.dao;

import com.cabinet.model.Ordonnance;
import com.cabinet.model.Prescription;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdonnanceDAO {

    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public List<Ordonnance> findByConsultation(Long consultationId) throws SQLException {
        List<Ordonnance> list = new ArrayList<>();
        String sql = "SELECT o.*, p.nom as nom_patient FROM ordonnances o JOIN patients p ON o.patient_id = p.id WHERE o.consultation_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, consultationId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Ordonnance> findByPatient(Long patientId) throws SQLException {
        List<Ordonnance> list = new ArrayList<>();
        String sql = "SELECT o.*, p.nom as nom_patient FROM ordonnances o JOIN patients p ON o.patient_id = p.id WHERE o.patient_id=? ORDER BY o.date DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Ordonnance findById(Long id) throws SQLException {
        String sql = "SELECT o.*, p.nom as nom_patient FROM ordonnances o JOIN patients p ON o.patient_id = p.id WHERE o.id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        }
        return null;
    }

    public void save(Ordonnance o) throws SQLException {
        String sql = "INSERT INTO ordonnances (date_creation, consultation_id, patient_id, date, cree_par) VALUES (CURRENT_DATE, ?, ?, CURRENT_DATE, 'MEDECIN')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, o.getConsultationId());
            ps.setLong(2, o.getPatientId());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) o.setId(keys.getLong(1));
        }
    }

    public void savePrescription(Prescription p) throws SQLException {
        String sql = "INSERT INTO prescriptions (date_creation, ordonnance_id, medicament_id, quantite, frequence, duree_en_jours, cree_par) VALUES (CURRENT_DATE, ?, ?, ?, ?, ?, 'MEDECIN')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, p.getOrdonnanceId());
            ps.setLong(2, p.getMedicamentId());
            ps.setInt(3, p.getQuantite());
            ps.setString(4, p.getFrequence());
            ps.setInt(5, p.getDureeEnJours());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) p.setId(keys.getLong(1));
        }
    }

    public List<Prescription> findPrescriptions(Long ordonnanceId) throws SQLException {
        List<Prescription> list = new ArrayList<>();
        String sql = "SELECT pr.*, m.nom as nom_medicament FROM prescriptions pr JOIN medicaments m ON pr.medicament_id = m.id WHERE pr.ordonnance_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, ordonnanceId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Prescription p = new Prescription();
                p.setId(rs.getLong("id"));
                p.setOrdonnanceId(rs.getLong("ordonnance_id"));
                p.setMedicamentId(rs.getLong("medicament_id"));
                p.setNomMedicament(rs.getString("nom_medicament"));
                p.setQuantite(rs.getInt("quantite"));
                p.setFrequence(rs.getString("frequence"));
                p.setDureeEnJours(rs.getInt("duree_en_jours"));
                list.add(p);
            }
        }
        return list;
    }

    public void deletePrescription(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM prescriptions WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM ordonnances WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Ordonnance map(ResultSet rs) throws SQLException {
        Ordonnance o = new Ordonnance();
        o.setId(rs.getLong("id"));
        o.setConsultationId(rs.getLong("consultation_id"));
        o.setPatientId(rs.getLong("patient_id"));
        o.setNomPatient(rs.getString("nom_patient"));
        var d = rs.getDate("date");
        if (d != null) o.setDate(d.toLocalDate());
        return o;
    }
}
