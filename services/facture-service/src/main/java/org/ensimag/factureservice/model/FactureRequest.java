package org.ensimag.factureservice.model;

import java.util.List;

public class FactureRequest {
    private String clientNom;
    private List<LigneRequest> produits;

    public FactureRequest() {
    }

    public String getClientNom() {
        return clientNom;
    }

    public void setClientNom(String clientNom) {
        this.clientNom = clientNom;
    }

    public List<LigneRequest> getProduits() {
        return produits;
    }

    public void setProduits(List<LigneRequest> produits) {
        this.produits = produits;
    }

    public static class LigneRequest {
        private Long produitId;
        private Integer quantite;

        public LigneRequest() {
        }

        public Long getProduitId() {
            return produitId;
        }

        public void setProduitId(Long produitId) {
            this.produitId = produitId;
        }

        public Integer getQuantite() {
            return quantite;
        }

        public void setQuantite(Integer quantite) {
            this.quantite = quantite;
        }
    }
}