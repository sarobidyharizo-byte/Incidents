package com.example.incident.Repository;

import com.example.incident.Model.Connaissance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConnaissanceRepository extends JpaRepository<Connaissance, String> {

    List<Connaissance> findByApplicationIdApplication(String idApplication);

    List<Connaissance> findByMotsClesContainingIgnoreCase(String motCle);

    List<Connaissance> findByActif(String actif);

   @Query("SELECT COUNT(c) FROM Connaissance c WHERE c.idIncidentOrigine = :idIncident")
    long compterParIncidentOrigine(@Param("idIncident") String idIncident);

    @Query("SELECT c FROM Connaissance c WHERE c.actif = 'O' AND " +
           "(LOWER(c.titre) LIKE LOWER(CONCAT('%', :terme, '%')) OR " +
           " LOWER(c.motsCles) LIKE LOWER(CONCAT('%', :terme, '%')) OR " +
           " LOWER(c.probleme) LIKE LOWER(CONCAT('%', :terme, '%')))")
    List<Connaissance> rechercherParTerme(String terme);

    @Query(value = "SELECT SEQ_CONNAISSANCE.NEXTVAL FROM DUAL", nativeQuery = true)
    Long getNextSequenceValue();
}