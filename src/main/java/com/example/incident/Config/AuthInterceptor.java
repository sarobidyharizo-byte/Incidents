package com.example.incident.Config;

import com.example.incident.Exception.AccesNonAutoriseException;
import com.example.incident.Model.ProfilAgent;
import com.example.incident.Repository.ProfilAgentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuthInterceptor.class);

    private final boolean actif;
    private final boolean connexionSimple;
    private final TokenReader tokenReader;
    private final ProfilAgentRepository profilAgentRepository;

    public AuthInterceptor(@Value("${app.security.enabled:false}") boolean actif,
                           @Value("${app.login-simple.enabled:false}") boolean connexionSimple,
                           TokenReader tokenReader,
                           ProfilAgentRepository profilAgentRepository) {
        this.actif = actif;
        this.connexionSimple = connexionSimple;
        this.tokenReader = tokenReader;
        this.profilAgentRepository = profilAgentRepository;
    }

    @PostConstruct
    void signalerEtat() {
        if (actif && connexionSimple) {
            log.warn("MODE DEMO : identite lue dans l'en-tete 'utilisateur', NON AUTHENTIFIEE. "
                    + "A ne jamais activer en production (app.login-simple.enabled).");
        } else if (actif) {
            log.warn("Securite API ACTIVE (niveau 1) : token lu et expiration controlee, "
                    + "mais SIGNATURE NON VERIFIEE.");
        } else {
            log.info("Securite API desactivee (app.security.enabled=false).");
        }
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Les requêtes préliminaires CORS (OPTIONS) n'ont jamais de token : on les laisse passer
        if (!actif || CorsUtils.isPreFlightRequest(request)) {
            return true;
        }

        String chemin = request.getRequestURI();

        
        if (connexionSimple && "GET".equals(request.getMethod()) && chemin.startsWith("/api/profils/")) {
            return true;
        }

        String matricule = identifier(request);

        ProfilAgent profil = profilAgentRepository.findById(matricule).orElse(null);
        if (profil == null || !"O".equals(profil.getActif())) {
            throw new AccesNonAutoriseException("Aucun profil actif pour le matricule " + matricule + ".");
        }

        // Règle 1 : l'acteur annoncé dans l'URL doit être l'utilisateur connecté
        if (chemin.startsWith("/api/incidents") || chemin.startsWith("/api/connaissances")) {
            for (String nom : new String[]{"matricule", "auteurMatricule"}) {
                String valeur = request.getParameter(nom);
                if (valeur != null && !valeur.trim().equals(matricule)) {
                    throw new AccesNonAutoriseException(
                            "Le matricule fourni ne correspond pas à l'utilisateur connecté.");
                }
            }
        }

        
        if (chemin.startsWith("/api/notifications/par-destinataire/")
                || chemin.startsWith("/api/notifications/non-lues/")) {
            String[] segments = chemin.split("/");
            if (segments.length > 4
                    && !URLDecoder.decode(segments[4], StandardCharsets.UTF_8).equals(matricule)) {
                throw new AccesNonAutoriseException("Vous ne pouvez consulter que vos propres notifications.");
            }
        }

        
        boolean ecriture = !"GET".equals(request.getMethod()) && !"HEAD".equals(request.getMethod());
        if (ecriture
                && (chemin.startsWith("/api/profils") || chemin.startsWith("/api/responsables"))
                && !"R".equals(profil.getProfil())) {
            throw new AccesNonAutoriseException("Action réservée aux responsables (profil R).");
        }

        request.setAttribute("matriculeConnecte", matricule);
        request.setAttribute("profilConnecte", profil.getProfil());
        return true;
    }

    
    private String identifier(HttpServletRequest request) {
        Optional<String> identite;
        if (connexionSimple) {
            String entete = request.getHeader("utilisateur");
            identite = (entete == null || entete.trim().isEmpty())
                    ? Optional.empty()
                    : Optional.of(entete.trim());
        } else {
            identite = tokenReader.matricule(request.getHeader("Authorization"));
        }
        return identite.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                connexionSimple
                        ? "Identification requise : en-tête 'utilisateur' absent."
                        : "Authentification requise : token absent, invalide ou expiré."));
    }
}
