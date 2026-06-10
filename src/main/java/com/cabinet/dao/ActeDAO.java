package com.cabinet.dao;

import com.cabinet.model.Acte;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ActeDAO {

    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public List<Acte> findAll() throws SQLException {
        List<Acte> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM actes ORDER BY categorie, libelle")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Acte findById(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM actes WHERE id=?")) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        }
        return null;
    }

    public List<Acte> findByCategorie(String categorie) throws SQLException {
        List<Acte> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM actes WHERE categorie=? ORDER BY libelle")) {
            ps.setString(1, categorie);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public void save(Acte a) throws SQLException {
        String sql = "INSERT INTO actes (date_creation, libelle, categorie, prix_de_base, cree_par) VALUES (CURRENT_DATE, ?, ?, ?, 'ADMIN')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getLibelle());
            ps.setString(2, a.getCategorie());
            ps.setDouble(3, a.getPrixDeBase());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) a.setId(keys.getLong(1));
        }
    }

    public void update(Acte a) throws SQLException {
        String sql = "UPDATE actes SET libelle=?, categorie=?, prix_de_base=?, date_derniere_modification=CURRENT_TIMESTAMP WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getLibelle());
            ps.setString(2, a.getCategorie());
            ps.setDouble(3, a.getPrixDeBase());
            ps.setLong(4, a.getId());
            ps.executeUpdate();
        }
    }

    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM actes WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Acte map(ResultSet rs) throws SQLException {
        Acte a = new Acte();
        a.setId(rs.getLong("id"));
        a.setLibelle(rs.getString("libelle"));
        a.setCategorie(rs.getString("categorie"));
        a.setPrixDeBase(rs.getDouble("prix_de_base"));
        var dc = rs.getDate("date_creation");
        if (dc != null) a.setDateCreation(dc.toLocalDate());
        return a;
    }
}
