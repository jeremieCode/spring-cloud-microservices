package org.ensimag.produitsservice.controller;

import org.ensimag.produitsservice.model.Produit;
import org.ensimag.produitsservice.repository.ProduitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/produits")
public class ProduitController {

    private static final Logger logger = LoggerFactory.getLogger(ProduitController.class);

    @Autowired
    private ProduitRepository produitRepository;

    @Value("${server.port}")
    private String serverPort;

    @GetMapping
    public List<Produit> getAllProduits() {
        logger.info(">>> [PORT {}] Récupération de tous les produits", serverPort);
        return produitRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produit> getProduitById(@PathVariable Long id) {
        logger.info(">>> [PORT {}] Récupération du produit ID: {}", serverPort, id);
        return produitRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Produit> createProduit(@RequestBody Produit produit) {
        logger.info(">>> [PORT {}] Création d'un nouveau produit: {}", serverPort, produit.getNom());
        Produit saved = produitRepository.save(produit);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Produit> updateProduit(@PathVariable Long id, @RequestBody Produit produitUpdate) {
        logger.info(">>> [PORT {}] Mise à jour du produit ID: {}", serverPort, id);
        
        return produitRepository.findById(id)
                .map(produit -> {
                    produit.setNom(produitUpdate.getNom());
                    produit.setPrix(produitUpdate.getPrix());
                    produit.setQuantiteDisponible(produitUpdate.getQuantiteDisponible());
                    return ResponseEntity.ok(produitRepository.save(produit));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/quantite")
    public ResponseEntity<Produit> updateQuantite(@PathVariable Long id, @RequestParam Integer quantite) {
        logger.info(">>> [PORT {}] Mise à jour quantité produit ID: {}", serverPort, id);
        
        return produitRepository.findById(id)
                .map(produit -> {
                    produit.setQuantiteDisponible(quantite);
                    return ResponseEntity.ok(produitRepository.save(produit));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduit(@PathVariable Long id) {
        logger.info(">>> [PORT {}] Suppression produit ID: {}", serverPort, id);
        
        if (produitRepository.existsById(id)) {
            produitRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
