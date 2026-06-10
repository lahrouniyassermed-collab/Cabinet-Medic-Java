package com.cabinet.dao;

import com.cabinet.model.Antecedent;
import com.cabinet.model.enums.NiveauRisque;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AntecedentDAO {

    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public List<Antecedent> findByPatient(Long patientId) throws SQLException {
        List<Antecedent> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM antecedents WHERE patient_id=? ORDER BY categorie")) {
            ps.setLong(1, patientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void save(Antecedent a) throws SQLException {
        String sql = "INSERT INTO antecedents (date_creation, patient_id, categorie, niveau_de_risque, description, cree_par) VALUES (CURRENT_DATE, ?, ?, ?, ?, 'SECRETAIRE')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, a.getPatientId());
            ps.setString(2, a.getCategorie());
            ps.setString(3, a.getNiveauDeRisque() != null ? a.getNiveauDeRisque().name() : null);
            ps.setString(4, a.getDescription());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) a.setId(keys.getLong(1));
        }
    }

    public void update(Antecedent a) throws SQLException {
        String sql = "UPDATE antecedents SET categorie=?, niveau_de_risque=?, description=?, date_derniere_modification=CURRENT_TIMESTAMP WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getCategorie());
            ps.setString(2, a.getNiveauDeRisque() != null ? a.getNiveauDeRisque().name() : null);
            ps.setString(3, a.getDescription());
            ps.setLong(4, a.getId());
            ps.executeUpdate();
        }
    }

    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM antecedents WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Antecedent map(ResultSet rs) throws SQLException {
        Antecedent a = new Antecedent();
        a.setId(rs.getLong("id"));
        a.setPatientId(rs.getLong("patient_id"));
        a.setCategorie(rs.getString("categorie"));
        String niveau = rs.getString("niveau_de_risque");
        if (niveau != null) a.setNiveauDeRisque(NiveauRisque.valueOf(niveau));
        a.setDescription(rs.getString("description"));
        var dc = rs.getDate("date_creation");
        if (dc != null) a.setDateCreation(dc.toLocalDate());
        return a;
    }
}
