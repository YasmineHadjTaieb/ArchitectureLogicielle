package tn.unishop.service;

import tn.unishop.dao.ProduitDAO;
import tn.unishop.model.Produit;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProduitService {

    private final ProduitDAO produitDAO = new ProduitDAO();

    public List<Produit> listerProduits() throws SQLException {
        return produitDAO.lister();
    }

    public List<Produit> rechercherProduits(String terme) throws SQLException {
        if (terme == null || terme.isBlank()) {
            return produitDAO.lister();
        }

        return produitDAO.rechercher(terme);
    }

    public Optional<Produit> trouverProduitParId(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Identifiant invalide.");
        }

        return produitDAO.trouverParId(id);
    }
}