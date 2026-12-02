package com.example.incident.Repository;

import com.example.incident.Model.Priorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrioriteRepository extends JpaRepository<Priorite, String> {

    List<Priorite> findAllByOrderByNiveauAsc();

    @Query(value = "SELECT SEQ_PRIORITE.NEXTVAL FROM DUAL", nativeQuery = true)
    Long getNextSequenceValue();
}
