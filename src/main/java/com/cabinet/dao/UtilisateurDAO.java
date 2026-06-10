package com.cabinet.dao;

import com.cabinet.model.*;
import com.cabinet.model.enums.Sexe;
import com.cabinet.model.enums.TypeUtilisateur;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {

    private final Connection conn = DatabaseConnection.getInstance().getConnection();

    public Utilisateur findByLogin(String login) throws SQLException {
        String sql = "SELECT u.*, r.libelle as role_libelle FROM utilisateurs u LEFT JOIN roles r ON u.role_id = r.id WHERE u.login = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapUtilisateur(rs);
        }
        return null;
    }

    public List<Utilisateur> findAll() throws SQLException {
        List<Utilisateur> list = new ArrayList<>();
        String sql = "SELECT u.*, r.libelle as role_libelle FROM utilisateurs u LEFT JOIN roles r ON u.role_id = r.id ORDER BY u.nom";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapUtilisateur(rs));
        }
        return list;
    }

    public Utilisateur findById(Long id) throws SQLException {
        String sql = "SELECT u.*, r.libelle as role_libelle FROM utilisateurs u LEFT JOIN roles r ON u.role_id = r.id WHERE u.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapUtilisateur(rs);
        }
        return null;
    }

    public List<Utilisateur> findByType(TypeUtilisateur type) throws SQLException {
        List<Utilisateur> list = new ArrayList<>();
        String sql = "SELECT u.*, r.libelle as role_libelle FROM utilisateurs u LEFT JOIN roles r ON u.role_id = r.id WHERE u.type_utilisateur = ? ORDER BY u.nom";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type.name());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapUtilisateur(rs));
        }
        return list;
    }

    public void save(Utilisateur u) throws SQLException {
        String sql = """
            INSERT INTO utilisateurs (date_creation, nom, email, adresse, cin, tel, sexe, login,
                mot_de_passe, date_naissance, type_utilisateur, role_id, actif,
                salaire, prime, date_recrutement, solde_conge, specialite, num_cnss, commission, cree_par)
            VALUES (CURRENT_DATE, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getAdresse());
            ps.setString(4, u.getCin());
            ps.setString(5, u.getTel());
            ps.setString(6, u.getSexe() != null ? u.getSexe().name() : null);
            ps.setString(7, u.getLogin());
            ps.setString(8, u.getMotDePasse());
            ps.setObject(9, u.getDateNaissance());
            ps.setString(10, u.getTypeUtilisateur() != null ? u.getTypeUtilisateur().name() : null);
            ps.setObject(11, u.getRole() != null ? u.getRole().getId() : null);
            ps.setBoolean(12, u.isActif());
            if (u instanceof Staff s) {
                ps.setDouble(13, s.getSalaire());
                ps.setDouble(14, s.getPrime());
                ps.setObject(15, s.getDateRecrutement());
                ps.setInt(16, s.getSoldeConge());
            } else {
                ps.setDouble(13, 0); ps.setDouble(14, 0);
                ps.setObject(15, null); ps.setInt(16, 0);
            }
            ps.setString(17, u instanceof Medecin m ? m.getSpecialite() : null);
            ps.setString(18, u instanceof Secretaire s ? s.getNumCNSS() : null);
            ps.setDouble(19, u instanceof Secretaire s ? s.getCommission() : 0);
            ps.setString(20, "ADMIN");
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) u.setId(keys.getLong(1));
        }
    }

    public void update(Utilisateur u) throws SQLException {
        String sql = """
            UPDATE utilisateurs SET nom=?, email=?, adresse=?, cin=?, tel=?, sexe=?,
                date_naissance=?, type_utilisateur=?, role_id=?, actif=?,
                salaire=?, prime=?, date_recrutement=?, solde_conge=?,
                specialite=?, num_cnss=?, commission=?,
                date_derniere_modification=CURRENT_TIMESTAMP, modifie_par='ADMIN'
            WHERE id=?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getAdresse());
            ps.setString(4, u.getCin());
            ps.setString(5, u.getTel());
            ps.setString(6, u.getSexe() != null ? u.getSexe().name() : null);
            ps.setObject(7, u.getDateNaissance());
            ps.setString(8, u.getTypeUtilisateur() != null ? u.getTypeUtilisateur().name() : null);
            ps.setObject(9, u.getRole() != null ? u.getRole().getId() : null);
            ps.setBoolean(10, u.isActif());
            if (u instanceof Staff s) {
                ps.setDouble(11, s.getSalaire());
                ps.setDouble(12, s.getPrime());
                ps.setObject(13, s.getDateRecrutement());
                ps.setInt(14, s.getSoldeConge());
            } else {
                ps.setDouble(11, 0); ps.setDouble(12, 0);
                ps.setObject(13, null); ps.setInt(14, 0);
            }
            ps.setString(15, u instanceof Medecin m ? m.getSpecialite() : null);
            ps.setString(16, u instanceof Secretaire s ? s.getNumCNSS() : null);
            ps.setDouble(17, u instanceof Secretaire s ? s.getCommission() : 0);
            ps.setLong(18, u.getId());
            ps.executeUpdate();
        }
    }

    public void updatePassword(Long id, String hashedPassword) throws SQLException {
        String sql = "UPDATE utilisateurs SET mot_de_passe=?, date_derniere_modification=CURRENT_TIMESTAMP WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hashedPassword);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    public void toggleActif(Long id) throws SQLException {
        String sql = "UPDATE utilisateurs SET actif = NOT actif WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public void delete(Long id) throws SQLException {
        String sql = "DELETE FROM utilisateurs WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public void updateLastLogin(Long id) throws SQLException {
        String sql = "UPDATE utilisateurs SET last_login_date=CURRENT_DATE WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Utilisateur mapUtilisateur(ResultSet rs) throws SQLException {
        String type = rs.getString("type_utilisateur");
        Utilisateur u;
        if ("MEDECIN".equals(type)) {
            Medecin m = new Medecin();
            m.setSpecialite(rs.getString("specialite"));
            m.setSalaire(rs.getDouble("salaire"));
            m.setPrime(rs.getDouble("prime"));
            var dr = rs.getDate("date_recrutement");
            if (dr != null) m.setDateRecrutement(dr.toLocalDate());
            m.setSoldeConge(rs.getInt("solde_conge"));
            u = m;
        } else if ("SECRETAIRE".equals(type)) {
            Secretaire s = new Secretaire();
            s.setNumCNSS(rs.getString("num_cnss"));
            s.setCommission(rs.getDouble("commission"));
            s.setSalaire(rs.getDouble("salaire"));
            s.setPrime(rs.getDouble("prime"));
            var dr = rs.getDate("date_recrutement");
            if (dr != null) s.setDateRecrutement(dr.toLocalDate());
            s.setSoldeConge(rs.getInt("solde_conge"));
            u = s;
        } else {
            u = new Admin();
        }
        u.setId(rs.getLong("id"));
        u.setNom(rs.getString("nom"));
        u.setEmail(rs.getString("email"));
        u.setAdresse(rs.getString("adresse"));
        u.setCin(rs.getString("cin"));
        u.setTel(rs.getString("tel"));
        String sexeStr = rs.getString("sexe");
        if (sexeStr != null) u.setSexe(Sexe.valueOf(sexeStr));
        u.setLogin(rs.getString("login"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        var dn = rs.getDate("date_naissance");
        if (dn != null) u.setDateNaissance(dn.toLocalDate());
        var ll = rs.getDate("last_login_date");
        if (ll != null) u.setLastLoginDate(ll.toLocalDate());
        if (type != null) u.setTypeUtilisateur(TypeUtilisateur.valueOf(type));
        u.setActif(rs.getBoolean("actif"));
        var dc = rs.getDate("date_creation");
        if (dc != null) u.setDateCreation(dc.toLocalDate());
        String roleLibelle = rs.getString("role_libelle");
        if (roleLibelle != null) {
            Role role = new Role(roleLibelle);
            role.setId(rs.getLong("role_id"));
            u.setRole(role);
        }
        return u;
    }
}
