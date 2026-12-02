package com.example.incident.Controller;

import com.example.incident.Model.Section;
import com.example.incident.Model.Application;
import com.example.incident.Service.ApplicationService;
import com.example.incident.Service.SectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sections")
@CrossOrigin(origins = "*")
public class SectionController {

    @Autowired
    private SectionService sectionService;

    @Autowired
    private ApplicationService applicationService;

    @GetMapping
    public List<Section> findAll() {
        return sectionService.findAll();
    }

    @GetMapping("/actifs")
    public List<Section> findActifs() {
        return sectionService.findActifs();
    }

    @GetMapping("/{id}")
    public Section findById(@PathVariable String id) {
        return sectionService.findById(id);
    }

    /** RG03 : charge les applications associées à la section */
    @GetMapping("/{id}/applications")
    public List<Application> findApplications(@PathVariable String id) {
        return applicationService.findActifsBySection(id);
    }

    @PostMapping
    public Section create(@RequestBody Section section) {
        return sectionService.create(section);
    }

    @PutMapping("/{id}")
    public Section update(@PathVariable String id, @RequestBody Section section) {
        return sectionService.update(id, section);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        sectionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
