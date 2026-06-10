package com.cabinet.model;

import com.cabinet.model.enums.PrioriteNotification;
import com.cabinet.model.enums.TypeNotification;
import java.time.LocalDate;
import java.time.LocalTime;

public class Notification extends BaseEntity {
    private Long utilisateurId;
    private String titre;
    private String message;
    private LocalDate date;
    private LocalTime time;
    private TypeNotification type;
    private PrioriteNotification priorite;
    private boolean lu;

    public Notification() {}

    public Long getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Long utilisateurId) { this.utilisateurId = utilisateurId; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }

    public TypeNotification getType() { return type; }
    public void setType(TypeNotification type) { this.type = type; }

    public PrioriteNotification getPriorite() { return priorite; }
    public void setPriorite(PrioriteNotification priorite) { this.priorite = priorite; }

    public boolean isLu() { return lu; }
    public void setLu(boolean lu) { this.lu = lu; }
}
