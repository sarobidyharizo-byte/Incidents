package com.example.incident.Controller;

import com.example.incident.Model.Application;
import com.example.incident.Model.Module;
import com.example.incident.Service.ApplicationService;
import com.example.incident.Service.ModuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "*")
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private ModuleService moduleService;

    @GetMapping
    public List<Application> findAll() {
        return applicationService.findAll();
    }

    @GetMapping("/actifs")
    public List<Application> findActifs() {
        return applicationService.findActifs();
    }

    @GetMapping("/{id}")
    public Application findById(@PathVariable String id) {
        return applicationService.findById(id);
    }

    
    @GetMapping("/{id}/modules")
    public List<Module> findModules(@PathVariable String id) {
        return moduleService.findActifsByApplication(id);
    }

     @PostMapping
    public Application create(@RequestBody Application application,
                              @RequestParam(required = false) String idSection) {
        if (idSection == null || idSection.isEmpty() || "undefined".equals(idSection) || "null".equals(idSection)) {
            if (application.getSection() != null && application.getSection().getIdSection() != null) {
                idSection = application.getSection().getIdSection();
            } else {
                idSection = "SECTION_001";
            }
        }
        return applicationService.create(application, idSection);
    }


    @PutMapping("/{id}")
    public Application update(@PathVariable String id,
                              @RequestBody Application application,
                              @RequestParam(required = false) String idSection) {
        return applicationService.update(id, application, idSection);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        applicationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
