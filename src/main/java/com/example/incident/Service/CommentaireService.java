package com.example.incident.Service;

import com.example.incident.DTO.CommentaireDTO;
import com.example.incident.Exception.ResourceNotFoundException;
import com.example.incident.Model.Commentaire;
import com.example.incident.Model.Incident;
import com.example.incident.Repository.CommentaireRepository;
import com.example.incident.Repository.IncidentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@org.springframework.stereotype.Service
public class CommentaireService {

    @Autowired
    private CommentaireRepository commentaireRepository;

    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private HistoriqueService historiqueService;

    // AJOUT : prévient les autres acteurs de l'incident quand un commentaire public est posté
    @Autowired
    private NotificationService notificationService;

    /**
     * Tous les commentaires d'un incident (support / responsable).
     */
    public List<Commentaire> findByIncident(String idIncident) {
        return commentaireRepository.findByIncidentIdIncidentOrderByDateCreationDesc(idIncident);
    }

    /**
     * Commentaires visibles pour le déclarant (non internes).
     */
    public List<Commentaire> findPublicsByIncident(String idIncident) {
        return commentaireRepository.findByIncidentIdIncidentAndInterneOrderByDateCreationDesc(
                idIncident, "N");
    }

    @Transactional
    public Commentaire ajouter(String idIncident, CommentaireDTO dto) {
        Incident incident = incidentRepository.findById(idIncident)
                .orElseThrow(() -> new ResourceNotFoundException("Incident", idIncident));

        Long seq = commentaireRepository.getNextSequenceValue();

        Commentaire commentaire = new Commentaire();
        commentaire.setIdCommentaire("COMMENTAIRE_" + String.format("%06d", seq));
        commentaire.setIncident(incident);
        commentaire.setAuteurMatricule(dto.getAuteurMatricule());
        commentaire.setTexte(dto.getTexte());
        commentaire.setInterne(dto.getInterne() != null ? dto.getInterne() : "N");

        Commentaire saved = commentaireRepository.save(commentaire);

        // RG06 : Historiser
        historiqueService.enregistrer(idIncident, dto.getAuteurMatricule(),
                "COMMENTAIRE", null, null,
                (dto.getInterne() != null && dto.getInterne().equals("O"))
                        ? "Commentaire interne ajouté" : "Commentaire ajouté");


        // Un commentaire public prévient le déclarant et l'agent affecté (sauf l'auteur lui-même)
        if (!"O".equals(saved.getInterne())) {
            notifierCommentaire(incident, dto.getAuteurMatricule(), dto.getTexte());
        }
        return saved;
    }

    private void notifierCommentaire(Incident incident, String auteur, String texte) {
        String message = "Nouveau commentaire sur l'incident " + incident.getNumeroIncident()
                + " : " + abreger(texte, 150);
        Set<String> destinataires = new LinkedHashSet<>();
        destinataires.add(incident.getDeclarantMatricule());
        destinataires.add(incident.getAgentTraitement());
        for (String destinataire : destinataires) {
            if (destinataire != null && !destinataire.trim().isEmpty() && !destinataire.equals(auteur)) {
                notificationService.creerNotification(incident.getIdIncident(), destinataire, "COMMENTAIRE", message);
            }
        }
    }

    private String abreger(String texte, int max) {
        if (texte == null) {
            return "";
        }
        String propre = texte.trim().replaceAll("\\s+", " ");
        return propre.length() <= max ? propre : propre.substring(0, max - 1) + "…";
    }
}