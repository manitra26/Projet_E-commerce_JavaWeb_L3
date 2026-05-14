package com.poissonnerie.controller.client;

import com.poissonnerie.model.Client;
import com.poissonnerie.model.Commande;
import com.poissonnerie.service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;

@Controller
@RequestMapping("/clients")
public class ClientDashboardController {

    @Autowired
    private ClientService clientService;

    private Client getClient(Authentication authentication) {
        return clientService.findByEmail(authentication.getName()).orElse(null);
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        Client client = getClient(authentication);
        if (client == null) {
            return "redirect:/login";
        }

        List<Commande> dernieresCommandes = clientService.getCommandesClient(client);
        if (dernieresCommandes.size() > 5) {
            dernieresCommandes = dernieresCommandes.subList(0, 5);
        }

        long nbNotifications = clientService.getNbNotificationsNonLues(client);
        double totalDepense = clientService.getCommandesClient(client).stream()
                .mapToDouble(c -> c.getTotal().doubleValue())
                .sum();

        model.addAttribute("client", client);
        model.addAttribute("dernieresCommandes", dernieresCommandes);
        model.addAttribute("nbNotifications", nbNotifications);
        model.addAttribute("totalDepense", totalDepense);
        model.addAttribute("nbCommandes", clientService.getCommandesClient(client).size());

        return "clients/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        Client client = getClient(authentication);
        if (client == null) {
            return "redirect:/login";
        }

        model.addAttribute("client", client);
        model.addAttribute("nbNotifications", clientService.getNbNotificationsNonLues(client));
        return "clients/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String nom, @RequestParam String adresse, Authentication authentication) {
        Client client = getClient(authentication);
        if (client != null) {
            clientService.updateProfil(client.getId(), nom, adresse);
        }
        return "redirect:/clients/profile?success=true";
    }

    @GetMapping("/notifications")
    public String notifications(Authentication authentication, Model model) {
        Client client = getClient(authentication);
        if (client == null) {
            return "redirect:/login";
        }
        model.addAttribute("client", client);
        model.addAttribute("notifications", clientService.getNotifications(client));
        model.addAttribute("nbNotifications", clientService.getNbNotificationsNonLues(client));
        return "clients/notifications";
    }

    @GetMapping("/notifications/marquer-lues")
    public String marquerLues(Authentication authentication) {
        Client client = getClient(authentication);
        if (client != null) {
            clientService.marquerNotificationsLues(client);
        }
        return "redirect:/clients/notifications";
    }

    @GetMapping("/paiements")
    public String paiements(Authentication authentication, Model model) {
        Client client = getClient(authentication);
        if (client == null) {
            return "redirect:/login";
        }
        model.addAttribute("client", client);
        model.addAttribute("paiements", clientService.getPaiementsClient(client));
        model.addAttribute("nbNotifications", clientService.getNbNotificationsNonLues(client));
        return "clients/paiements";
    }

    @GetMapping("/factures")
    public String factures(Authentication authentication, Model model) {
        Client client = getClient(authentication);
        if (client == null) {
            return "redirect:/login";
        }
        model.addAttribute("client", client);
        model.addAttribute("commandes", clientService.getCommandesClient(client));
        model.addAttribute("nbNotifications", clientService.getNbNotificationsNonLues(client));
        return "clients/factures";
    }
}