package com.example.incident.Service;

import com.example.incident.Exception.ResourceNotFoundException;
import com.example.incident.Model.Statut;
import com.example.incident.Repository.StatutRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@org.springframework.stereotype.Service
public class StatutService {

    @Autowired
    private StatutRepository statutRepository;

    public List<Statut> findAll() {
        return statutRepository.findAllByOrderByOrdreAsc();
    }

    public Statut findByCode(String codeStatut) {
        return statutRepository.findById(codeStatut)
                .orElseThrow(() -> new ResourceNotFoundException("Statut", codeStatut));
    }

    public List<Statut> findByEstFinal(String estFinal) {
        return statutRepository.findByEstFinal(estFinal);
    }

    public Statut create(Statut statut) {
        return statutRepository.save(statut);
    }

    public Statut update(String codeStatut, Statut statut) {
        Statut existing = findByCode(codeStatut);
        existing.setLibelle(statut.getLibelle());
        existing.setOrdre(statut.getOrdre());
        existing.setEstFinal(statut.getEstFinal());
        return statutRepository.save(existing);
    }

    public void delete(String codeStatut) {
        Statut existing = findByCode(codeStatut);
        statutRepository.delete(existing);
    }
}
