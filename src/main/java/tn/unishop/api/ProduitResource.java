package tn.unishop.api;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import tn.unishop.model.Produit;
import tn.unishop.service.ProduitService;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Path("/produits")
@Produces(MediaType.APPLICATION_JSON)
public class ProduitResource {

    private final ProduitService produitService = new ProduitService();

    // GET : Liste de tous les produits
    @GET
    public Response listerProduits() {
        try {
            List<Produit> produits = produitService.listerProduits();
            return Response.ok(produits).build();

        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erreur lors de la récupération des produits.")
                    .build();
        }
    }

    // GET : Produit par identifiant
    @GET
    @Path("/{id}")
    public Response trouverProduit(@PathParam("id") int id) {
        try {
            Optional<Produit> produit = produitService.trouverProduitParId(id);

            if (produit.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Produit introuvable.")
                        .build();
            }

            return Response.ok(produit.get()).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();

        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erreur lors de la récupération du produit.")
                    .build();
        }
    }

    // GET : Recherche de produits
    @GET
    @Path("/recherche")
    public Response rechercherProduits(@QueryParam("q") String terme) {
        try {
            List<Produit> produits = produitService.rechercherProduits(terme);
            return Response.ok(produits).build();

        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Erreur lors de la recherche.")
                    .build();
        }
    }
}