package com.cabinet.presentation.util;

import com.cabinet.model.Utilisateur;
import com.cabinet.service.AuthService;

public class SessionManager {
    public static Utilisateur getUtilisateurConnecte() {
        return AuthService.getInstance().getUtilisateurConnecte();
    }
}
