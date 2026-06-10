package com.cabinet.model;

import java.util.ArrayList;
import java.util.List;

public class Role extends BaseEntity {
    private String libelle;
    private List<String> privileges = new ArrayList<>();

    public Role() {}

    public Role(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public List<String> getPrivileges() { return privileges; }
    public void setPrivileges(List<String> privileges) { this.privileges = privileges; }

    @Override
    public String toString() { return libelle; }
}
