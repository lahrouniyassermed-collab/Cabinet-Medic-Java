package com.cabinet.dao;

import com.cabinet.model.SituationFinanciere;
import com.cabinet.model.enums.StatutSF;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SituationFinanciereDAO {

    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public List<SituationFinanciere> findAll() throws SQLException {
        List<SituationFinanciere> list = new ArrayList<>();
        String sql = "SELECT s.*, p.nom as nom_patient FROM situations_financieres s JOIN patients p ON s.patient_id = p.id ORDER BY p.nom";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public SituationFinanciere findByPatient(Long patientId) throws SQLException {
        String sql = "SELECT s.*, p.nom as nom_patient FROM situations_financieres s JOIN patients p ON s.patient_id = p.id WHERE s.patient_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        }
        return null;
    }

    public void save(SituationFinanciere s) throws SQLException {
        String sql = "INSERT INTO situations_financieres (date_creation, patient_id, totale_des_actes, totale_paye, credit, statut, en_promo, cree_par) VALUES (CURRENT_DATE, ?, ?, ?, ?, ?, ?, 'SECRETAIRE')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, s.getPatientId());
            ps.setDouble(2, s.getTotaleDesActes());
            ps.setDouble(3, s.getTotalePaye());
            ps.setDouble(4, s.getCredit());
            ps.setString(5, s.getStatut() != null ? s.getStatut().name() : StatutSF.ACTIF.name());
            ps.setBoolean(6, s.isEnPromo());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) s.setId(keys.getLong(1));
        }
    }

    public void update(SituationFinanciere s) throws SQLException {
        String sql = "UPDATE situations_financieres SET totale_des_actes=?, totale_paye=?, credit=?, statut=?, en_promo=?, date_derniere_modification=CURRENT_TIMESTAMP WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, s.getTotaleDesActes());
            ps.setDouble(2, s.getTotalePaye());
            ps.setDouble(3, s.getCredit());
            ps.setString(4, s.getStatut().name());
            ps.setBoolean(5, s.isEnPromo());
            ps.setLong(6, s.getId());
            ps.executeUpdate();
        }
    }

    private SituationFinanciere map(ResultSet rs) throws SQLException {
        SituationFinanciere s = new SituationFinanciere();
        s.setId(rs.getLong("id"));
        s.setPatientId(rs.getLong("patient_id"));
        s.setNomPatient(rs.getString("nom_patient"));
        s.setTotaleDesActes(rs.getDouble("totale_des_actes"));
        s.setTotalePaye(rs.getDouble("totale_paye"));
        s.setCredit(rs.getDouble("credit"));
        String statut = rs.getString("statut");
        if (statut != null) s.setStatut(StatutSF.valueOf(statut));
        s.setEnPromo(rs.getBoolean("en_promo"));
        return s;
    }
}
