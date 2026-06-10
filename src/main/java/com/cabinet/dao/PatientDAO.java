package com.cabinet.dao;

import com.cabinet.model.Patient;
import com.cabinet.model.enums.Sexe;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public List<Patient> findAll() throws SQLException {
        List<Patient> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM patients ORDER BY nom")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Patient findById(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM patients WHERE id=?")) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        }
        return null;
    }

    public List<Patient> search(String query) throws SQLException {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients WHERE LOWER(nom) LIKE ? OR telephone LIKE ? ORDER BY nom";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String q = "%" + query.toLowerCase() + "%";
            ps.setString(1, q);
            ps.setString(2, q);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void save(Patient p) throws SQLException {
        String sql = """
            INSERT INTO patients (date_creation, nom, date_naissance, sexe, adresse, telephone, assurance, cree_par)
            VALUES (CURRENT_DATE, ?, ?, ?, ?, ?, ?, 'SECRETAIRE')
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNom());
            ps.setObject(2, p.getDateNaissance());
            ps.setString(3, p.getSexe() != null ? p.getSexe().name() : null);
            ps.setString(4, p.getAdresse());
            ps.setString(5, p.getTelephone());
            ps.setString(6, p.getAssurance());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) p.setId(keys.getLong(1));
        }
    }

    public void update(Patient p) throws SQLException {
        String sql = """
            UPDATE patients SET nom=?, date_naissance=?, sexe=?, adresse=?, telephone=?, assurance=?,
                date_derniere_modification=CURRENT_TIMESTAMP WHERE id=?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNom());
            ps.setObject(2, p.getDateNaissance());
            ps.setString(3, p.getSexe() != null ? p.getSexe().name() : null);
            ps.setString(4, p.getAdresse());
            ps.setString(5, p.getTelephone());
            ps.setString(6, p.getAssurance());
            ps.setLong(7, p.getId());
            ps.executeUpdate();
        }
    }

    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM patients WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public int count() throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM patients")) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Patient map(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setId(rs.getLong("id"));
        p.setNom(rs.getString("nom"));
        var dn = rs.getDate("date_naissance");
        if (dn != null) p.setDateNaissance(dn.toLocalDate());
        String sexe = rs.getString("sexe");
        if (sexe != null) p.setSexe(Sexe.valueOf(sexe));
        p.setAdresse(rs.getString("adresse"));
        p.setTelephone(rs.getString("telephone"));
        p.setAssurance(rs.getString("assurance"));
        var dc = rs.getDate("date_creation");
        if (dc != null) p.setDateCreation(dc.toLocalDate());
        return p;
    }
}
