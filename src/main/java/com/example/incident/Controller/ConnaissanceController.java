package com.example.incident.Controller;

import com.example.incident.Model.Connaissance;
import com.example.incident.Service.ConnaissanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/connaissances")
@CrossOrigin(origins = "*")
public class ConnaissanceController {

    @Autowired
    private ConnaissanceService connaissanceService;

    @GetMapping
    public List<Connaissance> findAll() {
        return connaissanceService.findAll();
    }

    @GetMapping("/actifs")
    public List<Connaissance> findActifs() {
        return connaissanceService.findActifs();
    }

    @GetMapping("/{id}")
    public Connaissance findById(@PathVariable String id) {
        return connaissanceService.findById(id);
    }

    @GetMapping("/par-application/{idApplication}")
    public List<Connaissance> findByApplication(@PathVariable String idApplication) {
        return connaissanceService.findByApplication(idApplication);
    }

   @GetMapping("/recherche")
    public List<Connaissance> rechercher(@RequestParam String terme) {
        return connaissanceService.rechercher(terme);
    }

    @PostMapping
    public ResponseEntity<Connaissance> create(@RequestBody Connaissance connaissance,
                                                @RequestParam String idApplication) {
        Connaissance created = connaissanceService.create(connaissance, idApplication);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }


    @PostMapping("/depuis-incident/{idIncident}")
    public ResponseEntity<Connaissance> creerDepuisIncident(@PathVariable String idIncident,
                                                            @RequestParam String matricule) {
        Connaissance brouillon = connaissanceService.creerBrouillonDepuisIncident(idIncident, matricule);
        return new ResponseEntity<>(brouillon, HttpStatus.CREATED);
    }


    @PutMapping("/{id}/actif")
    public Connaissance changerActif(@PathVariable String id,
                                     @RequestParam String valeur,
                                     @RequestParam String matricule) {
        return connaissanceService.changerActif(id, valeur, matricule);
    }

    @PutMapping("/{id}")
    public Connaissance update(@PathVariable String id, @RequestBody Connaissance connaissance) {
        return connaissanceService.update(id, connaissance);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        connaissanceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}