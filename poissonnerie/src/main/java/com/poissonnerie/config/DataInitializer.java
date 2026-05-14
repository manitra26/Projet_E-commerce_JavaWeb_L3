package com.poissonnerie.config;

import com.poissonnerie.model.Client;
import com.poissonnerie.model.Role;
import com.poissonnerie.repository.ClientRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initializeUsers(ClientRepository clientRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!clientRepository.existsByEmail("admin@gmail.com")) {
                Client admin = new Client();
                admin.setNom("Administrateur");
                admin.setTelephone("0340000000");
                admin.setEmail("admin@gmail.com");
                admin.setMotDePasse(passwordEncoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                admin.setAdresse("Fianarantsoa");
                clientRepository.save(admin);
            }

            if (!clientRepository.existsByEmail("manitra@gmail.com")) {
                Client client = new Client();
                client.setNom("Manitra");
                client.setTelephone("0341111111");
                client.setEmail("manitra@gmail.com");
                client.setMotDePasse(passwordEncoder.encode("manitra123"));
                client.setRole(Role.CLIENT);
                client.setAdresse("Fianarantsoa");
                clientRepository.save(client);
            }
        };
    }
}
