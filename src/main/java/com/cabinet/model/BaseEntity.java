package com.cabinet.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public abstract class BaseEntity {
    private Long id;
    private LocalDate dateCréation;
    private LocalDateTime dateDerniereModification;
    private String modifiePar;
    private String creePar;

    public BaseEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getDateCreation() { return dateCréation; }
    public void setDateCreation(LocalDate dateCréation) { this.dateCréation = dateCréation; }

    public LocalDateTime getDateDerniereModification() { return dateDerniereModification; }
    public void setDateDerniereModification(LocalDateTime d) { this.dateDerniereModification = d; }

    public String getModifiePar() { return modifiePar; }
    public void setModifiePar(String modifiePar) { this.modifiePar = modifiePar; }

    public String getCreePar() { return creePar; }
    public void setCreePar(String creePar) { this.creePar = creePar; }
}
