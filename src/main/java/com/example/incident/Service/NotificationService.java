package com.example.incident.Service;

import com.example.incident.Model.Notification;
import com.example.incident.Model.Incident;
import com.example.incident.Repository.NotificationRepository;
import com.example.incident.Repository.IncidentRepository;
import com.example.incident.Exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Date;
import java.util.List;

/**
 * Étape 10 – Notification sur événements importants.
 */
@org.springframework.stereotype.Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private IncidentRepository incidentRepository;


    @Autowired
    private NotificationLucyService notificationLucyService;

   
    @Autowired
    private EmailNotificationService emailNotificationService;


    public Notification creerNotification(String idIncident, String destinataireMatricule,
                                           String evenement, String message) {
        return creerNotification(idIncident, destinataireMatricule, evenement, message, "LUCY");
    }

    public Notification creerNotification(String idIncident, String destinataireMatricule,
                                           String evenement, String message, String canal) {
        Incident incident = incidentRepository.findById(idIncident)
                .orElseThrow(() -> new ResourceNotFoundException("Incident", idIncident));

        Long seq = notificationRepository.getNextSequenceValue();

        Notification notif = new Notification();
        notif.setIdNotification("NOTIFICATION_" + String.format("%06d", seq));
        notif.setIncident(incident);
        notif.setDestinataireMatricule(destinataireMatricule);
        notif.setEvenement(evenement);
        notif.setMessage(message);
        notif.setCanal(canal);
        notif.setDateEnvoi(new Date());
        notif.setLue("N");

        Notification saved = notificationRepository.save(notif);

        String titre = titreEvenement(evenement);

       
        if (!"MAIL".equals(canal)) {
            String contenuLucy = contenuLucy(message);
            apresCommit(() -> notificationLucyService.notifierAgent(destinataireMatricule, titre, contenuLucy));
        }

   
        apresCommit(() -> emailNotificationService.notifierAgent(destinataireMatricule, "[Incident] " + titre, message));

        return saved;
    }

    public List<Notification> findByDestinataire(String matricule) {
        return notificationRepository.findByDestinataireMatriculeOrderByDateEnvoiDesc(matricule);
    }

    public List<Notification> findNonLues(String matricule) {
        return notificationRepository.findByDestinataireMatriculeAndLue(matricule, "N");
    }

    public Long countNonLues(String matricule) {
        return notificationRepository.countByDestinataireMatriculeAndLue(matricule, "N");
    }

    public List<Notification> findByIncident(String idIncident) {
        return notificationRepository.findByIncidentIdIncident(idIncident);
    }

    public Notification marquerCommeLue(String idNotification) {
        Notification notif = notificationRepository.findById(idNotification)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", idNotification));
        notif.setLue("O");
        return notificationRepository.save(notif);
    }

    private void apresCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    executerSansErreur(action);
                }
            });
        } else {
            executerSansErreur(action);
        }
    }

    private void executerSansErreur(Runnable action) {
        try {
            action.run();
        } catch (Exception e) {
            log.warn("Envoi de notification ignore : {}", e.getMessage());
        }
    }

    private String titreEvenement(String evenement) {
        if (evenement == null) {
            return "Gestion des incidents";
        }
        switch (evenement) {
            case "DECLARATION": return "Nouvel incident déclaré";
            case "AFFECTATION": return "Incident affecté";
            case "RESOLUTION":  return "Incident résolu";
            case "CLOTURE":     return "Incident clôturé";
            case "COMMENTAIRE": return "Nouveau commentaire";
            case "REOUVERTURE": return "Incident réouvert";
            default:            return "Gestion des incidents";
        }
    }

    private String contenuLucy(String message) {
        return message == null ? "" : message.replace("<", "&lt;").replace(">", "&gt;");
    }
}