package com.cabinet.service;

import com.cabinet.dao.RDVDao;
import com.cabinet.model.RDV;
import com.cabinet.model.enums.StatutRDV;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class RDVService {

    private final RDVDao rdvDao = new RDVDao();

    public List<RDV> getAllRDV() throws SQLException {
        return rdvDao.findAll();
    }

    public List<RDV> getRDVByDate(LocalDate date) throws SQLException {
        return rdvDao.findByDate(date);
    }

    public List<RDV> getRDVByMedecin(Long medecinId) throws SQLException {
        return rdvDao.findByMedecin(medecinId);
    }

    public List<RDV> getRDVByPatient(Long patientId) throws SQLException {
        return rdvDao.findByPatient(patientId);
    }

    public void planifierRDV(RDV rdv) throws Exception {
        if (rdv.getPatientId() == null) throw new Exception("Le patient est obligatoire.");
        if (rdv.getMedecinId() == null) throw new Exception("Le médecin est obligatoire.");
        if (rdv.getDate() == null) throw new Exception("La date est obligatoire.");
        if (rdv.getHeure() == null) throw new Exception("L'heure est obligatoire.");
        rdv.setStatut(StatutRDV.PLANIFIE);
        rdvDao.save(rdv);
    }

    public void modifierRDV(RDV rdv) throws Exception {
        if (rdv.getDate() == null) throw new Exception("La date est obligatoire.");
        rdvDao.update(rdv);
    }

    public void confirmerRDV(Long id) throws SQLException {
        rdvDao.updateStatut(id, StatutRDV.CONFIRME);
    }

    public void annulerRDV(Long id) throws SQLException {
        rdvDao.updateStatut(id, StatutRDV.ANNULE);
    }

    public void terminerRDV(Long id) throws SQLException {
        rdvDao.updateStatut(id, StatutRDV.TERMINE);
    }

    public void supprimerRDV(Long id) throws SQLException {
        rdvDao.delete(id);
    }

    public int countRDVAujourdhui() throws SQLException {
        return rdvDao.countToday();
    }
}
