package com.poissonnerie.repository;

import com.poissonnerie.model.Notification;
import com.poissonnerie.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByClientOrderByDateCreationDesc(Client client);

    long countByClientAndLuFalse(Client client);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Notification n SET n.lu = true WHERE n.client.id = :clientId")
    void marquerToutesCommeLues(Long clientId);
}