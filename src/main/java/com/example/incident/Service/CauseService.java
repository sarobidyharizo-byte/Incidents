package com.example.incident.Service;

import com.example.incident.Exception.ResourceNotFoundException;
import com.example.incident.Model.Cause;
import com.example.incident.Repository.CauseRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@org.springframework.stereotype.Service
public class CauseService {

    @Autowired
    private CauseRepository causeRepository;

    public List<Cause> findAll() {
        return causeRepository.findAll();
    }

    public Cause findById(String id) {
        return causeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cause", id));
    }

    public Cause create(Cause cause) {
        Long seq = causeRepository.getNextSequenceValue();
        cause.setIdCause("CAUSE_" + String.format("%03d", seq));
        return causeRepository.save(cause);
    }

    public Cause update(String id, Cause cause) {
        Cause existing = findById(id);
        existing.setLibelle(cause.getLibelle());
        existing.setDescription(cause.getDescription());
        return causeRepository.save(existing);
    }

    public void delete(String id) {
        Cause existing = findById(id);
        causeRepository.delete(existing);
    }
}
