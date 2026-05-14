package com.poissonnerie.service;

import com.poissonnerie.dto.StatistiqueDTO;
import com.poissonnerie.model.Commande;
import com.poissonnerie.model.LigneCommande;
import com.poissonnerie.repository.ClientRepository;
import com.poissonnerie.repository.CommandeRepository;
import com.poissonnerie.repository.ProduitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatistiqueService {

    @Autowired
    private CommandeRepository commandeRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ProduitRepository produitRepository;

    public StatistiqueDTO getStatistiques() {
        StatistiqueDTO stats = new StatistiqueDTO();

        LocalDateTime debutJour = LocalDate.now().atStartOfDay();
        LocalDateTime finJour = debutJour.plusDays(1);
        LocalDateTime debutMois = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime debutAnnee = LocalDate.now().withDayOfYear(1).atStartOfDay();

        // Chiffre d'affaires - Convertir BigDecimal en Double
        List<Commande> commandesJour = commandeRepository.findByDateCommandeBetween(debutJour, finJour);
        List<Commande> commandesMois = commandeRepository.findByDateCommandeBetween(debutMois, LocalDateTime.now());
        List<Commande> commandesAnnee = commandeRepository.findByDateCommandeBetween(debutAnnee, LocalDateTime.now());

        stats.setChiffreAffairesJour(commandesJour.stream().mapToDouble(c -> c.getTotal().doubleValue()).sum());
        stats.setChiffreAffairesMois(commandesMois.stream().mapToDouble(c -> c.getTotal().doubleValue()).sum());
        stats.setChiffreAffairesAnnee(commandesAnnee.stream().mapToDouble(c -> c.getTotal().doubleValue()).sum());

        // Nombre de commandes
        stats.setNombreCommandesJour((long) commandesJour.size());
        stats.setNombreCommandesMois((long) commandesMois.size());

        // Nombre de clients et produits
        stats.setNombreClients(clientRepository.count());
        stats.setNombreProduits(produitRepository.count());

        // Produits les plus vendus
        stats.setProduitsPopulaires(getProduitsPopulaires());

        // Ventes par catégorie
        stats.setVentesParCategorie(getVentesParCategorie());

        // Ventes des 7 derniers jours
        stats.setVentesParJour(getVentes7DerniersJours());

        return stats;
    }

    private List<StatistiqueDTO.ProduitVenteDTO> getProduitsPopulaires() {
        List<Commande> commandes = commandeRepository.findAll();
        Map<String, Long> quantites = new HashMap<>();
        Map<String, Double> ca = new HashMap<>();

        for (Commande commande : commandes) {
            for (LigneCommande ligne : commande.getLignes()) {
                String nom = ligne.getProduit().getNom();
                quantites.merge(nom, ligne.getQuantite().longValue(), Long::sum);
                // Convertir BigDecimal en Double pour le chiffre d'affaires
                ca.merge(nom, ligne.getSousTotal().doubleValue(), Double::sum);
            }
        }

        return quantites.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(entry -> new StatistiqueDTO.ProduitVenteDTO(
                        entry.getKey(),
                        entry.getValue(),
                        ca.get(entry.getKey())
                ))
                .collect(Collectors.toList());
    }

    private Map<String, Double> getVentesParCategorie() {
        List<Commande> commandes = commandeRepository.findAll();
        Map<String, Double> ventesParCategorie = new HashMap<>();

        for (Commande commande : commandes) {
            for (LigneCommande ligne : commande.getLignes()) {
                String categorie = ligne.getProduit().getCategorie();
                // Convertir BigDecimal en Double
                ventesParCategorie.merge(categorie, ligne.getSousTotal().doubleValue(), Double::sum);
            }
        }

        return ventesParCategorie;
    }

    private List<StatistiqueDTO.VenteParJourDTO> getVentes7DerniersJours() {
        List<StatistiqueDTO.VenteParJourDTO> result = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime debut = date.atStartOfDay();
            LocalDateTime fin = debut.plusDays(1);

            List<Commande> commandes = commandeRepository.findByDateCommandeBetween(debut, fin);
            double total = commandes.stream().mapToDouble(c -> c.getTotal().doubleValue()).sum();

            result.add(new StatistiqueDTO.VenteParJourDTO(date.format(formatter), total));
        }

        return result;
    }
}