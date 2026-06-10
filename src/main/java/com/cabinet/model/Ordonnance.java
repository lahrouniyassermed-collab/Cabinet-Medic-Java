package com.cabinet.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Ordonnance extends BaseEntity {
    private Long consultationId;
    private Long patientId;
    private String nomPatient;
    private LocalDate date;
    private List<Prescription> prescriptions = new ArrayList<>();

    public Ordonnance() {}

    public Long getConsultationId() { return consultationId; }
    public void setConsultationId(Long consultationId) { this.consultationId = consultationId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getNomPatient() { return nomPatient; }
    public void setNomPatient(String nomPatient) { this.nomPatient = nomPatient; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public List<Prescription> getPrescriptions() { return prescriptions; }
    public void setPrescriptions(List<Prescription> prescriptions) { this.prescriptions = prescriptions; }
}
