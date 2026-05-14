package com.poissonnerie.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "paiements")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "commande_id", nullable = false)
    private Commande commande;

    private String modePaiement; // ESPECES, MOBILE_MONEY, CARTE

    private String statut; // EN_ATTENTE, PAYE, ECHEC

    private LocalDateTime datePaiement;

    private String reference;

    // Constructeurs
    public Payment() {}

    public Payment(Commande commande, String modePaiement, String reference) {
        this.commande = commande;
        this.modePaiement = modePaiement;
        this.reference = reference;
        this.statut = "PAYE";
        this.datePaiement = LocalDateTime.now();
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Commande getCommande() { return commande; }
    public void setCommande(Commande commande) { this.commande = commande; }

    public String getModePaiement() { return modePaiement; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public LocalDateTime getDatePaiement() { return datePaiement; }
    public void setDatePaiement(LocalDateTime datePaiement) { this.datePaiement = datePaiement; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
}