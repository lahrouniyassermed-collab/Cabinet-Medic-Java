package com.cabinet.service;

import com.cabinet.dao.UtilisateurDAO;
import com.cabinet.model.Utilisateur;
import org.mindrot.jbcrypt.BCrypt;

public class AuthService {

    private static AuthService instance;
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private Utilisateur utilisateurConnecte;

    private AuthService() {}

    public static AuthService getInstance() {
        if (instance == null) instance = new AuthService();
        return instance;
    }

    public Utilisateur connecter(String login, String motDePasse) throws Exception {
        Utilisateur u = utilisateurDAO.findByLogin(login);
        if (u == null) throw new Exception("Login ou mot de passe incorrect.");
        if (!u.isActif()) throw new Exception("Ce compte est désactivé. Contactez l'administrateur.");
        if (!BCrypt.checkpw(motDePasse, u.getMotDePasse())) throw new Exception("Login ou mot de passe incorrect.");
        utilisateurDAO.updateLastLogin(u.getId());
        utilisateurConnecte = u;
        return u;
    }

    public void deconnecter() {
        utilisateurConnecte = null;
    }

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public void changerMotDePasse(Long userId, String ancienMdp, String nouveauMdp) throws Exception {
        Utilisateur u = utilisateurDAO.findById(userId);
        if (u == null) throw new Exception("Utilisateur introuvable.");
        if (!BCrypt.checkpw(ancienMdp, u.getMotDePasse())) throw new Exception("Ancien mot de passe incorrect.");
        if (nouveauMdp.length() < 6) throw new Exception("Le mot de passe doit contenir au moins 6 caractères.");
        utilisateurDAO.updatePassword(userId, BCrypt.hashpw(nouveauMdp, BCrypt.gensalt()));
    }

    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }
}
