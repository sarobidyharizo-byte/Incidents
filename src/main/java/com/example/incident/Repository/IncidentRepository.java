package com.example.incident.Repository;

import com.example.incident.Model.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, String>,
        JpaSpecificationExecutor<Incident> {

    Optional<Incident> findByNumeroIncident(String numeroIncident);

    List<Incident> findByStatutCodeStatut(String codeStatut);

    List<Incident> findByDeclarantMatricule(String matricule);

    List<Incident> findByAgentTraitement(String matricule);

    List<Incident> findByApplicationIdApplication(String idApplication);

    List<Incident> findByIncidentParentIdIncident(String idIncidentParent);

    @Query("SELECT i FROM Incident i WHERE " +
           "(:numero IS NULL OR i.numeroIncident = :numero) AND " +
           "(:codeStatut IS NULL OR i.statut.codeStatut = :codeStatut) AND " +
           "(:idApplication IS NULL OR i.application.idApplication = :idApplication) AND " +
           "(:declarant IS NULL OR i.declarantMatricule = :declarant) AND " +
           "(:serviceCode IS NULL OR i.service.codeService = :serviceCode) AND " +
           "(:dateDebut IS NULL OR i.dateCreation >= :dateDebut) AND " +
           "(:dateFin IS NULL OR i.dateCreation <= :dateFin) " +
           "ORDER BY i.dateCreation DESC")
    List<Incident> rechercheMultiCriteres(
            @Param("numero") String numero,
            @Param("codeStatut") String codeStatut,
            @Param("idApplication") String idApplication,
            @Param("declarant") String declarant,
            @Param("serviceCode") String serviceCode,
            @Param("dateDebut") Date dateDebut,
            @Param("dateFin") Date dateFin);

    @Query(value = "SELECT SEQ_INCIDENT.NEXTVAL FROM DUAL", nativeQuery = true)
    Long getNextIdSequence();

    @Query(value = "SELECT SEQ_NUMERO_INCIDENT.NEXTVAL FROM DUAL", nativeQuery = true)
    Long getNextNumeroSequence();

    long countByStatutCodeStatut(String codeStatut);
    
    long countByPrioriteNiveauGreaterThanEqual(int niveau);
    
    @Query(value = "SELECT * FROM (SELECT i.* FROM INC_INCIDENT i ORDER BY i.DATE_CREATION DESC) WHERE ROWNUM <= 10",
            nativeQuery = true)
    List<Incident> findTop10ByOrderByDateCreationDesc();
    
    long countByApplicationIdApplication(String idApp);
    
    long countByApplicationIdApplicationAndStatutCodeStatut(String idApp, String codeStatut);

    @Query("SELECT i.statut.codeStatut, COUNT(i) FROM Incident i GROUP BY i.statut.codeStatut")
    List<Object[]> countGroupByStatut();

    @Query("SELECT i.priorite.libelle, COUNT(i) FROM Incident i WHERE i.priorite IS NOT NULL GROUP BY i.priorite.libelle")
    List<Object[]> countGroupByPriorite();

    @Query("SELECT i.application.nom, COUNT(i) FROM Incident i GROUP BY i.application.nom")
    List<Object[]> countGroupByApplication();

    @Query("SELECT i.section.libelle_section, COUNT(i) FROM Incident i WHERE i.section IS NOT NULL GROUP BY i.section.libelle_section")
    List<Object[]> countGroupByCategorie();

    @Query(value = "SELECT TO_CHAR(i.DATE_CREATION, 'YYYY-MM'), COUNT(*) FROM INC_INCIDENT i WHERE i.DATE_CREATION >= ADD_MONTHS(SYSDATE, -12) GROUP BY TO_CHAR(i.DATE_CREATION, 'YYYY-MM') ORDER BY 1", nativeQuery = true)
    List<Object[]> countGroupByMois();
}
