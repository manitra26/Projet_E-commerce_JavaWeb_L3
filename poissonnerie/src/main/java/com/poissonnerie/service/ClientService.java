package com.poissonnerie.service;

import com.poissonnerie.model.Client;
import com.poissonnerie.model.Commande;
import com.poissonnerie.model.Notification;
import com.poissonnerie.model.Payment;
import com.poissonnerie.model.Role;
import com.poissonnerie.repository.ClientRepository;
import com.poissonnerie.repository.CommandeRepository;
import com.poissonnerie.repository.NotificationRepository;
import com.poissonnerie.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ClientService {

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private CommandeRepository commandeRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    public Optional<Client> findByEmail(String email) {
        return clientRepository.findByEmail(email);
    }

    public List<Client> getClientsByRole(Role role) {
        return clientRepository.findByRole(role);
    }

    // Mettre à jour profil
    public Client updateProfil(Long clientId, String nom, String adresse) {
        Optional<Client> clientOpt = clientRepository.findById(clientId);
        if (clientOpt.isPresent()) {
            Client client = clientOpt.get();
            client.setNom(nom);
            client.setAdresse(adresse);
            return clientRepository.save(client);
        }
        return null;
    }

    // Commandes du client
    public List<Commande> getCommandesClient(Client client) {
        return commandeRepository.findByClientOrderByDateCommandeDesc(client);
    }

    // Notifications du client
    public List<Notification> getNotifications(Client client) {
        return notificationRepository.findByClientOrderByDateCreationDesc(client);
    }

    // Nombre de notifications non lues
    public long getNbNotificationsNonLues(Client client) {
        return notificationRepository.countByClientAndLuFalse(client);
    }

    // Marquer notifications comme lues
    @Transactional
    public void marquerNotificationsLues(Client client) {
        notificationRepository.marquerToutesCommeLues(client.getId());
    }

    // Paiements du client
    public List<Payment> getPaiementsClient(Client client) {
        return paymentRepository.findByCommande_Client_IdOrderByDatePaiementDesc(client.getId());
    }

    // Ajouter notification
    public void ajouterNotification(Client client, String titre, String message) {
        Notification notification = new Notification(client, titre, message);
        notificationRepository.save(notification);
    }

    // Ajouter une notification après commande
    public void notifierNouvelleCommande(Client client, Commande commande) {
        String titre = "✅ Commande confirmée";
        String message = "Votre commande N°" + commande.getId() + " a été confirmée. Total: " + commande.getTotal() + " Ar";
        ajouterNotification(client, titre, message);
    }

    public void notifierCommandePrete(Client client, Commande commande) {
        String titre = "🍽️ Commande prête";
        String message = "Votre commande N°" + commande.getId() + " est prête à être retirée !";
        ajouterNotification(client, titre, message);
    }
}