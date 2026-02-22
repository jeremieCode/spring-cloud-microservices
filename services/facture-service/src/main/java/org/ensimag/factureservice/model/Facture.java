package org.ensimag.factureservice.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Facture {
    private Long id;
    private String clientNom;
    private List<LigneFacture> lignes;
    private Double total;
    private LocalDateTime dateCreation;

    public Facture() {
        this.lignes = new ArrayList<>();
        this.dateCreation = LocalDateTime.now();
        this.total = 0.0;
    }

    public Facture(String clientNom) {
        this();
        this.clientNom = clientNom;
    }

    public void ajouterLigne(LigneFacture ligne) {
        this.lignes.add(ligne);
        calculerTotal();
    }

    private void calculerTotal() {
        this.total = 0.0;
        for (LigneFacture ligne : lignes) {
            this.total += ligne.getSousTotal();
        }
    }

    public int getNombreProduits() {
        return lignes.size();
    }

    public LigneFacture getProduitLePlusCher() {
        if (lignes.isEmpty()) {
            return null;
        }
        
        LigneFacture max = lignes.get(0);
        for (LigneFacture ligne : lignes) {
            if (ligne.getPrixUnitaire() > max.getPrixUnitaire()) {
                max = ligne;
            }
        }
        return max;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClientNom() {
        return clientNom;
    }

    public void setClientNom(String clientNom) {
        this.clientNom = clientNom;
    }

    public List<LigneFacture> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneFacture> lignes) {
        this.lignes = lignes;
        calculerTotal();
    }

    public Double getTotal() {
        return total;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
}