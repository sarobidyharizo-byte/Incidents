package com.example.incident.Repository;

import com.example.incident.Model.Affectation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AffectationRepository extends JpaRepository<Affectation, String> {

    List<Affectation> findByIncidentIdIncidentOrderByDateAffectationDesc(String idIncident);

    List<Affectation> findByAgentMatricule(String matricule);

    /** Affectation courante (pas de date de fin) */
    Optional<Affectation> findByIncidentIdIncidentAndDateFinIsNull(String idIncident);

    @Query(value = "SELECT SEQ_AFFECTATION.NEXTVAL FROM DUAL", nativeQuery = true)
    Long getNextSequenceValue();
}
