package tn.unishop.api;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import tn.unishop.service.CommandeService;

import java.sql.SQLException;

@Path("/commandes")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CommandeResource {

    private final CommandeService commandeService = new CommandeService();

    @POST
    public Response passerCommande(CommandeRequest request) {

        if (request == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiResponse("Données de commande manquantes."))
                    .build();
        }

        try {
            int commandeId = commandeService.passerCommande(
                    request.getNom(),
                    request.getEmail(),
                    request.getProduitId(),
                    request.getQuantite()
            );

            return Response.status(Response.Status.CREATED)
                    .entity(new ApiResponse(
                            "Commande enregistrée avec succès. Numéro : " + commandeId
                    ))
                    .build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiResponse(e.getMessage()))
                    .build();

        } catch (SQLException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiResponse(e.getMessage()))
                    .build();
        }
    }

    public static class CommandeRequest {
        private String nom;
        private String email;
        private int produitId;
        private int quantite;

        public CommandeRequest() {
        }

        public String getNom() {
            return nom;
        }

        public void setNom(String nom) {
            this.nom = nom;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public int getProduitId() {
            return produitId;
        }

        public void setProduitId(int produitId) {
            this.produitId = produitId;
        }

        public int getQuantite() {
            return quantite;
        }

        public void setQuantite(int quantite) {
            this.quantite = quantite;
        }
    }

    public static class ApiResponse {
        private String message;

        public ApiResponse() {
        }

        public ApiResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}