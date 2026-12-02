package com.example.incident.Repository;

import com.example.incident.Model.Commentaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentaireRepository extends JpaRepository<Commentaire, String> {

    List<Commentaire> findByIncidentIdIncidentOrderByDateCreationDesc(String idIncident);

    /** Commentaires visibles par le déclarant (non internes) */
    List<Commentaire> findByIncidentIdIncidentAndInterneOrderByDateCreationDesc(
            String idIncident, String interne);

    @Query(value = "SELECT SEQ_COMMENTAIRE.NEXTVAL FROM DUAL", nativeQuery = true)
    Long getNextSequenceValue();
}
