package com.cabinet.model;

import com.cabinet.model.enums.StatutConsultation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Consultation extends BaseEntity {
    private Long dossierMedicalId;
    private Long medecinId;
    private String nomMedecin;
    private LocalDate date;
    private StatutConsultation statut;
    private String observationMedecin;
    private List<InterventionMedecin> interventions = new ArrayList<>();

    public Consultation() {}

    public Long getDossierMedicalId() { return dossierMedicalId; }
    public void setDossierMedicalId(Long dossierMedicalId) { this.dossierMedicalId = dossierMedicalId; }

    public Long getMedecinId() { return medecinId; }
    public void setMedecinId(Long medecinId) { this.medecinId = medecinId; }

    public String getNomMedecin() { return nomMedecin; }
    public void setNomMedecin(String nomMedecin) { this.nomMedecin = nomMedecin; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public StatutConsultation getStatut() { return statut; }
    public void setStatut(StatutConsultation statut) { this.statut = statut; }

    public String getObservationMedecin() { return observationMedecin; }
    public void setObservationMedecin(String observationMedecin) { this.observationMedecin = observationMedecin; }

    public List<InterventionMedecin> getInterventions() { return interventions; }
    public void setInterventions(List<InterventionMedecin> interventions) { this.interventions = interventions; }
}
