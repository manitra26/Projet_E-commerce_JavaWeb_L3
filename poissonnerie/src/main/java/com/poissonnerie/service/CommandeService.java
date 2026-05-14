package com.poissonnerie.service;

import com.poissonnerie.dto.PanierDTO;
import com.poissonnerie.model.Client;
import com.poissonnerie.model.Commande;
import com.poissonnerie.model.LigneCommande;
import com.poissonnerie.model.Payment;
import com.poissonnerie.model.Produit;
import com.poissonnerie.model.Role;
import com.poissonnerie.repository.ClientRepository;
import com.poissonnerie.repository.CommandeRepository;
import com.poissonnerie.repository.PaymentRepository;
import com.poissonnerie.repository.ProduitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
public class CommandeService {

    @Autowired
    private CommandeRepository commandeRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ProduitRepository produitRepository;

    @Autowired
    private PanierService panierService;

    @Autowired
    private ClientService clientService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PaymentRepository paymentRepository;

    @Transactional
    public Commande validerCommande(String telephone, String nomClient, String adresse,
                                    String modePaiement, String modeLivraison, String adresseLivraison,
                                    String notesClient) {
        return validerCommande(telephone, nomClient, adresse, modePaiement, modeLivraison,
                adresseLivraison, notesClient, null);
    }

    /**
     * Si {@code clientAuthentifie} est renseigné (client connecté), la commande est toujours rattachée à ce
     * compte : factures, paiements et notifications apparaissent dans l'espace client (/clients/...).
     */
    @Transactional
    public Commande validerCommande(String telephone, String nomClient, String adresse,
                                    String modePaiement, String modeLivraison, String adresseLivraison,
                                    String notesClient, Client clientAuthentifie) {

        // 1. Récupérer ou créer le client
        Client client;
        if (clientAuthentifie != null) {
            client = clientRepository.findById(clientAuthentifie.getId())
                    .orElseThrow(() -> new RuntimeException("Compte client introuvable. Reconnectez-vous."));
            if (nomClient != null && !nomClient.isBlank()) {
                client.setNom(nomClient);
            }
            if (adresse != null && !adresse.isBlank()) {
                client.setAdresse(adresse);
            }
            client = clientRepository.save(client);
        } else {
            client = clientRepository.findByTelephone(telephone).orElse(null);
            if (client == null) {
                client = new Client();
                client.setNom(nomClient);
                client.setTelephone(telephone);
                client.setAdresse(adresse);
                String digits = telephone.replaceAll("\\D", "");
                if (digits.isEmpty()) {
                    digits = "client";
                }
                client.setEmail("guest." + digits + "@checkout.poissonnerie");
                client.setMotDePasse(passwordEncoder.encode("GUEST_" + digits));
                client.setRole(Role.CLIENT);
                client = clientRepository.save(client);
            } else {
                if (nomClient != null && !nomClient.isBlank()) {
                    client.setNom(nomClient);
                }
                if (adresse != null && !adresse.isBlank()) {
                    client.setAdresse(adresse);
                }
                client = clientRepository.save(client);
            }
        }

        // 2. Récupérer le panier
        PanierDTO panier = panierService.getPanier();
        if (panier.isEmpty()) {
            throw new RuntimeException("Le panier est vide");
        }

        // 3. Créer la commande
        Commande commande = new Commande();
        commande.setClient(client);
        commande.setTotal(panier.getTotal());
        commande.setModePaiement(modePaiement);
        commande.setModeLivraison(modeLivraison);
        commande.setAdresseLivraison(modeLivraison.equals("LIVRAISON") ? adresseLivraison : null);
        commande.setStatut("EN_ATTENTE");
        commande.setNotesClient(notesClient);
        commande.setFactureEnvoyee(false);

        // 4. Ajouter les lignes de commande et mettre à jour les stocks
        for (Map.Entry<Long, PanierDTO.LignePanier> entry : panier.getItems().entrySet()) {
            PanierDTO.LignePanier lignePanier = entry.getValue();
            Produit produit = produitRepository.findById(lignePanier.getProduitId()).orElse(null);

            if (produit == null) {
                throw new RuntimeException("Produit non trouvé: " + lignePanier.getProduitId());
            }

            // Vérifier le stock
            if (produit.getStock().compareTo(lignePanier.getQuantite()) < 0) {
                throw new RuntimeException("Stock insuffisant pour: " + produit.getNom());
            }

            // Réduire le stock
            produit.setStock(produit.getStock().subtract(lignePanier.getQuantite()));
            produitRepository.save(produit);

            // Créer la ligne de commande
            LigneCommande ligne = new LigneCommande(produit, lignePanier.getQuantite());
            commande.ajouterLigne(ligne);
        }

        // 5. Sauvegarder la commande
        Commande savedCommande = commandeRepository.save(commande);

        Payment payment = new Payment();
        payment.setCommande(savedCommande);
        payment.setModePaiement(modePaiement);
        payment.setStatut("EN_ATTENTE");
        payment.setReference("REF-" + savedCommande.getId());
        payment.setDatePaiement(LocalDateTime.now());
        paymentRepository.save(payment);

        // 6. Vider le panier
        panierService.viderPanier();

        // Ajouter notification
        clientService.notifierNouvelleCommande(client, savedCommande);

        return savedCommande;
    }

    public List<Commande> findForAdmin(String statutFiltre, String recherche) {
        List<Commande> base;
        if (statutFiltre != null && !statutFiltre.isBlank()) {
            base = commandeRepository.findByStatutOrderByDateCommandeDesc(statutFiltre);
        } else {
            base = commandeRepository.findAllByOrderByDateCommandeDesc();
        }
        if (recherche == null || recherche.isBlank()) {
            return base;
        }
        String q = recherche.trim();
        String qLower = q.toLowerCase();
        return base.stream().filter(c -> {
            Client cl = c.getClient();
            if (cl == null) {
                return false;
            }
            if (String.valueOf(c.getId()).contains(q)) {
                return true;
            }
            if (cl.getNom() != null && cl.getNom().toLowerCase().contains(qLower)) {
                return true;
            }
            return cl.getTelephone() != null && cl.getTelephone().contains(q);
        }).collect(Collectors.toList());
    }

    @Transactional
    public void validerPaiementAdmin(Long commandeId) {
        Commande commande = commandeRepository.findById(commandeId).orElse(null);
        if (commande == null) {
            return;
        }
        Payment payment = paymentRepository.findByCommande_Id(commandeId).orElse(null);
        if (payment == null) {
            payment = new Payment();
            payment.setCommande(commande);
            payment.setModePaiement(commande.getModePaiement());
            payment.setReference("REF-" + commande.getId());
        }
        if ("PAYE".equals(payment.getStatut())) {
            return;
        }
        payment.setStatut("PAYE");
        payment.setDatePaiement(LocalDateTime.now());
        paymentRepository.save(payment);

        String titre = "Paiement validé";
        String message = "Votre paiement pour la commande n°" + commande.getId()
                + " (" + commande.getTotal() + " Ar) a été validé par l'administrateur.";
        clientService.ajouterNotification(commande.getClient(), titre, message);
    }

    @Transactional
    public void marquerFactureEnvoyee(Long commandeId) {
        Commande commande = commandeRepository.findById(commandeId).orElse(null);
        if (commande == null) {
            return;
        }
        commande.setFactureEnvoyee(true);
        commandeRepository.save(commande);
    }

    public Commande findById(Long id) {
        return commandeRepository.findById(id).orElse(null);
    }

    public List<Commande> findAll() {
        return commandeRepository.findAll();
    }

    public List<Commande> findCommandesDuJour() {
        return commandeRepository.findCommandesDuJour();
    }

    public Double getChiffreAffairesJour() {
        return commandeRepository.getChiffreAffairesJour();
    }

    public Double getChiffreAffairesMensuel(int mois, int annee) {
        return commandeRepository.getChiffreAffairesMensuel(mois, annee);
    }

    // Rechercher les commandes par téléphone client
    public List<Commande> findByTelephone(String telephone) {
        Client client = clientRepository.findByTelephone(telephone).orElse(null);
        if (client != null) {
            return commandeRepository.findByClientOrderByDateCommandeDesc(client);
        }
        return new ArrayList<>();
    }

    @Transactional
    public Commande changerStatut(Long commandeId, String nouveauStatut) {
        Commande commande = commandeRepository.findById(commandeId).orElse(null);
        if (commande != null) {
            String ancienStatut = commande.getStatut();
            commande.setStatut(nouveauStatut);
            Commande saved = commandeRepository.save(commande);
            Client dest = commande.getClient();

            if (!nouveauStatut.equals(ancienStatut)) {
                if (nouveauStatut.equals("CONFIRMEE")) {
                    clientService.ajouterNotification(dest, "Commande confirmée",
                            "Votre commande N°" + commande.getId() + " a été confirmée par la poissonnerie.");
                } else if (nouveauStatut.equals("PREPAREE")) {
                    clientService.ajouterNotification(dest, "Commande en préparation",
                            "Votre commande N°" + commande.getId() + " est en cours de préparation.");
                } else if (nouveauStatut.equals("ANNULEE")) {
                    clientService.ajouterNotification(dest, "Commande annulée",
                            "Votre commande N°" + commande.getId() + " a été annulée. Contactez-nous pour plus d'informations.");
                }
            }

            if (nouveauStatut.equals("PRETE") && !ancienStatut.equals("PRETE")) {
                clientService.notifierCommandePrete(dest, commande);
            }

            // Envoyer notification si commande devient LIVREE
            if (nouveauStatut.equals("LIVREE") && !ancienStatut.equals("LIVREE")) {
                String titre = "📦 Commande livrée";
                String message = "Votre commande N°" + commande.getId() + " a été livrée. Merci !";
                clientService.ajouterNotification(dest, titre, message);
            }

            return saved;
        }
        return null;
    }

    @Transactional
    public void annulerCommande(Long commandeId) {
        Commande commande = commandeRepository.findById(commandeId).orElse(null);
        if (commande != null && !commande.getStatut().equals("LIVREE")) {
            commande.setStatut("ANNULEE");
            commandeRepository.save(commande);
        }
    }
}