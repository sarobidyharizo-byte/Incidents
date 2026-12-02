package com.example.incident.Controller;

import com.example.incident.Model.ServiceEntity;
import com.example.incident.Service.ServiceEntityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@CrossOrigin(origins = "*")
public class ServiceEntityController {

    @Autowired
    private ServiceEntityService serviceEntityService;

    @GetMapping
    public List<ServiceEntity> findAll() {
        return serviceEntityService.findAll();
    }

    @GetMapping("/{code}")
    public ServiceEntity findByCode(@PathVariable String code) {
        return serviceEntityService.findByCode(code);
    }

    @PostMapping
    public ServiceEntity create(@RequestBody ServiceEntity service) {
        return serviceEntityService.create(service);
    }

    @PutMapping("/{code}")
    public ServiceEntity update(@PathVariable String code, @RequestBody ServiceEntity service) {
        return serviceEntityService.update(code, service);
    }

    @DeleteMapping("/{code}")
    public ResponseEntity<Void> delete(@PathVariable String code) {
        serviceEntityService.delete(code);
        return ResponseEntity.noContent().build();
    }
}
