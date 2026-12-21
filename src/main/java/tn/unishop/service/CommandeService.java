package tn.unishop.service;

import tn.unishop.dao.CommandeDAO;

import java.sql.SQLException;

public class CommandeService {

    private final CommandeDAO commandeDAO = new CommandeDAO();

    public int passerCommande(
            String nom,
            String email,
            int produitId,
            int quantite
    ) throws SQLException {

        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }

        if (email == null ||
            !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Adresse e-mail invalide.");
        }

        if (produitId <= 0) {
            throw new IllegalArgumentException("Identifiant du produit invalide.");
        }

        if (quantite < 1) {
            throw new IllegalArgumentException(
                "La quantité doit être supérieure à zéro."
            );
        }

        return commandeDAO.enregistrer(
            nom.trim(),
            email.trim(),
            produitId,
            quantite
        );
    }
}