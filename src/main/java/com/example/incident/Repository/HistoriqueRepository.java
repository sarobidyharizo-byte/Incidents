package com.example.incident.Repository;

import com.example.incident.Model.Historique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistoriqueRepository extends JpaRepository<Historique, String> {

    List<Historique> findByIncidentIdIncidentOrderByDateHeureDesc(String idIncident);

    @Query(value = "SELECT SEQ_HISTORIQUE.NEXTVAL FROM DUAL", nativeQuery = true)
    Long getNextSequenceValue();
}
