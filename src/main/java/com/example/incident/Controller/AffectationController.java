package com.example.incident.Controller;

import com.example.incident.DTO.AffectationDTO;
import com.example.incident.Model.Affectation;
import com.example.incident.Service.AffectationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incidents/{idIncident}/affectations")
@CrossOrigin(origins = "*")
public class AffectationController {

    @Autowired
    private AffectationService affectationService;

    @GetMapping
    public List<Affectation> findByIncident(@PathVariable String idIncident) {
        return affectationService.findByIncident(idIncident);
    }


    @PostMapping
    public ResponseEntity<Affectation> affecter(@PathVariable String idIncident,
                                                 @RequestBody AffectationDTO dto) {
        Affectation affectation = affectationService.affecter(idIncident, dto);
        return new ResponseEntity<>(affectation, HttpStatus.CREATED);
    }
}
