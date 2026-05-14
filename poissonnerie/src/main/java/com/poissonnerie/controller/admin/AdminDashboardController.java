package com.poissonnerie.controller.admin;

import com.poissonnerie.dto.StatistiqueDTO;
import com.poissonnerie.model.Commande;
import com.poissonnerie.repository.CommandeRepository;
import com.poissonnerie.service.CommandeService;
import com.poissonnerie.service.StatistiqueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {
    @Autowired
    private StatistiqueService statistiqueService;

    @Autowired
    private CommandeService commandeService;

    @Autowired
    private CommandeRepository commandeRepository;

    // Dashboard principal
    @GetMapping
    public String dashboard(Model model) {
        StatistiqueDTO stats = statistiqueService.getStatistiques();
        model.addAttribute("stats", stats);

        // Dernières commandes
        List<Commande> dernieresCommandes = commandeRepository.findTop10ByOrderByDateCommandeDesc();
        model.addAttribute("dernieresCommandes", dernieresCommandes);

        // Commandes en attente (paiement / traitement)
        List<Commande> commandesEnAttente = commandeRepository.findByStatut("EN_ATTENTE");
        model.addAttribute("commandesEnAttente", commandesEnAttente);

        return "admin/dashboard";
    }

    // Page des commandes
    @GetMapping("/commandes")
    public String commandes(
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String q,
            Model model) {
        List<Commande> commandes = commandeService.findForAdmin(statut, q);
        model.addAttribute("commandes", commandes);
        model.addAttribute("statutFiltre", statut != null ? statut : "");
        model.addAttribute("recherche", q != null ? q : "");
        model.addAttribute("nbCommandes", commandes.size());
        model.addAttribute("statuts", List.of("EN_ATTENTE", "CONFIRMEE", "PREPAREE", "PRETE", "LIVREE", "ANNULEE"));
        return "admin/commandes";
    }

    @PostMapping("/commande/{id}/paiement/valider")
    public String validerPaiement(@PathVariable Long id) {
        commandeService.validerPaiementAdmin(id);
        return "redirect:/admin/commandes";
    }

    @PostMapping("/commande/{id}/facture-envoyee")
    public String factureEnvoyee(@PathVariable Long id) {
        commandeService.marquerFactureEnvoyee(id);
        return "redirect:/admin/commandes";
    }

    // Détail d'une commande
    @GetMapping("/commande/{id}")
    public String detailCommande(@PathVariable Long id, Model model) {
        Commande commande = commandeService.findById(id);
        model.addAttribute("commande", commande);
        return "admin/commande-detail";
    }

    // Changer le statut d'une commande
    @PostMapping("/commande/{id}/statut")
    public String changerStatut(
            @PathVariable Long id,
            @RequestParam String statut,
            @RequestParam(required = false) String source) {
        commandeService.changerStatut(id, statut);
        if ("dashboard".equals(source)) {
            return "redirect:/admin";
        }
        return "redirect:/admin/commande/" + id;
    }

    // Page des statistiques détaillées
    @GetMapping("/statistiques")
    public String statistiques(Model model) {
        StatistiqueDTO stats = statistiqueService.getStatistiques();
        model.addAttribute("stats", stats);
        return "admin/statistiques";
    }
}