package com.example.incident.Service;

import com.example.incident.Exception.ResourceNotFoundException;
import com.example.incident.Model.ProfilAgent;
import com.example.incident.Repository.ProfilAgentRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@org.springframework.stereotype.Service
public class ProfilAgentService {

    @Autowired
    private ProfilAgentRepository profilAgentRepository;

    public List<ProfilAgent> findAll() {
        return profilAgentRepository.findAll();
    }

    public ProfilAgent findByMatricule(String matricule) {
        return profilAgentRepository.findById(matricule)
                .orElseThrow(() -> new ResourceNotFoundException("ProfilAgent", matricule));
    }

    public List<ProfilAgent> findByProfil(String profil) {
        return profilAgentRepository.findByProfil(profil);
    }

    public List<ProfilAgent> findActifs() {
        return profilAgentRepository.findByActif("O");
    }

    public List<ProfilAgent> findByProfilAndActif(String profil, String actif) {
        return profilAgentRepository.findByProfilAndActif(profil, actif);
    }

    public ProfilAgent create(ProfilAgent profilAgent) {
        if (profilAgent.getDroitReouverture() == null) {
            profilAgent.setDroitReouverture("N");
        }
        if (profilAgent.getActif() == null) {
            profilAgent.setActif("O");
        }
        return profilAgentRepository.save(profilAgent);
    }

    public ProfilAgent update(String matricule, ProfilAgent profilAgent) {
        ProfilAgent existing = findByMatricule(matricule);
        existing.setProfil(profilAgent.getProfil());
        existing.setDroitReouverture(profilAgent.getDroitReouverture());
        existing.setActif(profilAgent.getActif());
        return profilAgentRepository.save(existing);
    }

    public void delete(String matricule) {
        ProfilAgent existing = findByMatricule(matricule);
        profilAgentRepository.delete(existing);
    }
}
