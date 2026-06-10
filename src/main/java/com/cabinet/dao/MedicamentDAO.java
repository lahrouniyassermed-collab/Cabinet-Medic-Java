package com.cabinet.dao;

import com.cabinet.model.Medicament;
import com.cabinet.model.enums.FormeMedicament;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicamentDAO {

    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public List<Medicament> findAll() throws SQLException {
        List<Medicament> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM medicaments ORDER BY nom")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Medicament findById(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM medicaments WHERE id=?")) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        }
        return null;
    }

    public List<Medicament> search(String query) throws SQLException {
        List<Medicament> list = new ArrayList<>();
        String sql = "SELECT * FROM medicaments WHERE LOWER(nom) LIKE ? OR LOWER(laboratoire) LIKE ? ORDER BY nom";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String q = "%" + query.toLowerCase() + "%";
            ps.setString(1, q); ps.setString(2, q);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void save(Medicament m) throws SQLException {
        String sql = """
            INSERT INTO medicaments (date_creation, nom, laboratoire, type, quantite, forme, remboursable, prix_unitaire, description, cree_par)
            VALUES (CURRENT_DATE, ?, ?, ?, ?, ?, ?, ?, ?, 'ADMIN')
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getLaboratoire());
            ps.setString(3, m.getType());
            ps.setInt(4, m.getQuantite());
            ps.setString(5, m.getForme() != null ? m.getForme().name() : null);
            ps.setBoolean(6, m.isRemboursable());
            ps.setDouble(7, m.getPrixUnitaire());
            ps.setString(8, m.getDescription());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) m.setId(keys.getLong(1));
        }
    }

    public void update(Medicament m) throws SQLException {
        String sql = """
            UPDATE medicaments SET nom=?, laboratoire=?, type=?, quantite=?, forme=?, remboursable=?,
                prix_unitaire=?, description=?, date_derniere_modification=CURRENT_TIMESTAMP WHERE id=?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNom());
            ps.setString(2, m.getLaboratoire());
            ps.setString(3, m.getType());
            ps.setInt(4, m.getQuantite());
            ps.setString(5, m.getForme() != null ? m.getForme().name() : null);
            ps.setBoolean(6, m.isRemboursable());
            ps.setDouble(7, m.getPrixUnitaire());
            ps.setString(8, m.getDescription());
            ps.setLong(9, m.getId());
            ps.executeUpdate();
        }
    }

    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM medicaments WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Medicament map(ResultSet rs) throws SQLException {
        Medicament m = new Medicament();
        m.setId(rs.getLong("id"));
        m.setNom(rs.getString("nom"));
        m.setLaboratoire(rs.getString("laboratoire"));
        m.setType(rs.getString("type"));
        m.setQuantite(rs.getInt("quantite"));
        String forme = rs.getString("forme");
        if (forme != null) m.setForme(FormeMedicament.valueOf(forme));
        m.setRemboursable(rs.getBoolean("remboursable"));
        m.setPrixUnitaire(rs.getDouble("prix_unitaire"));
        m.setDescription(rs.getString("description"));
        var dc = rs.getDate("date_creation");
        if (dc != null) m.setDateCreation(dc.toLocalDate());
        return m;
    }
}
