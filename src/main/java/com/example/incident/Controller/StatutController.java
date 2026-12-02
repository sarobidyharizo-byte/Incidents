package com.example.incident.Controller;

import com.example.incident.Model.Statut;
import com.example.incident.Service.StatutService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/statuts")
@CrossOrigin(origins = "*")
public class StatutController {

    @Autowired
    private StatutService statutService;

    @GetMapping
    public List<Statut> findAll() {
        return statutService.findAll();
    }

    @GetMapping("/{code}")
    public Statut findByCode(@PathVariable String code) {
        return statutService.findByCode(code);
    }

    @PostMapping
    public Statut create(@RequestBody Statut statut) {
        return statutService.create(statut);
    }

    @PutMapping("/{code}")
    public Statut update(@PathVariable String code, @RequestBody Statut statut) {
        return statutService.update(code, statut);
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> delete(@PathVariable String code) {
        statutService.delete(code);
        return ResponseEntity.noContent().build();
    }
}
