package org.ensimag.factureservice.controller;

import org.ensimag.factureservice.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/factures")
public class FactureController {

    private static final Logger logger = LoggerFactory.getLogger(FactureController.class);

    @Autowired
    private RestTemplate restTemplate;

    private static final String PRODUITS_URL = "http://produits-lb-service/produits";

    // Stockage en mémoire des factures
    private List<Facture> factures = new ArrayList<>();
    private AtomicLong nextId = new AtomicLong(1);

    /**
     * POST /factures
     * Créer une facture pour un client avec plusieurs produits
     */
    @PostMapping
    public ResponseEntity<?> creerFacture(@RequestBody FactureRequest request) {
        logger.info(">>> Création d'une facture pour le client: {}", request.getClientNom());

        if (request.getProduits() == null || request.getProduits().isEmpty()) {
            return ResponseEntity.badRequest().body("La facture doit contenir au moins un produit");
        }

        Facture facture = new Facture(request.getClientNom());
        facture.setId(nextId.getAndIncrement());

        // Pour chaque produit demandé, récupérer les infos depuis produits-lb-service
        for (FactureRequest.LigneRequest ligneReq : request.getProduits()) {
            try {
                String url = PRODUITS_URL + "/" + ligneReq.getProduitId();
                logger.debug(">>> Appel à {}", url);
                
                Produit produit = restTemplate.getForObject(url, Produit.class);
                
                if (produit == null) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Produit " + ligneReq.getProduitId() + " introuvable");
                }

                // Vérifier la quantité disponible
                if (produit.getQuantiteDisponible() < ligneReq.getQuantite()) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Quantité insuffisante pour le produit " + produit.getNom() + 
                              " (disponible: " + produit.getQuantiteDisponible() + ")");
                }

                // Créer la ligne de facture
                LigneFacture ligne = new LigneFacture(
                    produit.getId(),
                    produit.getNom(),
                    produit.getPrix(),
                    ligneReq.getQuantite()
                );
                facture.ajouterLigne(ligne);

            } catch (Exception e) {
                logger.error("Erreur lors de la récupération du produit {}", ligneReq.getProduitId(), e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de la récupération des informations produit");
            }
        }

        factures.add(facture);
        logger.info(">>> Facture {} créée avec succès. Total: {}", facture.getId(), facture.getTotal());

        return ResponseEntity.status(HttpStatus.CREATED).body(facture);
    }

    /**
     * GET /factures
     * Récupérer toutes les factures
     */
    @GetMapping
    public ResponseEntity<List<Facture>> getAllFactures() {
        logger.debug(">>> Récupération de toutes les factures");
        return ResponseEntity.ok(factures);
    }

    /**
     * GET /factures/{id}
     * Récupérer une facture par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Facture> getFactureById(@PathVariable Long id) {
        logger.debug(">>> Récupération de la facture {}", id);

        for (Facture f : factures) {
            if (f.getId().equals(id)) {
                return ResponseEntity.ok(f);
            }
        }

        return ResponseEntity.notFound().build();
    }

    /**
     * GET /factures/client/{nom}
     * Récupérer toutes les factures d'un client
     */
    @GetMapping("/client/{nom}")
    public ResponseEntity<List<Facture>> getFacturesByClient(@PathVariable String nom) {
        logger.debug(">>> Récupération des factures du client: {}", nom);

        List<Facture> facturesClient = new ArrayList<>();
        for (Facture f : factures) {
            if (f.getClientNom().equalsIgnoreCase(nom)) {
                facturesClient.add(f);
            }
        }

        return ResponseEntity.ok(facturesClient);
    }

    /**
     * GET /factures/statistiques/nombre-produits-catalogue
     * Nombre total de produits dans le catalogue
     */
    @GetMapping("/statistiques/nombre-produits-catalogue")
    public ResponseEntity<Integer> getNombreProduitsEnStock() {
        logger.debug(">>> Appel à {}", PRODUITS_URL);

        Produit[] produits = restTemplate.getForObject(PRODUITS_URL, Produit[].class);
        if (produits == null) {
            return ResponseEntity.ok(0);
        }

        return ResponseEntity.ok(produits.length);
    }

    /**
     * GET /factures/statistiques/valeur-totale-stock
     * Valeur totale du stock (prix * quantité pour tous les produits)
     */
    @GetMapping("/statistiques/valeur-totale-stock")
    public ResponseEntity<Double> getValeurTotaleStock() {
        logger.debug(">>> Appel à {}", PRODUITS_URL);

        Produit[] produits = restTemplate.getForObject(PRODUITS_URL, Produit[].class);
        if (produits == null || produits.length == 0) {
            return ResponseEntity.ok(0.0);
        }

        double total = 0.0;
        for (Produit p : produits) {
            total += p.getPrix() * p.getQuantiteDisponible();
        }

        return ResponseEntity.ok(total);
    }

    /**
     * GET /factures/statistiques/produit-plus-cher
     * Produit avec le prix le plus élevé du catalogue
     */
    @GetMapping("/statistiques/produit-plus-cher")
    public ResponseEntity<Produit> getProduitPlusCher() {
        logger.debug(">>> Appel à {}", PRODUITS_URL);

        Produit[] produits = restTemplate.getForObject(PRODUITS_URL, Produit[].class);
        if (produits == null || produits.length == 0) {
            return ResponseEntity.notFound().build();
        }

        Produit produitMax = produits[0];
        for (Produit p : produits) {
            if (p.getPrix() > produitMax.getPrix()) {
                produitMax = p;
            }
        }

        return ResponseEntity.ok(produitMax);
    }

    /**
     * GET /factures/statistiques/tous-produits
     * Récupérer tous les produits du catalogue
     */
    @GetMapping("/statistiques/tous-produits")
    public ResponseEntity<List<Produit>> getTousLesProduits() {
        logger.debug(">>> Appel à {}", PRODUITS_URL);

        Produit[] produits = restTemplate.getForObject(PRODUITS_URL, Produit[].class);
        if (produits == null) {
            return ResponseEntity.ok(new ArrayList<>());
        }

        List<Produit> listeProduits = new ArrayList<>();
        for (Produit p : produits) {
            listeProduits.add(p);
        }

        return ResponseEntity.ok(listeProduits);
    }
}
