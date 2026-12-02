package com.example.incident.Repository;

import com.example.incident.Model.Solution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface SolutionRepository extends JpaRepository<Solution, String> {

    Optional<Solution> findByIncidentIdIncident(String idIncident);

    List<Solution> findByIncidentIdIncidentIn(List<String> idIncidents);

    @Query(value = "SELECT SEQ_SOLUTION.NEXTVAL FROM DUAL", nativeQuery = true)
    Long getNextSequenceValue();
}
