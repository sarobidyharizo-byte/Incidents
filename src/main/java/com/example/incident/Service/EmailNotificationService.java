package com.example.incident.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;

import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Optional;


@org.springframework.stereotype.Service
public class EmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    private final JavaMailSender mailSender; 
    private final AnnuaireService annuaireService;
    private final boolean dryRun;
    private final String expediteur;
    private final String nomExpediteur;
    private final String destinataireTest;

    public EmailNotificationService(ObjectProvider<JavaMailSender> mailSender,
                                    AnnuaireService annuaireService,
                                    @Value("${app.notif-mail.dry-run:true}") boolean dryRun,
                                    @Value("${spring.mail.username:no-reply@cnaps.mg}") String expediteur,
                                    @Value("${app.notif-mail.from-name:Gestion des incidents}") String nomExpediteur,
                                    @Value("${app.notif-mail.destinataire-test:}") String destinataireTest) {
        this.mailSender = mailSender.getIfAvailable();
        this.annuaireService = annuaireService;
        this.dryRun = dryRun;
        this.expediteur = expediteur;
        this.nomExpediteur = nomExpediteur;
        this.destinataireTest = destinataireTest == null ? "" : destinataireTest.trim();
    }

    @Async
    public void notifierAgent(String matricule, String sujet, String contenu) {
        if (matricule == null || matricule.isBlank()) {
            return;
        }
        String mat = matricule.trim();
        try {
            if (mailSender == null) {
                log.info("Notif mail non configuree (spring.mail.host vide) : '{}' non envoye a {}.", sujet, mat);
                return;
            }

            Optional<String> mail = annuaireService.trouverMail(mat);
            boolean redirige = !destinataireTest.isEmpty();
            if (!mail.isPresent() && !redirige) {
                log.warn("Notif mail : aucune adresse dans l'annuaire pour le matricule {} - '{}' non envoye.",
                        mat, sujet);
                return;
            }

            String adresseReelle = mail.orElse("aucune adresse annuaire pour " + mat);
            String destinataire = redirige ? destinataireTest : adresseReelle;
            String objet = redirige ? "[TEST -> " + adresseReelle + "] " + sujet : sujet;
            String corps = corps(contenu);

            if (dryRun) {
                log.info("SIMULATION notif mail (app.notif-mail.dry-run=true) - AUCUN envoi.\n"
                        + "  Matricule : {}\n  A : {}\n  Objet : {}\n  Corps :\n{}", mat, destinataire, objet, corps);
                return;
            }

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(new InternetAddress(expediteur, nomExpediteur, "UTF-8"));
            helper.setTo(destinataire);
            helper.setSubject(objet);
            helper.setText(corps, false);
            mailSender.send(message);

            log.info("Notif mail '{}' envoyee a {} (matricule {}).", sujet, destinataire, mat);
        } catch (Exception e) {
            log.warn("Echec notif mail pour {} (ignore) : {}", mat, e.getMessage());
        }
    }

    private String corps(String contenu) {
        return "Bonjour,\n\n"
                + contenu
                + "\n\nCordialement,\nApplication de gestion des incidents\n\n"
                + "Note : Ceci est un email automatique, merci de ne pas y répondre.";
    }
}