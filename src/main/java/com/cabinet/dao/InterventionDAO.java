package com.cabinet.dao;

import com.cabinet.model.InterventionMedecin;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InterventionDAO {

    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public List<InterventionMedecin> findByConsultation(Long consultationId) throws SQLException {
        List<InterventionMedecin> list = new ArrayList<>();
        String sql = """
            SELECT i.*, a.libelle as libelle_acte FROM interventions_medecin i
            JOIN actes a ON i.acte_id = a.id
            WHERE i.consultation_id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, consultationId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                InterventionMedecin im = new InterventionMedecin();
                im.setId(rs.getLong("id"));
                im.setConsultationId(rs.getLong("consultation_id"));
                im.setActeId(rs.getLong("acte_id"));
                im.setLibelleActe(rs.getString("libelle_acte"));
                im.setPrixDePatient(rs.getDouble("prix_de_patient"));
                im.setNumDent(rs.getInt("num_dent"));
                list.add(im);
            }
        }
        return list;
    }

    public void save(InterventionMedecin i) throws SQLException {
        String sql = "INSERT INTO interventions_medecin (date_creation, consultation_id, acte_id, prix_de_patient, num_dent, cree_par) VALUES (CURRENT_DATE, ?, ?, ?, ?, 'MEDECIN')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, i.getConsultationId());
            ps.setLong(2, i.getActeId());
            ps.setDouble(3, i.getPrixDePatient());
            ps.setInt(4, i.getNumDent());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) i.setId(keys.getLong(1));
        }
    }

    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM interventions_medecin WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }
}
