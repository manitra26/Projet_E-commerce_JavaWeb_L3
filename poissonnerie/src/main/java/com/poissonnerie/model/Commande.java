package com.poissonnerie.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "commandes")
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(name = "date_commande")
    private LocalDateTime dateCommande = LocalDateTime.now();

    @Column(nullable = false)
    private BigDecimal total;

    @Column(nullable = false)
    private String statut = "EN_ATTENTE"; // EN_ATTENTE, CONFIRMEE, PREPAREE, PRETE, LIVREE, ANNULEE

    private String modePaiement; // ESPECES, MOBILE_MONEY

    private String modeLivraison; // EMPORTER, LIVRAISON

    private String adresseLivraison;

    @Column(columnDefinition = "TEXT")
    private String notesClient;

    @Column(name = "facture_envoyee")
    private Boolean factureEnvoyee = false;

    @OneToOne(mappedBy = "commande", fetch = FetchType.LAZY)
    private Payment paiement;

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneCommande> lignes = new ArrayList<>();

    // Constructeurs
    public Commande() {}

    public Commande(Client client, BigDecimal total) {
        this.client = client;
        this.total = total;
    }

    // Méthode utilitaire
    public void ajouterLigne(LigneCommande ligne) {
        lignes.add(ligne);
        ligne.setCommande(this);
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public LocalDateTime getDateCommande() { return dateCommande; }
    public void setDateCommande(LocalDateTime dateCommande) { this.dateCommande = dateCommande; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getModePaiement() { return modePaiement; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }

    public String getModeLivraison() { return modeLivraison; }
    public void setModeLivraison(String modeLivraison) { this.modeLivraison = modeLivraison; }

    public String getAdresseLivraison() { return adresseLivraison; }
    public void setAdresseLivraison(String adresseLivraison) { this.adresseLivraison = adresseLivraison; }

    public String getNotesClient() { return notesClient; }
    public void setNotesClient(String notesClient) { this.notesClient = notesClient; }

    public Boolean getFactureEnvoyee() { return factureEnvoyee; }
    public void setFactureEnvoyee(Boolean factureEnvoyee) { this.factureEnvoyee = factureEnvoyee; }

    public Payment getPaiement() { return paiement; }
    public void setPaiement(Payment paiement) { this.paiement = paiement; }

    public List<LigneCommande> getLignes() { return lignes; }
    public void setLignes(List<LigneCommande> lignes) { this.lignes = lignes; }
}