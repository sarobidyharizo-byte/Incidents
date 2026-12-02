package com.example.incident.Service;

import com.example.incident.DTO.NotificationLucyRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;


@org.springframework.stereotype.Service
public class NotificationLucyService {

    private static final Logger log = LoggerFactory.getLogger(NotificationLucyService.class);

    private final RestTemplate restTemplate;
    private final boolean actif;
    private final boolean dryRun;

    public NotificationLucyService(@Value("${grhApi:}") String grhApi,
                                   @Value("${MSGKeyNotif:N0T!F}") String msgKeyNotif,
                                   @Value("${app.notif-lucy.dry-run:true}") boolean dryRun) {
        this.actif = grhApi != null && !grhApi.isBlank();
        this.dryRun = dryRun;
        this.restTemplate = actif
                ? new RestTemplateBuilder()
                        .rootUri(grhApi)
                        .defaultHeader("MSGKeyNotif", msgKeyNotif)
                        .setConnectTimeout(Duration.ofSeconds(3))
                        .setReadTimeout(Duration.ofSeconds(5))
                        .build()
                : null;
    }

    public boolean notifierAgent(String matricule, String titre, String contenu) {
        if (matricule == null || matricule.isBlank()) {
            return false;
        }
        String mat = matricule.trim();
        try {
            if (!actif) {
                log.info("Notif Lucy non configuree (grhApi vide) : '{}' non envoyee a {}.", titre, mat);
                return false;
            }
            if (dryRun) {
                log.info("SIMULATION notif Lucy (app.notif-lucy.dry-run=true) - AUCUN envoi.\n"
                        + "  Destinataire : {}\n  Titre : {}\n  Contenu : {}", mat, titre, contenu);
                return false;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            NotificationLucyRequest body = new NotificationLucyRequest(titre, contenu, new String[]{mat});

            restTemplate.postForObject("/msg/send-notification", new HttpEntity<>(body, headers), String.class);

            log.info("Notif Lucy '{}' envoyee a {}.", titre, mat);
            return true;
        } catch (Exception e) {
            log.warn("Echec notif Lucy pour {} (ignore) : {}", mat, e.getMessage());
            return false;
        }
    }
}