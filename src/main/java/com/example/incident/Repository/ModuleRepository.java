package com.example.incident.Repository;

import com.example.incident.Model.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ModuleRepository extends JpaRepository<Module, String> {

    List<Module> findByApplicationIdApplication(String idApplication);

    List<Module> findByApplicationIdApplicationAndActif(String idApplication, String actif);

    @Query(value = "SELECT SEQ_MODULE.NEXTVAL FROM DUAL", nativeQuery = true)
    Long getNextSequenceValue();
}
