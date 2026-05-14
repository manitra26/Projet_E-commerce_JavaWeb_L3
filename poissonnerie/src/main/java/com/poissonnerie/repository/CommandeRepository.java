package com.poissonnerie.repository;

import com.poissonnerie.model.Commande;
import com.poissonnerie.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CommandeRepository extends JpaRepository<Commande, Long> {

    // Commandes par client (triées par date décroissante)
    List<Commande> findByClientOrderByDateCommandeDesc(Client client);

    // Commandes par statut
    List<Commande> findByStatut(String statut);

    List<Commande> findByStatutOrderByDateCommandeDesc(String statut);

    // Commandes du jour
    @Query("SELECT c FROM Commande c WHERE DATE(c.dateCommande) = CURRENT_DATE")
    List<Commande> findCommandesDuJour();

    // Chiffre d'affaires du jour
    @Query("SELECT COALESCE(SUM(c.total), 0) FROM Commande c WHERE DATE(c.dateCommande) = CURRENT_DATE")
    Double getChiffreAffairesJour();

    // Chiffre d'affaires mensuel
    @Query("SELECT COALESCE(SUM(c.total), 0) FROM Commande c WHERE MONTH(c.dateCommande) = :mois AND YEAR(c.dateCommande) = :annee")
    Double getChiffreAffairesMensuel(@Param("mois") int mois, @Param("annee") int annee);

    // Commandes par période
    List<Commande> findByDateCommandeBetween(LocalDateTime debut, LocalDateTime fin);

    // Compter les commandes du jour
    long countByDateCommandeBetween(LocalDateTime debut, LocalDateTime fin);

    // Dernières commandes (top 10)
    @Query("SELECT c FROM Commande c ORDER BY c.dateCommande DESC")
    List<Commande> findTop10ByOrderByDateCommandeDesc();

    List<Commande> findAllByOrderByDateCommandeDesc();
}