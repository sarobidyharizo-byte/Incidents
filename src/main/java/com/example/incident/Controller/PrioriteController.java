package com.example.incident.Controller;

import com.example.incident.Model.Priorite;
import com.example.incident.Service.PrioriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/priorites")
@CrossOrigin(origins = "*")
public class PrioriteController {

    @Autowired
    private PrioriteService prioriteService;

    @GetMapping
    public List<Priorite> findAll() {
        return prioriteService.findAll();
    }

    @GetMapping("/{id}")
    public Priorite findById(@PathVariable String id) {
        return prioriteService.findById(id);
    }

    @PostMapping
    public Priorite create(@RequestBody Priorite priorite) {
        return prioriteService.create(priorite);
    }

    @PutMapping("/{id}")
    public Priorite update(@PathVariable String id, @RequestBody Priorite priorite) {
        return prioriteService.update(id, priorite);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        prioriteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
