package com.cabinet.service;

import com.cabinet.dao.AntecedentDAO;
import com.cabinet.dao.DossierMedicalDAO;
import com.cabinet.dao.PatientDAO;
import com.cabinet.dao.SituationFinanciereDAO;
import com.cabinet.model.Antecedent;
import com.cabinet.model.DossierMedical;
import com.cabinet.model.Patient;
import com.cabinet.model.SituationFinanciere;
import com.cabinet.model.enums.StatutSF;

import java.sql.SQLException;
import java.util.List;

public class PatientService {

    private final PatientDAO patientDAO = new PatientDAO();
    private final DossierMedicalDAO dossierDAO = new DossierMedicalDAO();
    private final AntecedentDAO antecedentDAO = new AntecedentDAO();
    private final SituationFinanciereDAO sfDAO = new SituationFinanciereDAO();

    public List<Patient> getAllPatients() throws SQLException {
        return patientDAO.findAll();
    }

    public Patient getPatientById(Long id) throws SQLException {
        return patientDAO.findById(id);
    }

    public List<Patient> searchPatients(String query) throws SQLException {
        return patientDAO.search(query);
    }

    public void ajouterPatient(Patient p) throws Exception {
        if (p.getNom() == null || p.getNom().isBlank()) throw new Exception("Le nom du patient est obligatoire.");
        patientDAO.save(p);
        // Auto-create dossier medical
        DossierMedical dossier = new DossierMedical();
        dossier.setPatientId(p.getId());
        dossierDAO.save(dossier);
        // Auto-create situation financiere
        SituationFinanciere sf = new SituationFinanciere();
        sf.setPatientId(p.getId());
        sf.setStatut(StatutSF.ACTIF);
        sfDAO.save(sf);
    }

    public void modifierPatient(Patient p) throws Exception {
        if (p.getNom() == null || p.getNom().isBlank()) throw new Exception("Le nom du patient est obligatoire.");
        patientDAO.update(p);
    }

    public void supprimerPatient(Long id) throws SQLException {
        patientDAO.delete(id);
    }

    public int countPatients() throws SQLException {
        return patientDAO.count();
    }

    public DossierMedical getDossierByPatient(Long patientId) throws SQLException {
        return dossierDAO.findByPatientId(patientId);
    }

    public List<Antecedent> getAntecedentsByPatient(Long patientId) throws SQLException {
        return antecedentDAO.findByPatient(patientId);
    }

    public void ajouterAntecedent(Antecedent a) throws Exception {
        if (a.getCategorie() == null || a.getCategorie().isBlank()) throw new Exception("La catégorie est obligatoire.");
        antecedentDAO.save(a);
    }

    public void modifierAntecedent(Antecedent a) throws SQLException {
        antecedentDAO.update(a);
    }

    public void supprimerAntecedent(Long id) throws SQLException {
        antecedentDAO.delete(id);
    }
}
