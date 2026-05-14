package com.poissonnerie.controller;

import com.poissonnerie.repository.ProduitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@Controller
public class CatalogueController {

    @Autowired
    private ProduitRepository produitRepository;

    @GetMapping("/catalogue")
    public String catalogue(
            @RequestParam(required = false) String recherche,
            @RequestParam(required = false) String categorie,
            Model model) {

        if (recherche != null && !recherche.isEmpty()) {
            model.addAttribute("produits", produitRepository.rechercherParNom(recherche));
            model.addAttribute("recherche", recherche);
        } else if (categorie != null && !categorie.isEmpty()) {
            model.addAttribute("produits", produitRepository.findByCategorieAndDisponibleTrue(categorie));
            model.addAttribute("categorieChoisie", categorie);
        } else {
            model.addAttribute("produits", produitRepository.findByDisponibleTrue());
        }

        return "catalogue";
    }
}