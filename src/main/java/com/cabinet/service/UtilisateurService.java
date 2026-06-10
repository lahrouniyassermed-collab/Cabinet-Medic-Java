package com.cabinet.service;

import com.cabinet.dao.UtilisateurDAO;
import com.cabinet.model.Utilisateur;
import com.cabinet.model.enums.TypeUtilisateur;

import java.sql.SQLException;
import java.util.List;

public class UtilisateurService {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    public List<Utilisateur> getAllUtilisateurs() throws SQLException {
        return utilisateurDAO.findAll();
    }

    public Utilisateur getUtilisateurById(Long id) throws SQLException {
        return utilisateurDAO.findById(id);
    }

    public List<Utilisateur> getMedecins() throws SQLException {
        return utilisateurDAO.findByType(TypeUtilisateur.MEDECIN);
    }

    public List<Utilisateur> getSecretaires() throws SQLException {
        return utilisateurDAO.findByType(TypeUtilisateur.SECRETAIRE);
    }

    public void ajouterUtilisateur(Utilisateur u, String plainPassword) throws Exception {
        if (u.getNom() == null || u.getNom().isBlank()) throw new Exception("Le nom est obligatoire.");
        if (u.getLogin() == null || u.getLogin().isBlank()) throw new Exception("Le login est obligatoire.");
        if (plainPassword == null || plainPassword.length() < 6) throw new Exception("Le mot de passe doit contenir au moins 6 caractères.");
        u.setMotDePasse(AuthService.hashPassword(plainPassword));
        utilisateurDAO.save(u);
    }

    public void modifierUtilisateur(Utilisateur u) throws Exception {
        if (u.getNom() == null || u.getNom().isBlank()) throw new Exception("Le nom est obligatoire.");
        utilisateurDAO.update(u);
    }

    public void toggleActif(Long id) throws SQLException {
        utilisateurDAO.toggleActif(id);
    }

    public void supprimerUtilisateur(Long id) throws SQLException {
        utilisateurDAO.delete(id);
    }

    public void reinitialiserMotDePasse(Long id, String newPassword) throws Exception {
        if (newPassword == null || newPassword.length() < 6) throw new Exception("Le mot de passe doit contenir au moins 6 caractères.");
        utilisateurDAO.updatePassword(id, AuthService.hashPassword(newPassword));
    }
}
