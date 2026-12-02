package com.example.incident.Repository;

import com.example.incident.Model.ProfilAgent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProfilAgentRepository extends JpaRepository<ProfilAgent, String> {

    List<ProfilAgent> findByProfil(String profil);

    List<ProfilAgent> findByActif(String actif);

    List<ProfilAgent> findByProfilAndActif(String profil, String actif);
}
