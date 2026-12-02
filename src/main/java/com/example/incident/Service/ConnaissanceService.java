package com.example.incident.Service;

import com.example.incident.Exception.AccesNonAutoriseException;
import com.example.incident.Exception.ResourceNotFoundException;
import com.example.incident.Model.Application;
import com.example.incident.Model.Connaissance;
import com.example.incident.Model.Incident;
import com.example.incident.Model.ProfilAgent;
import com.example.incident.Model.Solution;
import com.example.incident.Repository.ApplicationRepository;
import com.example.incident.Repository.ConnaissanceRepository;
import com.example.incident.Repository.IncidentRepository;
import com.example.incident.Repository.ProfilAgentRepository;
import com.example.incident.Repository.SolutionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@org.springframework.stereotype.Service
public class ConnaissanceService {

    @Autowired
    private ConnaissanceRepository connaissanceRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    // AJOUT : pour fabriquer une fiche à partir d'un incident résolu
    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private SolutionRepository solutionRepository;

    @Autowired
    private ProfilAgentRepository profilAgentRepository;

    public List<Connaissance> findAll() {
        return connaissanceRepository.findAll();
    }

    public List<Connaissance> findActifs() {
        return connaissanceRepository.findByActif("O");
    }

    public Connaissance findById(String id) {
        return connaissanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Connaissance", id));
    }

    public List<Connaissance> findByApplication(String idApplication) {
        return connaissanceRepository.findByApplicationIdApplication(idApplication);
    }

    /**
     * Recherche par terme dans titre, mots-clés et problème (Étape 5 – incident récurrent).
     */
    public List<Connaissance> rechercher(String terme) {
        return connaissanceRepository.rechercherParTerme(terme);
    }

    @Transactional
    public Connaissance create(Connaissance connaissance, String idApplication) {
        Application app = applicationRepository.findById(idApplication)
                .orElseThrow(() -> new ResourceNotFoundException("Application", idApplication));

        Long seq = connaissanceRepository.getNextSequenceValue();
        connaissance.setIdConnaissance("CONNAISSANCE_" + String.format("%04d", seq));
        connaissance.setApplication(app);
        connaissance.setNbRattachements(0);
        connaissance.setDateCreation(new Date());
        if (connaissance.getActif() == null) {
            connaissance.setActif("O");
        }
        return connaissanceRepository.save(connaissance);
    }

    @Transactional
    public Connaissance update(String id, Connaissance connaissance) {
        Connaissance existing = findById(id);
        existing.setTitre(connaissance.getTitre());
        existing.setProbleme(connaissance.getProbleme());
        existing.setCause(connaissance.getCause());
        existing.setSolution(connaissance.getSolution());
        existing.setMotsCles(connaissance.getMotsCles());
        existing.setActif(connaissance.getActif());
        existing.setDateMaj(new Date());
        return connaissanceRepository.save(existing);
    }

    @Transactional
    public Connaissance incrementerRattachements(String id) {
        Connaissance c = findById(id);
        c.setNbRattachements(c.getNbRattachements() + 1);
        c.setDateMaj(new Date());
        return connaissanceRepository.save(c);
    }

    public void delete(String id) {
        Connaissance existing = findById(id);
        connaissanceRepository.delete(existing);
    }

     @Transactional
    public Connaissance creerBrouillonDepuisIncident(String idIncident, String matricule) {
        exigerProfil(matricule, "S", "R");

        Incident incident = incidentRepository.findById(idIncident)
                .orElseThrow(() -> new ResourceNotFoundException("Incident", idIncident));

        String codeStatut = incident.getStatut() == null ? null : incident.getStatut().getCodeStatut();
        if (!"RESOLU".equals(codeStatut) && !"CLOTURE".equals(codeStatut)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Seul un incident résolu ou clôturé peut devenir une fiche de connaissance.");
        }

        Solution solution = solutionRepository.findByIncidentIdIncident(idIncident)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Cet incident n'a pas de solution enregistrée."));

        if (connaissanceRepository.compterParIncidentOrigine(idIncident) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Une fiche de connaissance existe déjà pour cet incident.");
        }

        String libelleCause = incident.getCause() == null ? null : incident.getCause().getLibelle();
        String titre = (incident.getObjet() == null || incident.getObjet().trim().isEmpty())
                ? "Incident " + incident.getNumeroIncident()
                : incident.getObjet();

        Connaissance fiche = new Connaissance();
        fiche.setTitre(tronquer(titre, 200));
        fiche.setProbleme(tronquer(incident.getDescription(), 2000));
        fiche.setCause(tronquer(assembler(libelleCause, solution.getDiagnostic()), 2000));
        fiche.setSolution(tronquer(assembler(
                etiquette("Action effectuée", solution.getActionEffectuee()),
                etiquette("Solution", solution.getDescription()),
                etiquette("Résultat du test", solution.getResultatTest()),
                etiquette("Commentaire technique", solution.getCommentaireTechnique())), 4000));
        fiche.setIdIncidentOrigine(idIncident);
        fiche.setActif("N");

        return create(fiche, incident.getApplication().getIdApplication());
    }

    @Transactional
    public Connaissance changerActif(String id, String actif, String matricule) {
        exigerProfil(matricule, "R");
        if (!"O".equals(actif) && !"N".equals(actif)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La valeur de 'actif' doit être O ou N.");
        }
        Connaissance fiche = findById(id);
        fiche.setActif(actif);
        fiche.setDateMaj(new Date());
        return connaissanceRepository.save(fiche);
    }

    private void exigerProfil(String matricule, String... profilsAutorises) {
        ProfilAgent profil = (matricule == null || matricule.trim().isEmpty())
                ? null
                : profilAgentRepository.findById(matricule.trim()).orElse(null);
        if (profil == null
                || !"O".equals(profil.getActif())
                || !Arrays.asList(profilsAutorises).contains(profil.getProfil())) {
            throw new AccesNonAutoriseException(
                    "Action réservée aux profils : " + String.join(", ", profilsAutorises) + ".");
        }
    }

    private String etiquette(String libelle, String valeur) {
        return (valeur == null || valeur.trim().isEmpty()) ? null : libelle + " : " + valeur.trim();
    }

    private String assembler(String... parties) {
        List<String> utiles = new ArrayList<>();
        for (String partie : parties) {
            if (partie != null && !partie.trim().isEmpty()) {
                utiles.add(partie.trim());
            }
        }
        return utiles.isEmpty() ? null : String.join("\n", utiles);
    }

    private String tronquer(String texte, int tailleColonne) {
        if (texte == null) {
            return null;
        }
        String propre = texte.trim();
        int max = tailleColonne - tailleColonne / 10;
        return propre.length() <= max ? propre : propre.substring(0, max - 1) + "…";
    }
}