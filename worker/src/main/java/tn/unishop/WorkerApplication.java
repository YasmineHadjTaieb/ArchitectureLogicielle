
package tn.unishop;

import org.camunda.bpm.client.ExternalTaskClient;
import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskService;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

public class WorkerApplication {

    private static final String CAMUNDA_URL =
            "http://localhost:8082/engine-rest";

    private static final String UNISHOP_URL =
            "http://localhost:8081/UniShop/api";

    private static final HttpClient http =
            HttpClient.newHttpClient();

    private static final ObjectMapper mapper =
            new ObjectMapper();

    public static void main(String[] args) {

        ExternalTaskClient client = ExternalTaskClient.create()
                .baseUrl(CAMUNDA_URL)
                .asyncResponseTimeout(1000)
                .build();

        // Tache 1 : consulter le produit et verifier le stock
        client.subscribe("consulter-produit")
                .lockDuration(10000)
                .handler((task, service) -> {
                    try {
                        int produitId =
                                ((Number) task.getVariable("produitId")).intValue();

                        int quantite =
                                ((Number) task.getVariable("quantite")).intValue();

                        HttpRequest request = HttpRequest.newBuilder()
                                .uri(URI.create(
                                        UNISHOP_URL + "/produits/" + produitId))
                                .GET()
                                .build();

                        HttpResponse<String> response =
                                http.send(request,
                                        HttpResponse.BodyHandlers.ofString());

                        if (response.statusCode() != 200) {
                            throw new RuntimeException(
                                    "Produit introuvable ou API indisponible");
                        }

                        JsonNode produit =
                                mapper.readTree(response.body());

                        int stock = produit.get("stock").asInt();

                        boolean suffisant = stock >= quantite;

                        Map<String, Object> variables = new HashMap<>();
                        variables.put("stockSuffisant", suffisant);

                        service.complete(task, variables);

                        System.out.println(
                                "Stock : " + stock +
                                " | Quantite demandee : " + quantite +
                                " | Suffisant : " + suffisant);

                    } catch (Exception e) {
                        System.err.println(e.getMessage());
                        service.handleFailure(
                                task, "Erreur consultation produit",
                                e.toString(), 0, 5000);
                    }
                }).open();

        // Tache 2 : creer la commande
        client.subscribe("creer-commande")
                .lockDuration(10000)
                .handler((task, service) -> {
                    try {
                        Map<String, Object> commande = new HashMap<>();

                        commande.put("nom", task.getVariable("nom"));
                        commande.put("email", task.getVariable("email"));
                        commande.put("produitId",
                                task.getVariable("produitId"));
                        commande.put("quantite",
                                task.getVariable("quantite"));

                        String json = mapper.writeValueAsString(commande);

                        HttpRequest request = HttpRequest.newBuilder()
                                .uri(URI.create(
                                        UNISHOP_URL + "/commandes"))
                                .header("Content-Type", "application/json")
                                .POST(HttpRequest.BodyPublishers.ofString(json))
                                .build();

                        HttpResponse<String> response =
                                http.send(request,
                                        HttpResponse.BodyHandlers.ofString());

                        if (response.statusCode() < 200 ||
                                response.statusCode() >= 300) {
                            throw new RuntimeException(
                                    "Erreur creation commande : " +
                                    response.body());
                        }

                        service.complete(task);

                        System.out.println("Commande creee avec succes !");

                    } catch (Exception e) {
                        System.err.println(e.getMessage());
                        service.handleFailure(
                                task, "Erreur creation commande",
                                e.toString(), 0, 5000);
                    }
                }).open();

        System.out.println("UniShop Worker demarre !");
    }
}
