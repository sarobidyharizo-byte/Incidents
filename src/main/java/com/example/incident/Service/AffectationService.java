package com.example.incident.Service;

import com.example.incident.DTO.AffectationDTO;
import com.example.incident.Exception.ResourceNotFoundException;
import com.example.incident.Model.Affectation;
import com.example.incident.Model.Incident;
import com.example.incident.Repository.AffectationRepository;
import com.example.incident.Repository.IncidentRepository;
import com.example.incident.Exception.AccesNonAutoriseException;
import com.example.incident.Model.ProfilAgent;
import com.example.incident.Repository.ProfilAgentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@org.springframework.stereotype.Service
public class AffectationService {

    @Autowired
    private AffectationRepository affectationRepository;

    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private HistoriqueService historiqueService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private StatutService statutService;

    @Autowired
    private ProfilAgentRepository profilAgentRepository;

    public List<Affectation> findByIncident(String idIncident) {
        return affectationRepository.findByIncidentIdIncidentOrderByDateAffectationDesc(idIncident);
    }

    @Transactional
    public Affectation affecter(String idIncident, AffectationDTO dto) {
        ProfilAgent profil = profilAgentRepository.findById(dto.getAffectePar()).orElse(null);
        if (profil == null || !"R".equals(profil.getProfil())) {
            throw new AccesNonAutoriseException("Seul un responsable peut affecter un incident.");
        }

        Incident incident = incidentRepository.findById(idIncident)
                .orElseThrow(() -> new ResourceNotFoundException("Incident", idIncident));

        Optional<Affectation> precedente = affectationRepository
                .findByIncidentIdIncidentAndDateFinIsNull(idIncident);
        String ancienAgent = null;
        if (precedente.isPresent()) {
            Affectation prev = precedente.get();
            prev.setDateFin(new Date());
            ancienAgent = prev.getAgentMatricule();
            affectationRepository.save(prev);
        }

        Long seq = affectationRepository.getNextSequenceValue();
        Affectation affectation = new Affectation();
        affectation.setIdAffectation("AFFECTATION_" + String.format("%06d", seq));
        affectation.setIncident(incident);
        affectation.setAgentMatricule(dto.getAgentMatricule());
        affectation.setAffectePar(dto.getAffectePar());
        affectation.setDateAffectation(new Date());
        affectation.setMotif(dto.getMotif());
        affectationRepository.save(affectation);

        incident.setAgentTraitement(dto.getAgentMatricule());
        if ("NOUVEAU".equals(incident.getStatut().getCodeStatut())) {
            incident.setStatut(statutService.findByCode("AFFECTE"));
        }
        incidentRepository.save(incident);

        String action = ancienAgent != null ? "REAFFECTATION" : "AFFECTATION";
        historiqueService.enregistrer(idIncident, dto.getAffectePar(), action,
                "AGENT_TRAITEMENT", ancienAgent, dto.getAgentMatricule());

       
        notificationService.creerNotification(idIncident, dto.getAgentMatricule(),
                "AFFECTATION",
                "L'incident " + incident.getNumeroIncident() + " vous a été affecté.");

        return affectation;
    }
}
