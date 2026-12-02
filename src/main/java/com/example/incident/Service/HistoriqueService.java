package com.example.incident.Service;

import com.example.incident.Model.Historique;
import com.example.incident.Model.Incident;
import com.example.incident.Repository.HistoriqueRepository;
import com.example.incident.Repository.IncidentRepository;
import com.example.incident.Exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

/**
 * RG06 : Historisation des modifications importantes.
 * Écriture seule – jamais de update ni delete.
 */
@org.springframework.stereotype.Service
public class HistoriqueService {

    @Autowired
    private HistoriqueRepository historiqueRepository;

    @Autowired
    private IncidentRepository incidentRepository;

    /**
     * Enregistre une entrée d'historique (RG06).
     */
    public Historique enregistrer(String idIncident, String matricule, String action,
                                  String champ, String ancienneValeur, String nouvelleValeur) {
        Incident incident = incidentRepository.findById(idIncident)
                .orElseThrow(() -> new ResourceNotFoundException("Incident", idIncident));

        Long seq = historiqueRepository.getNextSequenceValue();

        Historique h = new Historique();
        h.setIdHistorique("HISTORIQUE_" + String.format("%06d", seq));
        h.setIncident(incident);
        h.setDateHeure(new Date());
        h.setMatricule(matricule);
        h.setAction(action);
        h.setChamp(champ);
        h.setAncienneValeur(ancienneValeur);
        h.setNouvelleValeur(nouvelleValeur);

        return historiqueRepository.save(h);
    }

    /**
     * Consulte l'historique d'un incident (lecture seule, ordonné par date DESC).
     */
    public List<Historique> findByIncident(String idIncident) {
        return historiqueRepository.findByIncidentIdIncidentOrderByDateHeureDesc(idIncident);
    }
}
