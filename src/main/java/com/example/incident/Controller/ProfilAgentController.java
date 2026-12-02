package com.example.incident.Controller;

import com.example.incident.Model.ProfilAgent;
import com.example.incident.Service.ProfilAgentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profils")
@CrossOrigin(origins = "*")
public class ProfilAgentController {

    @Autowired
    private ProfilAgentService profilAgentService;

    @GetMapping
    public List<ProfilAgent> findAll() {
        return profilAgentService.findAll();
    }

    @GetMapping("/actifs")
    public List<ProfilAgent> findActifs() {
        return profilAgentService.findActifs();
    }

    @GetMapping("/{matricule}")
    public ProfilAgent findByMatricule(@PathVariable String matricule) {
        return profilAgentService.findByMatricule(matricule);
    }

    @GetMapping("/par-profil/{profil}")
    public List<ProfilAgent> findByProfil(@PathVariable String profil) {
        return profilAgentService.findByProfil(profil);
    }

    @PostMapping
    public ProfilAgent create(@RequestBody ProfilAgent profilAgent) {
        return profilAgentService.create(profilAgent);
    }

    @PutMapping("/{matricule}")
    public ProfilAgent update(@PathVariable String matricule, @RequestBody ProfilAgent profilAgent) {
        return profilAgentService.update(matricule, profilAgent);
    }

    @DeleteMapping("/{matricule}")
    public ResponseEntity<Void> delete(@PathVariable String matricule) {
        profilAgentService.delete(matricule);
        return ResponseEntity.noContent().build();
    }
}
