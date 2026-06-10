package com.cabinet.service;

import com.cabinet.dao.MedicamentDAO;
import com.cabinet.model.Medicament;

import java.sql.SQLException;
import java.util.List;

public class MedicamentService {

    private final MedicamentDAO medicamentDAO = new MedicamentDAO();

    public List<Medicament> getAllMedicaments() throws SQLException {
        return medicamentDAO.findAll();
    }

    public Medicament getMedicamentById(Long id) throws SQLException {
        return medicamentDAO.findById(id);
    }

    public List<Medicament> searchMedicaments(String query) throws SQLException {
        return medicamentDAO.search(query);
    }

    public void ajouterMedicament(Medicament m) throws Exception {
        if (m.getNom() == null || m.getNom().isBlank()) throw new Exception("Le nom est obligatoire.");
        medicamentDAO.save(m);
    }

    public void modifierMedicament(Medicament m) throws Exception {
        if (m.getNom() == null || m.getNom().isBlank()) throw new Exception("Le nom est obligatoire.");
        medicamentDAO.update(m);
    }

    public void supprimerMedicament(Long id) throws SQLException {
        medicamentDAO.delete(id);
    }
}
