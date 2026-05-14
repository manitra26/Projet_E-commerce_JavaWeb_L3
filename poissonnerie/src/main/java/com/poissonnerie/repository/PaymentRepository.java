package com.poissonnerie.repository;

import com.poissonnerie.model.Payment;
import com.poissonnerie.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByCommande_Id(Long commandeId);

    List<Payment> findByCommandeClientOrderByDatePaiementDesc(Client client);

    List<Payment> findByCommande_Client_IdOrderByDatePaiementDesc(Long clientId);

    List<Payment> findByCommandeClientAndStatut(Client client, String statut);
}