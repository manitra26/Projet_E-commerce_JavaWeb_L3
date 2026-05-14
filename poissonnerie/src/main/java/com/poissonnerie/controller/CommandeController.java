package com.poissonnerie.controller;

import com.poissonnerie.model.Client;
import com.poissonnerie.model.Commande;
import com.poissonnerie.service.ClientService;
import com.poissonnerie.service.CommandeService;
import com.poissonnerie.service.PanierService;
import com.poissonnerie.utils.PdfGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/commande")
public class CommandeController {

    @Autowired
    private PanierService panierService;

    @Autowired
    private CommandeService commandeService;

    @Autowired
    private PdfGenerator pdfGenerator;

    @Autowired
    private ClientService clientService;

    private static boolean estClientConnecte(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_CLIENT"::equals);
    }

    // Formulaire de validation de commande
    @GetMapping("/valider")
    public String formulaireCommande(Model model, Authentication authentication) {
        if (panierService.isEmpty()) {
            return "redirect:/panier";
        }
        model.addAttribute("total", panierService.getTotal());
        if (estClientConnecte(authentication)) {
            clientService.findByEmail(authentication.getName())
                    .ifPresent(c -> model.addAttribute("clientConnecte", c));
        }
        return "commande/validation";
    }

    // Traitement de la commande
    @PostMapping("/valider")
    public String validerCommande(
            @RequestParam String telephone,
            @RequestParam String nomClient,
            @RequestParam(required = false) String adresse,
            @RequestParam String modePaiement,
            @RequestParam String modeLivraison,
            @RequestParam(required = false) String adresseLivraison,
            @RequestParam(required = false) String notesClient,
            RedirectAttributes redirectAttributes,
            Authentication authentication) {

        try {
            Client clientSession = null;
            if (estClientConnecte(authentication)) {
                clientSession = clientService.findByEmail(authentication.getName()).orElse(null);
            }
            Commande commande = commandeService.validerCommande(
                    telephone, nomClient, adresse, modePaiement, modeLivraison, adresseLivraison, notesClient,
                    clientSession
            );
            redirectAttributes.addFlashAttribute("commandeId", commande.getId());
            return "redirect:/commande/confirmation";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/commande/valider";
        }
    }

    // Page de confirmation
    @GetMapping("/confirmation")
    public String confirmation(Model model) {
        Object cid = model.asMap().get("commandeId");
        if (cid != null) {
            long id = cid instanceof Number ? ((Number) cid).longValue() : Long.parseLong(cid.toString());
            Commande commande = commandeService.findById(id);
            if (commande != null) {
                model.addAttribute("commande", commande);
            }
        }
        return "commande/confirmation";
    }

    // Historique des commandes d'un client
    @GetMapping("/historique/{telephone}")
    public String historique(@PathVariable String telephone, Model model) {
        model.addAttribute("commandes", commandeService.findByTelephone(telephone));
        return "commande/historique";
    }

    // Télécharger la facture PDF
    @GetMapping("/facture/{commandeId}")
    public void telechargerFacture(@PathVariable Long commandeId, HttpServletResponse response,
                                   Authentication authentication) {
        try {
            Commande commande = commandeService.findById(commandeId);
            if (commande == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (estClientConnecte(authentication)) {
                boolean proprietaire = clientService.findByEmail(authentication.getName())
                        .map(c -> c.getId().equals(commande.getClient().getId()))
                        .orElse(false);
                if (!proprietaire) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
            }

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=facture_" + commandeId + ".pdf");

            pdfGenerator.genererFacture(commande, response);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}