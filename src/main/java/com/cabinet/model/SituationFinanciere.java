package com.cabinet.model;

import com.cabinet.model.enums.StatutSF;

public class SituationFinanciere extends BaseEntity {
    private Long patientId;
    private String nomPatient;
    private double totaleDesActes;
    private double totalePaye;
    private double credit;
    private StatutSF statut;
    private boolean enPromo;

    public SituationFinanciere() {}

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getNomPatient() { return nomPatient; }
    public void setNomPatient(String nomPatient) { this.nomPatient = nomPatient; }

    public double getTotaleDesActes() { return totaleDesActes; }
    public void setTotaleDesActes(double totaleDesActes) { this.totaleDesActes = totaleDesActes; }

    public double getTotalePaye() { return totalePaye; }
    public void setTotalePaye(double totalePaye) { this.totalePaye = totalePaye; }

    public double getCredit() { return credit; }
    public void setCredit(double credit) { this.credit = credit; }

    public StatutSF getStatut() { return statut; }
    public void setStatut(StatutSF statut) { this.statut = statut; }

    public boolean isEnPromo() { return enPromo; }
    public void setEnPromo(boolean enPromo) { this.enPromo = enPromo; }
}
