package com.example.incident.Controller;

import com.example.incident.Model.Historique;
import com.example.incident.Service.HistoriqueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * RG06 : Historique en lecture seule.
 * Pas d'endpoint de modification ni de suppression.
 */
@RestController
@RequestMapping("/api/incidents/{idIncident}/historique")
@CrossOrigin(origins = "*")
public class HistoriqueController {

    @Autowired
    private HistoriqueService historiqueService;

    /** Étape 8 : Consulter l'historique des modifications */
    @GetMapping
    public List<Historique> findByIncident(@PathVariable String idIncident) {
        return historiqueService.findByIncident(idIncident);
    }
}
