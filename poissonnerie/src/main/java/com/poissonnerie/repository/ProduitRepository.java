package com.poissonnerie.repository;

import com.poissonnerie.model.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

    // Produits disponibles
    List<Produit> findByDisponibleTrue();

    // Produits par catégorie
    List<Produit> findByCategorieAndDisponibleTrue(String categorie);

    // Recherche par nom (LIKE)
    @Query("SELECT p FROM Produit p WHERE p.nom LIKE %:nom% AND p.disponible = true")
    List<Produit> rechercherParNom(@Param("nom") String nom);

    // Stock faible (< 10kg)
    List<Produit> findByStockLessThanAndDisponibleTrue(BigDecimal seuil);
}