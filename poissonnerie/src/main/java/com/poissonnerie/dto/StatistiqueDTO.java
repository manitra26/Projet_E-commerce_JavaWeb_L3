package com.poissonnerie.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class StatistiqueDTO {

    private Double chiffreAffairesJour;
    private Double chiffreAffairesMois;
    private Double chiffreAffairesAnnee;
    private Long nombreCommandesJour;
    private Long nombreCommandesMois;
    private Long nombreClients;
    private Long nombreProduits;
    private List<ProduitVenteDTO> produitsPopulaires;
    private Map<String, Double> ventesParCategorie;
    private List<VenteParJourDTO> ventesParJour;

    // Getters et Setters
    public Double getChiffreAffairesJour() { return chiffreAffairesJour; }
    public void setChiffreAffairesJour(Double chiffreAffairesJour) { this.chiffreAffairesJour = chiffreAffairesJour; }

    public Double getChiffreAffairesMois() { return chiffreAffairesMois; }
    public void setChiffreAffairesMois(Double chiffreAffairesMois) { this.chiffreAffairesMois = chiffreAffairesMois; }

    public Double getChiffreAffairesAnnee() { return chiffreAffairesAnnee; }
    public void setChiffreAffairesAnnee(Double chiffreAffairesAnnee) { this.chiffreAffairesAnnee = chiffreAffairesAnnee; }

    public Long getNombreCommandesJour() { return nombreCommandesJour; }
    public void setNombreCommandesJour(Long nombreCommandesJour) { this.nombreCommandesJour = nombreCommandesJour; }

    public Long getNombreCommandesMois() { return nombreCommandesMois; }
    public void setNombreCommandesMois(Long nombreCommandesMois) { this.nombreCommandesMois = nombreCommandesMois; }

    public Long getNombreClients() { return nombreClients; }
    public void setNombreClients(Long nombreClients) { this.nombreClients = nombreClients; }

    public Long getNombreProduits() { return nombreProduits; }
    public void setNombreProduits(Long nombreProduits) { this.nombreProduits = nombreProduits; }

    public List<ProduitVenteDTO> getProduitsPopulaires() { return produitsPopulaires; }
    public void setProduitsPopulaires(List<ProduitVenteDTO> produitsPopulaires) { this.produitsPopulaires = produitsPopulaires; }

    public Map<String, Double> getVentesParCategorie() { return ventesParCategorie; }
    public void setVentesParCategorie(Map<String, Double> ventesParCategorie) { this.ventesParCategorie = ventesParCategorie; }

    public List<VenteParJourDTO> getVentesParJour() { return ventesParJour; }
    public void setVentesParJour(List<VenteParJourDTO> ventesParJour) { this.ventesParJour = ventesParJour; }

    // Classes internes
    public static class ProduitVenteDTO {
        private String nom;
        private Long quantiteVendue;
        private Double chiffreAffaires;

        public ProduitVenteDTO(String nom, Long quantiteVendue, Double chiffreAffaires) {
            this.nom = nom;
            this.quantiteVendue = quantiteVendue;
            this.chiffreAffaires = chiffreAffaires;
        }

        // Getters
        public String getNom() { return nom; }
        public Long getQuantiteVendue() { return quantiteVendue; }
        public Double getChiffreAffaires() { return chiffreAffaires; }
    }

    public static class VenteParJourDTO {
        private String date;
        private Double total;

        public VenteParJourDTO(String date, Double total) {
            this.date = date;
            this.total = total;
        }

        public String getDate() { return date; }
        public Double getTotal() { return total; }
    }
}