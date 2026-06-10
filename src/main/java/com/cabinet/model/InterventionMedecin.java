package com.cabinet.model;

public class InterventionMedecin extends BaseEntity {
    private Long consultationId;
    private Long acteId;
    private String libelleActe;
    private double prixDePatient;
    private int numDent;

    public InterventionMedecin() {}

    public Long getConsultationId() { return consultationId; }
    public void setConsultationId(Long consultationId) { this.consultationId = consultationId; }

    public Long getActeId() { return acteId; }
    public void setActeId(Long acteId) { this.acteId = acteId; }

    public String getLibelleActe() { return libelleActe; }
    public void setLibelleActe(String libelleActe) { this.libelleActe = libelleActe; }

    public double getPrixDePatient() { return prixDePatient; }
    public void setPrixDePatient(double prixDePatient) { this.prixDePatient = prixDePatient; }

    public int getNumDent() { return numDent; }
    public void setNumDent(int numDent) { this.numDent = numDent; }
}
