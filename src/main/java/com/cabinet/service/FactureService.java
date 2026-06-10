package com.cabinet.service;

import com.cabinet.dao.FactureDAO;
import com.cabinet.dao.SituationFinanciereDAO;
import com.cabinet.model.Facture;
import com.cabinet.model.SituationFinanciere;
import com.cabinet.model.enums.StatutFacture;
import com.cabinet.model.enums.StatutSF;

import java.sql.SQLException;
import java.util.List;

public class FactureService {

    private final FactureDAO factureDAO = new FactureDAO();
    private final SituationFinanciereDAO sfDAO = new SituationFinanciereDAO();

    public List<Facture> getAllFactures() throws SQLException {
        return factureDAO.findAll();
    }

    public List<Facture> getFacturesByPatient(Long patientId) throws SQLException {
        return factureDAO.findByPatient(patientId);
    }

    public void creerFacture(Facture f) throws Exception {
        if (f.getPatientId() == null) throw new Exception("Le patient est obligatoire.");
        if (f.getTotalFacture() <= 0) throw new Exception("Le montant doit être supérieur à 0.");
        f.setReste(f.getTotalFacture() - f.getTotalPaye());
        f.setStatut(f.getReste() <= 0 ? StatutFacture.PAYE : (f.getTotalPaye() > 0 ? StatutFacture.PARTIELLEMENT_PAYE : StatutFacture.EN_ATTENTE));
        factureDAO.save(f);
        updateSituationFinanciere(f.getPatientId());
    }

    public void enregistrerPaiement(Long factureId, double montantPaye) throws Exception {
        Facture f = factureDAO.findById(factureId);
        if (f == null) throw new Exception("Facture introuvable.");
        f.setTotalPaye(f.getTotalPaye() + montantPaye);
        f.setReste(f.getTotalFacture() - f.getTotalPaye());
        if (f.getReste() <= 0) {
            f.setReste(0);
            f.setStatut(StatutFacture.PAYE);
        } else {
            f.setStatut(StatutFacture.PARTIELLEMENT_PAYE);
        }
        factureDAO.update(f);
        updateSituationFinanciere(f.getPatientId());
    }

    public void annulerFacture(Long id) throws Exception {
        Facture f = factureDAO.findById(id);
        if (f == null) throw new Exception("Facture introuvable.");
        f.setStatut(StatutFacture.ANNULE);
        factureDAO.update(f);
    }

    public void supprimerFacture(Long id) throws SQLException {
        factureDAO.delete(id);
    }

    public double getTotalRevenusMois() throws SQLException {
        return factureDAO.getTotalRevenusMois();
    }

    public List<SituationFinanciere> getAllSituationsFinancieres() throws SQLException {
        return sfDAO.findAll();
    }

    public SituationFinanciere getSituationByPatient(Long patientId) throws SQLException {
        return sfDAO.findByPatient(patientId);
    }

    private void updateSituationFinanciere(Long patientId) throws Exception {
        List<Facture> factures = factureDAO.findByPatient(patientId);
        double totalActes = 0, totalPaye = 0;
        for (Facture f : factures) {
            if (f.getStatut() != StatutFacture.ANNULE) {
                totalActes += f.getTotalFacture();
                totalPaye += f.getTotalPaye();
            }
        }
        SituationFinanciere sf = sfDAO.findByPatient(patientId);
        if (sf != null) {
            sf.setTotaleDesActes(totalActes);
            sf.setTotalePaye(totalPaye);
            sf.setCredit(totalActes - totalPaye);
            sf.setStatut(sf.getCredit() > 0 ? StatutSF.ACTIF : StatutSF.SOLDE);
            sfDAO.update(sf);
        }
    }
}
