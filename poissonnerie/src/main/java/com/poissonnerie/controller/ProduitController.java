package com.poissonnerie.controller;

import com.poissonnerie.model.Produit;
import com.poissonnerie.repository.ProduitRepository;
import com.poissonnerie.service.ProduitImageStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/produits")
public class ProduitController {

    private static final String PLACEHOLDER_IMAGE = "/images/placeholder-produit.svg";

    @Autowired
    private ProduitRepository produitRepository;

    @Autowired
    private ProduitImageStorageService imageStorageService;

    @GetMapping
    public String liste(
            @RequestParam(required = false) String recherche,
            @RequestParam(required = false) String categorie,
            Model model) {

        List<Produit> produits;

        if (recherche != null && !recherche.isEmpty()) {
            produits = produitRepository.rechercherParNom(recherche);
            model.addAttribute("recherche", recherche);
        } else if (categorie != null && !categorie.isEmpty()) {
            produits = produitRepository.findByCategorieAndDisponibleTrue(categorie);
            model.addAttribute("categorieChoisie", categorie);
        } else {
            produits = produitRepository.findByDisponibleTrue();
        }

        model.addAttribute("produits", produits);
        model.addAttribute("categories", List.of("FRAIS", "FUME", "FRUIT_MER"));
        return "produits/liste";
    }

    @GetMapping("/ajouter")
    public String ajouter(Model model) {
        model.addAttribute("produit", new Produit());
        return "produits/formulaire";
    }

    @GetMapping("/modifier/{id}")
    public String modifier(@PathVariable Long id, Model model) {
        Produit produit = produitRepository.findById(id).orElse(null);
        model.addAttribute("produit", produit != null ? produit : new Produit());
        return "produits/formulaire";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(
            @ModelAttribute Produit produit,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam(value = "imageUrlExterne", required = false) String imageUrlExterne ) throws IOException {

        Produit existant = null;
        if (produit.getId() != null) {
            existant = produitRepository.findById(produit.getId()).orElse(null);
        }

        String nouvelleImage = imageStorageService.store(imageFile);
        if (StringUtils.hasText(nouvelleImage)) {
            produit.setImageUrl(nouvelleImage);
        } else if (StringUtils.hasText(imageUrlExterne)) {
            produit.setImageUrl(imageUrlExterne.trim());
        } else if (existant != null && StringUtils.hasText(existant.getImageUrl())) {
            produit.setImageUrl(existant.getImageUrl());
        } else if (!StringUtils.hasText(produit.getImageUrl())) {
            produit.setImageUrl(PLACEHOLDER_IMAGE);
        }

        produitRepository.save(produit);
        return "redirect:/produits";
    }

    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id) {
        Produit produit = produitRepository.findById(id).orElse(null);
        if (produit != null) {
            produit.setDisponible(false);
            produitRepository.save(produit);
        }
        return "redirect:/produits";
    }
}
