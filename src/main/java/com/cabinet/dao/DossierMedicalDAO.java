package com.cabinet.dao;

import com.cabinet.model.DossierMedical;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DossierMedicalDAO {

    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public List<DossierMedical> findAll() throws SQLException {
        List<DossierMedical> list = new ArrayList<>();
        String sql = "SELECT d.*, p.nom as nom_patient FROM dossiers_medicaux d JOIN patients p ON d.patient_id = p.id ORDER BY p.nom";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public DossierMedical findById(Long id) throws SQLException {
        String sql = "SELECT d.*, p.nom as nom_patient FROM dossiers_medicaux d JOIN patients p ON d.patient_id = p.id WHERE d.id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        }
        return null;
    }

    public DossierMedical findByPatientId(Long patientId) throws SQLException {
        String sql = "SELECT d.*, p.nom as nom_patient FROM dossiers_medicaux d JOIN patients p ON d.patient_id = p.id WHERE d.patient_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        }
        return null;
    }

    public void save(DossierMedical d) throws SQLException {
        String sql = "INSERT INTO dossiers_medicaux (date_creation, patient_id, date_de_creation, cree_par) VALUES (CURRENT_DATE, ?, CURRENT_DATE, 'MEDECIN')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, d.getPatientId());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) d.setId(keys.getLong(1));
        }
    }

    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM dossiers_medicaux WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private DossierMedical map(ResultSet rs) throws SQLException {
        DossierMedical d = new DossierMedical();
        d.setId(rs.getLong("id"));
        d.setPatientId(rs.getLong("patient_id"));
        d.setNomPatient(rs.getString("nom_patient"));
        var ddc = rs.getDate("date_de_creation");
        if (ddc != null) d.setDateDeCreation(ddc.toLocalDate());
        var dc = rs.getDate("date_creation");
        if (dc != null) d.setDateCreation(dc.toLocalDate());
        return d;
    }
}
