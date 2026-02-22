package org.ensimag.facturelbservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/factures")
public class FactureLbController {

    private static final Logger logger = LoggerFactory.getLogger(FactureLbController.class);

    @Autowired
    private RestTemplate restTemplate;

    private static final String FACTURE_SERVICE_URL = "http://facture-service/factures";

    /**
     * POST /factures - Créer une facture (avec load balancing)
     */
    @PostMapping
    public ResponseEntity<Object> creerFacture(@RequestBody Object request) {
        logger.info(">>> [FACTURE-LB] Redirection vers facture-service pour POST");
        Object response = restTemplate.postForObject(FACTURE_SERVICE_URL, request, Object.class);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /factures - Récupérer toutes les factures (avec load balancing)
     */
    @GetMapping
    public ResponseEntity<Object> getAllFactures() {
        logger.info(">>> [FACTURE-LB] Redirection vers facture-service pour GET all");
        Object response = restTemplate.getForObject(FACTURE_SERVICE_URL, Object.class);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /factures/{id} - Récupérer une facture par ID (avec load balancing)
     */
    @GetMapping("/{id}")
    public ResponseEntity<Object> getFactureById(@PathVariable Long id) {
        logger.info(">>> [FACTURE-LB] Redirection vers facture-service pour GET id: {}", id);
        String url = FACTURE_SERVICE_URL + "/" + id;
        Object response = restTemplate.getForObject(url, Object.class);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /factures/client/{nom} - Récupérer factures par client (avec load balancing)
     */
    @GetMapping("/client/{nom}")
    public ResponseEntity<Object> getFacturesByClient(@PathVariable String nom) {
        logger.info(">>> [FACTURE-LB] Redirection vers facture-service pour GET client: {}", nom);
        String url = FACTURE_SERVICE_URL + "/client/" + nom;
        Object response = restTemplate.getForObject(url, Object.class);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /factures/statistiques/* - Proxy pour toutes les statistiques
     */
    @GetMapping("/statistiques/{path}")
    public ResponseEntity<Object> getStatistiques(@PathVariable String path) {
        logger.info(">>> [FACTURE-LB] Redirection vers facture-service pour statistiques: {}", path);
        String url = FACTURE_SERVICE_URL + "/statistiques/" + path;
        Object response = restTemplate.getForObject(url, Object.class);
        return ResponseEntity.ok(response);
    }
}
