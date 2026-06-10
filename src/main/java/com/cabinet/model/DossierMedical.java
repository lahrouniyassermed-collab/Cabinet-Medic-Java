package com.cabinet.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DossierMedical extends BaseEntity {
    private Long patientId;
    private String nomPatient;
    private LocalDate dateDeCreation;
    private List<Consultation> consultations = new ArrayList<>();

    public DossierMedical() {}

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getNomPatient() { return nomPatient; }
    public void setNomPatient(String nomPatient) { this.nomPatient = nomPatient; }

    public LocalDate getDateDeCreation() { return dateDeCreation; }
    public void setDateDeCreation(LocalDate dateDeCreation) { this.dateDeCreation = dateDeCreation; }

    public List<Consultation> getConsultations() { return consultations; }
    public void setConsultations(List<Consultation> consultations) { this.consultations = consultations; }
}
