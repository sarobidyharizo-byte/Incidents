package com.example.incident.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Optional;


@org.springframework.stereotype.Service
public class AnnuaireService {

    private static final Logger log = LoggerFactory.getLogger(AnnuaireService.class);

    private static final String VUE = "INTRANET.VIEW_ANNUAIRE_ELECTRONIQUE";
    private static final String COL_MATRICULE = "MATRICULE";
    private static final String COL_MAIL = "MAIL";
 
    private static final String SQL_MAIL = "SELECT " + COL_MAIL + " FROM " + VUE
            + " WHERE TRIM(TO_CHAR(" + COL_MATRICULE + ")) = ? AND " + COL_MAIL + " IS NOT NULL";

    private final JdbcTemplate jdbcTemplate;

    public AnnuaireService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<String> trouverMail(String matricule) {
        if (matricule == null || matricule.isBlank()) {
            return Optional.empty();
        }
        try {
            List<String> mails = jdbcTemplate.queryForList(SQL_MAIL, String.class, matricule.trim());
            return mails.stream()
                    .filter(m -> m != null && m.contains("@"))
                    .map(String::trim)
                    .findFirst();
        } catch (Exception e) {
            log.warn("Annuaire : lecture du mail du matricule {} impossible : {}", matricule, e.getMessage());
            return Optional.empty();
        }
    }
}