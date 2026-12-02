package com.example.incident.Controller;

import com.example.incident.Model.Cause;
import com.example.incident.Service.CauseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/causes")
@CrossOrigin(origins = "*")
public class CauseController {

    @Autowired
    private CauseService causeService;

    @GetMapping
    public List<Cause> findAll() {
        return causeService.findAll();
    }

    @GetMapping("/{id}")
    public Cause findById(@PathVariable String id) {
        return causeService.findById(id);
    }

    @PostMapping
    public Cause create(@RequestBody Cause cause) {
        return causeService.create(cause);
    }

    @PutMapping("/{id}")
    public Cause update(@PathVariable String id, @RequestBody Cause cause) {
        return causeService.update(id, cause);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        causeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
