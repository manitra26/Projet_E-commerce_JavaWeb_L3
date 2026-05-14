package com.poissonnerie.controller;

import com.poissonnerie.model.Client;
import com.poissonnerie.model.Role;
import com.poissonnerie.repository.ClientRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class RegisterController {

    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterController(ClientRepository clientRepository, PasswordEncoder passwordEncoder) {
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String nom,
            @RequestParam String telephone,
            @RequestParam String email,
            @RequestParam String motDePasse,
            @RequestParam(required = false) String adresse,
            Model model) {
        String emailNormalise = email.trim().toLowerCase();
        String telephoneNormalise = telephone.trim();

        if (clientRepository.existsByEmail(emailNormalise)) {
            model.addAttribute("error", "Cet email existe deja.");
            return "register";
        }
        Optional<Client> existantTel = clientRepository.findByTelephone(telephoneNormalise);
        if (existantTel.isPresent()) {
            Client existant = existantTel.get();
            String em = existant.getEmail();
            boolean compteInvite = em != null && em.startsWith("guest.") && em.endsWith("@checkout.poissonnerie");
            if (compteInvite) {
                existant.setNom(nom);
                existant.setEmail(emailNormalise);
                existant.setMotDePasse(passwordEncoder.encode(motDePasse));
                if (adresse != null && !adresse.isBlank()) {
                    existant.setAdresse(adresse);
                }
                try {
                    clientRepository.save(existant);
                } catch (DataIntegrityViolationException ex) {
                    model.addAttribute("error", "Email ou numero de telephone deja utilise.");
                    return "register";
                }
                return "redirect:/login?registered=true";
            }
            model.addAttribute("error", "Ce numero de telephone existe deja.");
            return "register";
        }

        Client client = new Client();
        client.setNom(nom);
        client.setTelephone(telephoneNormalise);
        client.setEmail(emailNormalise);
        client.setMotDePasse(passwordEncoder.encode(motDePasse));
        client.setRole(Role.CLIENT);
        client.setAdresse(adresse);
        try {
            clientRepository.save(client);
        } catch (DataIntegrityViolationException ex) {
            model.addAttribute("error", "Email ou numero de telephone deja utilise.");
            return "register";
        }

        return "redirect:/login?registered=true";
    }
}
