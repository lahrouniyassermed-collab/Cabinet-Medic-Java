package com.cabinet.model;

import com.cabinet.model.enums.NiveauRisque;

public class Antecedent extends BaseEntity {
    private Long patientId;
    private String categorie;
    private NiveauRisque niveauDeRisque;
    private String description;

    public Antecedent() {}

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public NiveauRisque getNiveauDeRisque() { return niveauDeRisque; }
    public void setNiveauDeRisque(NiveauRisque niveauDeRisque) { this.niveauDeRisque = niveauDeRisque; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
