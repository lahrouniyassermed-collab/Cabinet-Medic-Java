package com.cabinet.dao;

import com.cabinet.model.Role;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RoleDAO {

    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public List<Role> findAll() throws SQLException {
        List<Role> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM roles ORDER BY libelle")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Role findById(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM roles WHERE id=?")) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        }
        return null;
    }

    public void save(Role role) throws SQLException {
        String sql = "INSERT INTO roles (date_creation, libelle, privileges, cree_par) VALUES (CURRENT_DATE, ?, ?, 'ADMIN')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, role.getLibelle());
            ps.setString(2, String.join(",", role.getPrivileges()));
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) role.setId(keys.getLong(1));
        }
    }

    public void update(Role role) throws SQLException {
        String sql = "UPDATE roles SET libelle=?, privileges=?, date_derniere_modification=CURRENT_TIMESTAMP WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role.getLibelle());
            ps.setString(2, String.join(",", role.getPrivileges()));
            ps.setLong(3, role.getId());
            ps.executeUpdate();
        }
    }

    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM roles WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Role map(ResultSet rs) throws SQLException {
        Role r = new Role();
        r.setId(rs.getLong("id"));
        r.setLibelle(rs.getString("libelle"));
        String privs = rs.getString("privileges");
        if (privs != null && !privs.isBlank()) r.setPrivileges(new ArrayList<>(Arrays.asList(privs.split(","))));
        var dc = rs.getDate("date_creation");
        if (dc != null) r.setDateCreation(dc.toLocalDate());
        return r;
    }
}
