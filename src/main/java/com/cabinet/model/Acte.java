package com.cabinet.model;

public class Acte extends BaseEntity {
    private String libelle;
    private String categorie;
    private double prixDeBase;

    public Acte() {}

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public double getPrixDeBase() { return prixDeBase; }
    public void setPrixDeBase(double prixDeBase) { this.prixDeBase = prixDeBase; }

    @Override
    public String toString() { return libelle + " (" + categorie + ")"; }
}
