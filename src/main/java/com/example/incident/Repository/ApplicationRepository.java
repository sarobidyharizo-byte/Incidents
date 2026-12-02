package com.example.incident.Repository;

import com.example.incident.Model.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, String> {

    Optional<Application> findByCode(String code);

    List<Application> findByActif(String actif);

    List<Application> findBySectionIdSection(String idSection);

    List<Application> findBySectionIdSectionAndActif(String idSection, String actif);

    @Query(value = "SELECT SEQ_APPLICATION.NEXTVAL FROM DUAL", nativeQuery = true)
    Long getNextSequenceValue();
}
