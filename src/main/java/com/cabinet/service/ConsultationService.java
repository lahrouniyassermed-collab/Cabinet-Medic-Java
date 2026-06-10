package com.cabinet.service;

import com.cabinet.dao.*;
import com.cabinet.model.*;
import com.cabinet.model.enums.StatutConsultation;

import java.sql.SQLException;
import java.util.List;

public class ConsultationService {

    private final ConsultationDAO consultationDAO = new ConsultationDAO();
    private final InterventionDAO interventionDAO = new InterventionDAO();
    private final OrdonnanceDAO ordonnanceDAO = new OrdonnanceDAO();
    private final CertificatDAO certificatDAO = new CertificatDAO();
    private final DossierMedicalDAO dossierDAO = new DossierMedicalDAO();

    public List<Consultation> getConsultationsByDossier(Long dossierId) throws SQLException {
        return consultationDAO.findByDossier(dossierId);
    }

    public List<Consultation> getConsultationsByMedecin(Long medecinId) throws SQLException {
        return consultationDAO.findByMedecin(medecinId);
    }

    public Consultation getConsultationById(Long id) throws SQLException {
        Consultation c = consultationDAO.findById(id);
        if (c != null) {
            c.setInterventions(interventionDAO.findByConsultation(id));
        }
        return c;
    }

    public void demarrerConsultation(Long patientId, Long medecinId) throws Exception {
        DossierMedical dossier = dossierDAO.findByPatientId(patientId);
        if (dossier == null) throw new Exception("Aucun dossier médical pour ce patient.");
        Consultation c = new Consultation();
        c.setDossierMedicalId(dossier.getId());
        c.setMedecinId(medecinId);
        c.setStatut(StatutConsultation.EN_COURS);
        consultationDAO.save(c);
    }

    public void terminerConsultation(Long id, String observation) throws SQLException {
        Consultation c = consultationDAO.findById(id);
        if (c != null) {
            c.setStatut(StatutConsultation.TERMINEE);
            c.setObservationMedecin(observation);
            consultationDAO.update(c);
        }
    }

    public void ajouterIntervention(InterventionMedecin intervention) throws SQLException {
        interventionDAO.save(intervention);
    }

    public void supprimerIntervention(Long id) throws SQLException {
        interventionDAO.delete(id);
    }

    public List<InterventionMedecin> getInterventions(Long consultationId) throws SQLException {
        return interventionDAO.findByConsultation(consultationId);
    }

    public void creerOrdonnance(Ordonnance ordonnance) throws Exception {
        if (ordonnance.getConsultationId() == null) throw new Exception("Consultation obligatoire.");
        ordonnanceDAO.save(ordonnance);
        for (Prescription p : ordonnance.getPrescriptions()) {
            p.setOrdonnanceId(ordonnance.getId());
            ordonnanceDAO.savePrescription(p);
        }
    }

    public List<Ordonnance> getOrdonnancesParConsultation(Long consultationId) throws SQLException {
        List<Ordonnance> list = ordonnanceDAO.findByConsultation(consultationId);
        for (Ordonnance o : list) {
            o.setPrescriptions(ordonnanceDAO.findPrescriptions(o.getId()));
        }
        return list;
    }

    public List<Ordonnance> getOrdonnancesParPatient(Long patientId) throws SQLException {
        List<Ordonnance> list = ordonnanceDAO.findByPatient(patientId);
        for (Ordonnance o : list) {
            o.setPrescriptions(ordonnanceDAO.findPrescriptions(o.getId()));
        }
        return list;
    }

    public void creerCertificat(Certificat certificat) throws Exception {
        if (certificat.getDateDebut() == null || certificat.getDateFin() == null) throw new Exception("Les dates sont obligatoires.");
        certificatDAO.save(certificat);
    }

    public List<Certificat> getCertificatsParConsultation(Long consultationId) throws SQLException {
        return certificatDAO.findByConsultation(consultationId);
    }

    public List<Certificat> getCertificatsParPatient(Long patientId) throws SQLException {
        return certificatDAO.findByPatient(patientId);
    }

    public void supprimerCertificat(Long id) throws SQLException {
        certificatDAO.delete(id);
    }

    public int countConsultationsAujourdhui(Long medecinId) throws SQLException {
        return consultationDAO.countToday(medecinId);
    }
}
