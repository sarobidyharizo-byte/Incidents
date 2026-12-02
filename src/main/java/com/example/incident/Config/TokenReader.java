package com.example.incident.Config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.Optional;

@Component
public class TokenReader {

    private final ObjectMapper mapper = new ObjectMapper();
    private final String champMatricule;

    public TokenReader(@Value("${app.security.claim-matricule:matricule}") String champMatricule) {
        this.champMatricule = champMatricule;
    }

    /** Matricule du token, ou vide si le token est absent, mal formé ou expiré. */
    public Optional<String> matricule(String enteteAuthorization) {
        if (enteteAuthorization == null || !enteteAuthorization.startsWith("Bearer ")) {
            return Optional.empty();
        }
        String[] parties = enteteAuthorization.substring(7).trim().split("\\.");
        if (parties.length < 2) {
            return Optional.empty();
        }
        try {
            JsonNode payload = mapper.readTree(Base64.getUrlDecoder().decode(parties[1]));

            JsonNode exp = payload.get("exp"); // en secondes
            if (exp != null && exp.asLong() * 1000 < System.currentTimeMillis()) {
                return Optional.empty();
            }
            JsonNode matricule = payload.get(champMatricule);
            if (matricule == null || matricule.asText().trim().isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(matricule.asText().trim());
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}