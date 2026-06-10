package com.cabinet.model;

import com.cabinet.model.enums.TypeUtilisateur;

public class Secretaire extends Staff {
    private String numCNSS;
    private double commission;

    public Secretaire() {
        setTypeUtilisateur(TypeUtilisateur.SECRETAIRE);
    }

    public String getNumCNSS() { return numCNSS; }
    public void setNumCNSS(String numCNSS) { this.numCNSS = numCNSS; }

    public double getCommission() { return commission; }
    public void setCommission(double commission) { this.commission = commission; }
}
