package com.poissonnerie.dto;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class PanierDTO {

    private Map<Long, LignePanier> items = new HashMap<>();

    // Classe interne pour chaque ligne du panier
    public static class LignePanier {
        private Long produitId;
        private String nom;
        private BigDecimal prix;
        private BigDecimal quantite;

        public LignePanier() {}

        public LignePanier(Long produitId, String nom, BigDecimal prix, BigDecimal quantite) {
            this.produitId = produitId;
            this.nom = nom;
            this.prix = prix;
            this.quantite = quantite;
        }

        public BigDecimal getSousTotal() {
            return prix.multiply(quantite);
        }

        // Getters et Setters
        public Long getProduitId() { return produitId; }
        public void setProduitId(Long produitId) { this.produitId = produitId; }

        public String getNom() { return nom; }
        public void setNom(String nom) { this.nom = nom; }

        public BigDecimal getPrix() { return prix; }
        public void setPrix(BigDecimal prix) { this.prix = prix; }

        public BigDecimal getQuantite() { return quantite; }
        public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }
    }

    // Ajouter un article (ou augmenter quantité si existant)
    public void ajouter(LignePanier ligne) {
        if (items.containsKey(ligne.getProduitId())) {
            LignePanier existant = items.get(ligne.getProduitId());
            existant.setQuantite(existant.getQuantite().add(ligne.getQuantite()));
        } else {
            items.put(ligne.getProduitId(), ligne);
        }
    }

    // Supprimer un article
    public void supprimer(Long produitId) {
        items.remove(produitId);
    }

    // Modifier la quantité d'un article
    public void modifierQuantite(Long produitId, BigDecimal quantite) {
        if (items.containsKey(produitId)) {
            if (quantite.compareTo(BigDecimal.ZERO) <= 0) {
                items.remove(produitId);
            } else {
                items.get(produitId).setQuantite(quantite);
            }
        }
    }

    // Obtenir tous les articles
    public Map<Long, LignePanier> getItems() {
        return items;
    }

    // Calculer le total du panier
    public BigDecimal getTotal() {
        return items.values().stream()
                .map(LignePanier::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Vérifier si le panier est vide
    public boolean isEmpty() {
        return items.isEmpty();
    }

    // Vider le panier
    public void vider() {
        items.clear();
    }

    // Compter le nombre d'articles
    public int getNombreArticles() {
        return items.size();
    }
}