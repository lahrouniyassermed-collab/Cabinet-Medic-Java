package com.cabinet.model;

import com.cabinet.model.enums.StatutFacture;
import java.time.LocalDateTime;

public class Facture extends BaseEntity {
    private Long patientId;
    private String nomPatient;
    private Long situationFinanciereId;
    private double totalFacture;
    private double totalPaye;
    private double reste;
    private StatutFacture statut;
    private LocalDateTime dateFacture;

    public Facture() {}

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getNomPatient() { return nomPatient; }
    public void setNomPatient(String nomPatient) { this.nomPatient = nomPatient; }

    public Long getSituationFinanciereId() { return situationFinanciereId; }
    public void setSituationFinanciereId(Long situationFinanciereId) { this.situationFinanciereId = situationFinanciereId; }

    public double getTotalFacture() { return totalFacture; }
    public void setTotalFacture(double totalFacture) { this.totalFacture = totalFacture; }

    public double getTotalPaye() { return totalPaye; }
    public void setTotalPaye(double totalPaye) { this.totalPaye = totalPaye; }

    public double getReste() { return reste; }
    public void setReste(double reste) { this.reste = reste; }

    public StatutFacture getStatut() { return statut; }
    public void setStatut(StatutFacture statut) { this.statut = statut; }

    public LocalDateTime getDateFacture() { return dateFacture; }
    public void setDateFacture(LocalDateTime dateFacture) { this.dateFacture = dateFacture; }
}
