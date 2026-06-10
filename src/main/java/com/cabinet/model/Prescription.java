package com.cabinet.model;

public class Prescription extends BaseEntity {
    private Long ordonnanceId;
    private Long medicamentId;
    private String nomMedicament;
    private int quantite;
    private String frequence;
    private int dureeEnJours;

    public Prescription() {}

    public Long getOrdonnanceId() { return ordonnanceId; }
    public void setOrdonnanceId(Long ordonnanceId) { this.ordonnanceId = ordonnanceId; }

    public Long getMedicamentId() { return medicamentId; }
    public void setMedicamentId(Long medicamentId) { this.medicamentId = medicamentId; }

    public String getNomMedicament() { return nomMedicament; }
    public void setNomMedicament(String nomMedicament) { this.nomMedicament = nomMedicament; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public String getFrequence() { return frequence; }
    public void setFrequence(String frequence) { this.frequence = frequence; }

    public int getDureeEnJours() { return dureeEnJours; }
    public void setDureeEnJours(int dureeEnJours) { this.dureeEnJours = dureeEnJours; }
}
