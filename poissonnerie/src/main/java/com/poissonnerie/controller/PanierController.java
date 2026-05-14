package com.poissonnerie.controller;

import com.poissonnerie.service.PanierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@Controller
@RequestMapping("/panier")
public class PanierController {

    @Autowired
    private PanierService panierService;

    // Afficher le panier
    @GetMapping
    public String voirPanier(Model model) {
        model.addAttribute("panier", panierService.getPanier());
        model.addAttribute("total", panierService.getTotal());
        model.addAttribute("nombreArticles", panierService.getNombreArticles());
        return "panier/panier";
    }

    // Ajouter au panier (depuis catalogue)
    @PostMapping("/ajouter")
    public String ajouter(
            @RequestParam Long produitId,
            @RequestParam BigDecimal quantite,
            Model model) {

        String resultat = panierService.ajouterAuPanier(produitId, quantite);

        if (!resultat.equals("success")) {
            model.addAttribute("erreur", resultat);
            return "redirect:/catalogue?erreur=" + resultat;
        }

        return "redirect:/panier";
    }

    // Modifier quantité (depuis panier)
    @PostMapping("/modifier")
    public String modifier(
            @RequestParam Long produitId,
            @RequestParam BigDecimal quantite,
            Model model) {

        String resultat = panierService.modifierQuantite(produitId, quantite);

        if (!resultat.equals("success")) {
            model.addAttribute("erreur", resultat);
        }

        return "redirect:/panier";
    }

    // Supprimer un article
    @GetMapping("/supprimer/{produitId}")
    public String supprimer(@PathVariable Long produitId) {
        panierService.supprimerDuPanier(produitId);
        return "redirect:/panier";
    }

    // Vider le panier
    @GetMapping("/vider")
    public String vider() {
        panierService.viderPanier();
        return "redirect:/panier";
    }

    // Afficher le nombre d'articles (pour badge)
    @GetMapping("/compteur")
    @ResponseBody
    public int getNombreArticles() {
        return panierService.getNombreArticles();
    }
}