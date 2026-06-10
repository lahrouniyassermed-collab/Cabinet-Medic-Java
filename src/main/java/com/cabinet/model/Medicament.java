package com.cabinet.model;

import com.cabinet.model.enums.FormeMedicament;

public class Medicament extends BaseEntity {
    private String nom;
    private String laboratoire;
    private String type;
    private int quantite;
    private FormeMedicament forme;
    private boolean remboursable;
    private double prixUnitaire;
    private String description;

    public Medicament() {}

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getLaboratoire() { return laboratoire; }
    public void setLaboratoire(String laboratoire) { this.laboratoire = laboratoire; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public FormeMedicament getForme() { return forme; }
    public void setForme(FormeMedicament forme) { this.forme = forme; }

    public boolean isRemboursable() { return remboursable; }
    public void setRemboursable(boolean remboursable) { this.remboursable = remboursable; }

    public double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(double prixUnitaire) { this.prixUnitaire = prixUnitaire; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() { return nom + " (" + laboratoire + ")"; }
}
