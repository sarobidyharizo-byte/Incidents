package com.example.incident.Service;

import com.example.incident.Exception.ResourceNotFoundException;
import com.example.incident.Model.Section;
import com.example.incident.Repository.SectionRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@org.springframework.stereotype.Service
public class SectionService {

    @Autowired
    private SectionRepository sectionRepository;

    public List<Section> findAll() {
        return sectionRepository.findAll();
    }

    public List<Section> findActifs() {
        return sectionRepository.findAll();
    }

    public Section findById(String id) {
        return sectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie", id));
    }

    public Section create(Section section) {
        Long seq = sectionRepository.getNextSequenceValue();
        section.setIdSection("SECTION_" + String.format("%03d", seq));
        return sectionRepository.save(section);
    }

    public Section update(String id, Section section) {
        Section existing = findById(id);
        existing.setLibelle_section(section.getLibelle_section());
        existing.setNom_section(section.getNom_section());
        return sectionRepository.save(existing);
    }

    public void delete(String id) {
        Section existing = findById(id);
        sectionRepository.delete(existing);
    }
}
