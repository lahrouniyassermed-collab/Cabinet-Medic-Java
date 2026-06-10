package com.cabinet.model;

import com.cabinet.model.enums.TypeUtilisateur;

public class Medecin extends Staff {
    private String specialite;

    public Medecin() {
        setTypeUtilisateur(TypeUtilisateur.MEDECIN);
    }

    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }

    @Override
    public String toString() { return getNom() + " - " + specialite; }
}
