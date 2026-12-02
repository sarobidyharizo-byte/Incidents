package com.example.incident.Repository;

import com.example.incident.Model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, String> {

    List<Notification> findByDestinataireMatriculeOrderByDateEnvoiDesc(String matricule);

    List<Notification> findByDestinataireMatriculeAndLue(String matricule, String lue);

    Long countByDestinataireMatriculeAndLue(String matricule, String lue);

    List<Notification> findByIncidentIdIncident(String idIncident);

    @Query(value = "SELECT SEQ_NOTIFICATION.NEXTVAL FROM DUAL", nativeQuery = true)
    Long getNextSequenceValue();
}
