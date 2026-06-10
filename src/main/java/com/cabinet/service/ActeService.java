package com.cabinet.service;

import com.cabinet.dao.ActeDAO;
import com.cabinet.model.Acte;

import java.sql.SQLException;
import java.util.List;

public class ActeService {

    private final ActeDAO acteDAO = new ActeDAO();

    public List<Acte> getAllActes() throws SQLException {
        return acteDAO.findAll();
    }

    public Acte getActeById(Long id) throws SQLException {
        return acteDAO.findById(id);
    }

    public void ajouterActe(Acte a) throws Exception {
        if (a.getLibelle() == null || a.getLibelle().isBlank()) throw new Exception("Le libellé est obligatoire.");
        if (a.getPrixDeBase() <= 0) throw new Exception("Le prix doit être supérieur à 0.");
        acteDAO.save(a);
    }

    public void modifierActe(Acte a) throws Exception {
        if (a.getLibelle() == null || a.getLibelle().isBlank()) throw new Exception("Le libellé est obligatoire.");
        acteDAO.update(a);
    }

    public void supprimerActe(Long id) throws SQLException {
        acteDAO.delete(id);
    }
}
