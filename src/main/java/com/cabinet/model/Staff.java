package com.cabinet.model;

import java.time.LocalDate;

public abstract class Staff extends Utilisateur {
    private double salaire;
    private double prime;
    private LocalDate dateRecrutement;
    private int soldeCongé;

    public double getSalaire() { return salaire; }
    public void setSalaire(double salaire) { this.salaire = salaire; }

    public double getPrime() { return prime; }
    public void setPrime(double prime) { this.prime = prime; }

    public LocalDate getDateRecrutement() { return dateRecrutement; }
    public void setDateRecrutement(LocalDate dateRecrutement) { this.dateRecrutement = dateRecrutement; }

    public int getSoldeConge() { return soldeCongé; }
    public void setSoldeConge(int soldeCongé) { this.soldeCongé = soldeCongé; }
}
