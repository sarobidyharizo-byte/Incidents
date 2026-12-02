package com.example.incident.Repository;

import com.example.incident.Model.PieceJointe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PieceJointeRepository extends JpaRepository<PieceJointe, String> {

    List<PieceJointe> findByIncidentIdIncident(String idIncident);

    @Query(value = "SELECT SEQ_PIECE_JOINTE.NEXTVAL FROM DUAL", nativeQuery = true)
    Long getNextSequenceValue();
}
