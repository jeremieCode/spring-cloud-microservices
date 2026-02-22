package org.ensimag.factureservice.model;

public class LigneFacture {
    private Long produitId;
    private String produitNom;
    private Double prixUnitaire;
    private Integer quantite;
    private Double sousTotal; // quantite * prixUnitaire

    public LigneFacture() {
    }

    public LigneFacture(Long produitId, String produitNom, Double prixUnitaire, Integer quantite) {
        this.produitId = produitId;
        this.produitNom = produitNom;
        this.prixUnitaire = prixUnitaire;
        this.quantite = quantite;
        this.sousTotal = prixUnitaire * quantite;
    }

    // Getters et Setters
    public Long getProduitId() {
        return produitId;
    }

    public void setProduitId(Long produitId) {
        this.produitId = produitId;
    }

    public String getProduitNom() {
        return produitNom;
    }

    public void setProduitNom(String produitNom) {
        this.produitNom = produitNom;
    }

    public Double getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(Double prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
        this.sousTotal = this.prixUnitaire * this.quantite;
    }

    public Integer getQuantite() {
        return quantite;
    }

    public void setQuantite(Integer quantite) {
        this.quantite = quantite;
        this.sousTotal = this.prixUnitaire * this.quantite;
    }

    public Double getSousTotal() {
        return sousTotal;
    }
}
