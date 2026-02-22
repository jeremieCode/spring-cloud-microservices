package org.ensimag.produitslbservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/produits")
public class ProduitsLbController {

    private static final Logger logger = LoggerFactory.getLogger(ProduitsLbController.class);

    @Autowired
    private RestTemplate restTemplate;

    private static final String PRODUITS_SERVICE_URL = "http://produits-service/produits";

    /**
     * GET /produits - Récupérer tous les produits (avec load balancing)
     */
    @GetMapping
    public ResponseEntity<Object> getAllProduits() {
        logger.info(">>> [PRODUITS-LB] Redirection vers produits-service pour GET all");
        Object response = restTemplate.getForObject(PRODUITS_SERVICE_URL, Object.class);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /produits/{id} - Récupérer un produit par ID (avec load balancing)
     */
    @GetMapping("/{id}")
    public ResponseEntity<Object> getProduitById(@PathVariable Long id) {
        logger.info(">>> [PRODUITS-LB] Redirection vers produits-service pour GET id: {}", id);
        String url = PRODUITS_SERVICE_URL + "/" + id;
        Object response = restTemplate.getForObject(url, Object.class);
        return ResponseEntity.ok(response);
    }

    /**
     * POST /produits - Créer un produit (avec load balancing)
     */
    @PostMapping
    public ResponseEntity<Object> createProduit(@RequestBody Object produit) {
        logger.info(">>> [PRODUITS-LB] Redirection vers produits-service pour POST");
        Object response = restTemplate.postForObject(PRODUITS_SERVICE_URL, produit, Object.class);
        return ResponseEntity.ok(response);
    }

    /**
     * PUT /produits/{id} - Mettre à jour un produit (avec load balancing)
     */
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateProduit(@PathVariable Long id, @RequestBody Object produit) {
        logger.info(">>> [PRODUITS-LB] Redirection vers produits-service pour PUT id: {}", id);
        String url = PRODUITS_SERVICE_URL + "/" + id;
        restTemplate.put(url, produit);
        return ResponseEntity.ok().build();
    }

    /**
     * PUT /produits/{id}/quantite - Mettre à jour la quantité (avec load balancing)
     */
    @PutMapping("/{id}/quantite")
    public ResponseEntity<Void> updateQuantite(@PathVariable Long id, @RequestParam Integer quantite) {
        logger.info(">>> [PRODUITS-LB] Redirection vers produits-service pour PUT quantite id: {}", id);
        String url = PRODUITS_SERVICE_URL + "/" + id + "/quantite?quantite=" + quantite;
        restTemplate.put(url, null);
        return ResponseEntity.ok().build();
    }

    /**
     * DELETE /produits/{id} - Supprimer un produit (avec load balancing)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduit(@PathVariable Long id) {
        logger.info(">>> [PRODUITS-LB] Redirection vers produits-service pour DELETE id: {}", id);
        String url = PRODUITS_SERVICE_URL + "/" + id;
        restTemplate.delete(url);
        return ResponseEntity.noContent().build();
    }
}
