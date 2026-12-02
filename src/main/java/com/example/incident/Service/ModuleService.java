package com.example.incident.Service;

import com.example.incident.Exception.ResourceNotFoundException;
import com.example.incident.Model.Application;
import com.example.incident.Model.Module;
import com.example.incident.Repository.ApplicationRepository;
import com.example.incident.Repository.ModuleRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@org.springframework.stereotype.Service
public class ModuleService {

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    public List<Module> findAll() {
        return moduleRepository.findAll();
    }

    public Module findById(String id) {
        return moduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Module", id));
    }

    public List<Module> findByApplication(String idApplication) {
        return moduleRepository.findByApplicationIdApplication(idApplication);
    }

    public List<Module> findActifsByApplication(String idApplication) {
        return moduleRepository.findByApplicationIdApplicationAndActif(idApplication, "O");
    }

    public Module create(Module module, String idApplication) {
        Application app = applicationRepository.findById(idApplication)
                .orElseThrow(() -> new ResourceNotFoundException("Application", idApplication));

        Long seq = moduleRepository.getNextSequenceValue();
        module.setIdModule("MODULE_" + String.format("%03d", seq));
        module.setApplication(app);
        if (module.getActif() == null) {
            module.setActif("O");
        }
        return moduleRepository.save(module);
    }

    public Module update(String id, Module module) {
        Module existing = findById(id);
        existing.setCode(module.getCode());
        existing.setLibelle(module.getLibelle());
        existing.setActif(module.getActif());
        return moduleRepository.save(existing);
    }

    public void delete(String id) {
        Module existing = findById(id);
        moduleRepository.delete(existing);
    }
}
