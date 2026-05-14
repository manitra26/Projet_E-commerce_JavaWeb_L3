package com.poissonnerie.controller;

import com.poissonnerie.model.Role;
import com.poissonnerie.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/clients")
public class ClientController {

    @Autowired
    private ClientRepository clientRepository;

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("clients", clientRepository.findByRole(Role.CLIENT));
        return "admin/clients";
    }

    @GetMapping("/supprimer/{id}")
    public String supprimer(@PathVariable Long id) {
        clientRepository.deleteById(id);
        return "redirect:/admin/clients";
    }
}