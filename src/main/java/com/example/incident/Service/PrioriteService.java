package com.example.incident.Service;

import com.example.incident.Exception.ResourceNotFoundException;
import com.example.incident.Model.Priorite;
import com.example.incident.Repository.PrioriteRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@org.springframework.stereotype.Service
public class PrioriteService {

    @Autowired
    private PrioriteRepository prioriteRepository;

    public List<Priorite> findAll() {
        return prioriteRepository.findAllByOrderByNiveauAsc();
    }

    public Priorite findById(String id) {
        return prioriteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Priorité", id));
    }

    public Priorite create(Priorite priorite) {
        Long seq = prioriteRepository.getNextSequenceValue();
        priorite.setIdPriorite("PRIORITE_" + String.format("%03d", seq));
        return prioriteRepository.save(priorite);
    }

    public Priorite update(String id, Priorite priorite) {
        Priorite existing = findById(id);
        existing.setLibelle(priorite.getLibelle());
        existing.setNiveau(priorite.getNiveau());
        existing.setDelaiCibleHeures(priorite.getDelaiCibleHeures());
        return prioriteRepository.save(existing);
    }

    public void delete(String id) {
        Priorite existing = findById(id);
        prioriteRepository.delete(existing);
    }
}
