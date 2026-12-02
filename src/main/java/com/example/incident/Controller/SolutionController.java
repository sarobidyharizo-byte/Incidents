package com.example.incident.Controller;

import com.example.incident.DTO.SolutionDTO;
import com.example.incident.Model.Solution;
import com.example.incident.Service.SolutionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/incidents/{idIncident}/solution")
@CrossOrigin(origins = "*")
public class SolutionController {

    @Autowired
    private SolutionService solutionService;

    @GetMapping
    public ResponseEntity<Solution> findByIncident(@PathVariable String idIncident) {
        Optional<Solution> solution = solutionService.findByIncident(idIncident);
        return solution.map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }


    @PostMapping
    public ResponseEntity<Solution> creer(@PathVariable String idIncident,
                                           @RequestBody SolutionDTO dto) {
        Solution solution = solutionService.creer(idIncident, dto);
        return new ResponseEntity<>(solution, HttpStatus.CREATED);
    }
}
