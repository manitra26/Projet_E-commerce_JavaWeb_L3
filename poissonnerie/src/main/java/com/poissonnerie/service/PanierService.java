package com.poissonnerie.service;

import com.poissonnerie.dto.PanierDTO;
import com.poissonnerie.model.Produit;
import com.poissonnerie.repository.ProduitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;
import java.math.BigDecimal;

@Service
@SessionScope  // Garde le panier pendant toute la session utilisateur
public class PanierService {

    @Autowired
    private ProduitRepository produitRepository;

    private PanierDTO panier = new PanierDTO();

    // Récupérer le panier
    public PanierDTO getPanier() {
        return panier;
    }

    // Ajouter au panier avec vérification stock
    public String ajouterAuPanier(Long produitId, BigDecimal quantite) {
        Produit produit = produitRepository.findById(produitId).orElse(null);

        if (produit == null) {
            return "Produit non trouvé";
        }

        if (!produit.getDisponible()) {
            return "Ce produit n'est pas disponible";
        }

        if (produit.getStock().compareTo(quantite) < 0) {
            return "Stock insuffisant. Stock disponible: " + produit.getStock() + " kg";
        }

        panier.ajouter(new PanierDTO.LignePanier(
                produitId,
                produit.getNom(),
                produit.getPrix(),
                quantite
        ));

        return "success";
    }

    // Modifier la quantité
    public String modifierQuantite(Long produitId, BigDecimal quantite) {
        if (quantite.compareTo(BigDecimal.ZERO) < 0) {
            return "Quantité invalide";
        }

        // Vérifier le stock
        Produit produit = produitRepository.findById(produitId).orElse(null);
        if (produit != null && quantite.compareTo(produit.getStock()) > 0) {
            return "Stock insuffisant. Max: " + produit.getStock() + " kg";
        }

        panier.modifierQuantite(produitId, quantite);
        return "success";
    }

    // Supprimer un article
    public void supprimerDuPanier(Long produitId) {
        panier.supprimer(produitId);
    }

    // Vider le panier
    public void viderPanier() {
        panier.vider();
    }

    // Obtenir le total
    public BigDecimal getTotal() {
        return panier.getTotal();
    }

    // Vérifier si vide
    public boolean isEmpty() {
        return panier.isEmpty();
    }

    // Nombre d'articles
    public int getNombreArticles() {
        return panier.getNombreArticles();
    }
}