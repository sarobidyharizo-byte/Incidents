package com.example.incident.Service;

import com.example.incident.Exception.ResourceNotFoundException;
import com.example.incident.Model.Application;
import com.example.incident.Model.Section;
import com.example.incident.Repository.ApplicationRepository;
import com.example.incident.Repository.SectionRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

@org.springframework.stereotype.Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private SectionRepository sectionRepository;

    public List<Application> findAll() {
        return applicationRepository.findAll();
    }

    public List<Application> findActifs() {
        return applicationRepository.findByActif("O");
    }

    public Application findById(String id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application", id));
    }

    public Optional<Application> findByCode(String code) {
        return applicationRepository.findByCode(code);
    }

    public List<Application> findBySection(String idSection) {
        return applicationRepository.findBySectionIdSection(idSection);
    }

    public List<Application> findActifsBySection(String idSection) {
        return applicationRepository.findBySectionIdSectionAndActif(idSection, "O");
    }

    public Application create(Application application, String idSection) {
        Section section = sectionRepository.findById(idSection)
                .orElseThrow(() -> new ResourceNotFoundException("Section", idSection));

        Long seq = applicationRepository.getNextSequenceValue();
        application.setIdApplication("APPLICATION_" + String.format("%03d", seq));
        application.setSection(section);
        if (application.getActif() == null) {
            application.setActif("O");
        }
        return applicationRepository.save(application);
    }

    public Application update(String id, Application application, String idSection) {
        Application existing = findById(id);
        existing.setCode(application.getCode());
        existing.setNom(application.getNom());
        existing.setDescription(application.getDescription());
        existing.setActif(application.getActif());
        if (idSection != null) {
            Section section = sectionRepository.findById(idSection)
                    .orElseThrow(() -> new ResourceNotFoundException("Section", idSection));
            existing.setSection(section);
        }
        return applicationRepository.save(existing);
    }

    public void delete(String id) {
        Application existing = findById(id);
        applicationRepository.delete(existing);
    }
}
