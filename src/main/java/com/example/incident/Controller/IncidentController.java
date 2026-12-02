package com.example.incident.Controller;

import com.example.incident.DTO.*;
import com.example.incident.Model.Incident;
import com.example.incident.Service.IncidentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/incidents")
@CrossOrigin(origins = "*")
public class IncidentController {

    @Autowired
    private IncidentService incidentService;


    @PostMapping
    public ResponseEntity<Incident> creer(@RequestBody IncidentCreateDTO dto) {
        Incident incident = incidentService.creer(dto);
        return new ResponseEntity<>(incident, HttpStatus.CREATED);
    }



    @GetMapping
    public List<Incident> findAll() {
        return incidentService.findAll();
    }

    @GetMapping("/{id}")
    public Incident findById(@PathVariable String id) {
        return incidentService.findById(id);
    }

    @GetMapping("/numero/{numero}")
    public Incident findByNumero(@PathVariable String numero) {
        return incidentService.findByNumero(numero);
    }


    @PostMapping("/recherche")
    public List<Incident> rechercher(@RequestBody IncidentRechercheDTO criteres) {
        return incidentService.rechercher(criteres);
    }


    @GetMapping("/par-profil/{matricule}")
    public List<Incident> findByProfil(@PathVariable String matricule) {
        return incidentService.findByProfil(matricule);
    }



    @PutMapping("/{id}")
    public Incident mettreAJour(@PathVariable String id,
                                 @RequestBody IncidentUpdateDTO dto) {
        return incidentService.mettreAJour(id, dto);
    }



    @PutMapping("/{id}/statut/{nouveauStatut}")
    public Incident changerStatut(@PathVariable String id,
                                   @PathVariable String nouveauStatut,
                                   @RequestParam String matricule) {
        return incidentService.changerStatut(id, nouveauStatut, matricule);
    }



    @PutMapping("/{id}/cloturer")
    public Incident cloturer(@PathVariable String id,
                              @RequestBody ClotureDTO dto) {
        return incidentService.cloturer(id, dto);
    }



    @PutMapping("/{id}/rouvrir")
    public Incident rouvrir(@PathVariable String id,
                             @RequestBody ReouvertureDTO dto) {
        return incidentService.rouvrir(id, dto);
    }



    @PutMapping("/{id}/rattacher/{idConnaissance}")
    public Incident rattacherConnaissance(@PathVariable String id,
                                           @PathVariable String idConnaissance,
                                           @RequestParam String matricule) {
        return incidentService.rattacherConnaissance(id, idConnaissance, matricule);
    }



    @PutMapping("/{id}/parent/{idParent}")
    public Incident lierParent(@PathVariable String id,
                                @PathVariable String idParent,
                                @RequestParam String matricule) {
        return incidentService.lierIncidentParent(id, idParent, matricule);
    }

    @GetMapping("/{id}/recurrents")
    public List<Incident> findRecurrents(@PathVariable String id) {
        return incidentService.findIncidentsRecurrents(id);
    }

    @GetMapping("/recurrents/groupes")
    public List<GroupeIncidentsRecurrentDTO> listerGroupesRecurrents(
            @RequestParam(defaultValue = "0.45") double seuil,
            @RequestParam(defaultValue = "2") int minimumOccurrences) {
        return incidentService.listerGroupesRecurrents(seuil, minimumOccurrences);
    }

    @GetMapping("/{id}/recurrents/suggestions")
    public List<IncidentRecurrenceDTO> suggererRecurrences(
            @PathVariable String id,
            @RequestParam(defaultValue = "0.20") double seuil) {
        return incidentService.suggererRecurrences(id, seuil);
    }
}
