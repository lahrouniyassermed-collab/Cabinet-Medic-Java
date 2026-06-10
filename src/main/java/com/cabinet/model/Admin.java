package com.cabinet.model;

import com.cabinet.model.enums.TypeUtilisateur;

public class Admin extends Utilisateur {
    public Admin() {
        setTypeUtilisateur(TypeUtilisateur.ADMIN);
    }
}
