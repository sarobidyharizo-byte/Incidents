package com.example.incident.Controller;

import com.example.incident.Model.ResponsableApplication;
import com.example.incident.Service.ResponsableApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/responsables")
@CrossOrigin(origins = "*")
public class ResponsableApplicationController {

    @Autowired
    private ResponsableApplicationService responsableApplicationService;

    @GetMapping
    public List<ResponsableApplication> findAll() {
        return responsableApplicationService.findAll();
    }

    @GetMapping("/par-application/{idApplication}")
    public List<ResponsableApplication> findByApplication(@PathVariable String idApplication) {
        return responsableApplicationService.findByApplication(idApplication);
    }

    @GetMapping("/par-matricule/{matricule}")
    public List<ResponsableApplication> findByMatricule(@PathVariable String matricule) {
        return responsableApplicationService.findByMatricule(matricule);
    }

    @GetMapping("/perimetre-actif/{matricule}")
    public List<ResponsableApplication> findPerimetreActif(@PathVariable String matricule) {
        return responsableApplicationService.findPerimetreActif(matricule);
    }

    @PostMapping
    public ResponsableApplication create(@RequestParam String idApplication,
                                          @RequestParam String matricule) {
        return responsableApplicationService.create(idApplication, matricule);
    }

    @PutMapping("/cloturer")
    public ResponsableApplication cloturer(@RequestParam String idApplication,
                                            @RequestParam String matricule) {
        return responsableApplicationService.cloturer(idApplication, matricule);
    }

    @DeleteMapping
    public ResponseEntity<Void> delete(@RequestParam String idApplication,
                                        @RequestParam String matricule) {
        responsableApplicationService.delete(idApplication, matricule);
        return ResponseEntity.noContent().build();
    }
}
