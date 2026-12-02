package com.example.incident.Controller;

import com.example.incident.DTO.StatistiquesDTO;
import com.example.incident.Service.StatistiquesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistiques")
@CrossOrigin(origins = "*")
public class StatistiquesController {

    @Autowired
    private StatistiquesService statistiquesService;

@GetMapping({"", "/"})
public ResponseEntity<StatistiquesDTO> getStatistiquesGlobales() {
    return ResponseEntity.ok(statistiquesService.getStatistiquesGlobales());
}


    @GetMapping("/par-application/{idApplication}")
    public ResponseEntity<StatistiquesDTO> getStatistiquesParApplication(@PathVariable String idApplication) {
        return ResponseEntity.ok(statistiquesService.getStatistiquesParApplication(idApplication));
    }
}
