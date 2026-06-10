package com.cabinet.dao;

import com.cabinet.model.RDV;
import com.cabinet.model.enums.StatutRDV;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RDVDao {

    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public List<RDV> findAll() throws SQLException {
        List<RDV> list = new ArrayList<>();
        String sql = """
            SELECT r.*, p.nom as nom_patient, u.nom as nom_medecin
            FROM rdv r
            JOIN patients p ON r.patient_id = p.id
            JOIN utilisateurs u ON r.medecin_id = u.id
            ORDER BY r.date DESC, r.heure ASC
        """;
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<RDV> findByDate(LocalDate date) throws SQLException {
        List<RDV> list = new ArrayList<>();
        String sql = """
            SELECT r.*, p.nom as nom_patient, u.nom as nom_medecin
            FROM rdv r
            JOIN patients p ON r.patient_id = p.id
            JOIN utilisateurs u ON r.medecin_id = u.id
            WHERE r.date = ?
            ORDER BY r.heure ASC
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<RDV> findByMedecin(Long medecinId) throws SQLException {
        List<RDV> list = new ArrayList<>();
        String sql = """
            SELECT r.*, p.nom as nom_patient, u.nom as nom_medecin
            FROM rdv r
            JOIN patients p ON r.patient_id = p.id
            JOIN utilisateurs u ON r.medecin_id = u.id
            WHERE r.medecin_id = ?
            ORDER BY r.date DESC, r.heure ASC
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, medecinId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<RDV> findByPatient(Long patientId) throws SQLException {
        List<RDV> list = new ArrayList<>();
        String sql = """
            SELECT r.*, p.nom as nom_patient, u.nom as nom_medecin
            FROM rdv r
            JOIN patients p ON r.patient_id = p.id
            JOIN utilisateurs u ON r.medecin_id = u.id
            WHERE r.patient_id = ?
            ORDER BY r.date DESC
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void save(RDV rdv) throws SQLException {
        String sql = """
            INSERT INTO rdv (date_creation, patient_id, medecin_id, date, heure, motif, statut, note_medecin, cree_par)
            VALUES (CURRENT_DATE, ?, ?, ?, ?, ?, ?, ?, 'SECRETAIRE')
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, rdv.getPatientId());
            ps.setLong(2, rdv.getMedecinId());
            ps.setDate(3, Date.valueOf(rdv.getDate()));
            ps.setTime(4, Time.valueOf(rdv.getHeure()));
            ps.setString(5, rdv.getMotif());
            ps.setString(6, rdv.getStatut() != null ? rdv.getStatut().name() : StatutRDV.PLANIFIE.name());
            ps.setString(7, rdv.getNoteMedecin());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) rdv.setId(keys.getLong(1));
        }
    }

    public void update(RDV rdv) throws SQLException {
        String sql = """
            UPDATE rdv SET patient_id=?, medecin_id=?, date=?, heure=?, motif=?, statut=?, note_medecin=?,
                date_derniere_modification=CURRENT_TIMESTAMP WHERE id=?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, rdv.getPatientId());
            ps.setLong(2, rdv.getMedecinId());
            ps.setDate(3, Date.valueOf(rdv.getDate()));
            ps.setTime(4, Time.valueOf(rdv.getHeure()));
            ps.setString(5, rdv.getMotif());
            ps.setString(6, rdv.getStatut().name());
            ps.setString(7, rdv.getNoteMedecin());
            ps.setLong(8, rdv.getId());
            ps.executeUpdate();
        }
    }

    public void updateStatut(Long id, StatutRDV statut) throws SQLException {
        String sql = "UPDATE rdv SET statut=?, date_derniere_modification=CURRENT_TIMESTAMP WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM rdv WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public int countToday() throws SQLException {
        String sql = "SELECT COUNT(*) FROM rdv WHERE date = CURRENT_DATE";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private RDV map(ResultSet rs) throws SQLException {
        RDV r = new RDV();
        r.setId(rs.getLong("id"));
        r.setPatientId(rs.getLong("patient_id"));
        r.setNomPatient(rs.getString("nom_patient"));
        r.setMedecinId(rs.getLong("medecin_id"));
        r.setNomMedecin(rs.getString("nom_medecin"));
        var d = rs.getDate("date");
        if (d != null) r.setDate(d.toLocalDate());
        var h = rs.getTime("heure");
        if (h != null) r.setHeure(h.toLocalTime());
        r.setMotif(rs.getString("motif"));
        String statut = rs.getString("statut");
        if (statut != null) r.setStatut(StatutRDV.valueOf(statut));
        r.setNoteMedecin(rs.getString("note_medecin"));
        var dc = rs.getDate("date_creation");
        if (dc != null) r.setDateCreation(dc.toLocalDate());
        return r;
    }
}
