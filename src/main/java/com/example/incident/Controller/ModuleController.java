package com.example.incident.Controller;

import com.example.incident.Model.Module;
import com.example.incident.Service.ModuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/modules")
@CrossOrigin(origins = "*")
public class ModuleController {

    @Autowired
    private ModuleService moduleService;

    @GetMapping
    public List<Module> findAll() {
        return moduleService.findAll();
    }

    @GetMapping("/{id}")
    public Module findById(@PathVariable String id) {
        return moduleService.findById(id);
    }

    @PostMapping
    public Module create(@RequestBody Module module,
                         @RequestParam String idApplication) {
        return moduleService.create(module, idApplication);
    }

    @PutMapping("/{id}")
    public Module update(@PathVariable String id, @RequestBody Module module) {
        return moduleService.update(id, module);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        moduleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
