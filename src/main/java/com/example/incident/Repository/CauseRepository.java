package com.example.incident.Repository;

import com.example.incident.Model.Cause;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CauseRepository extends JpaRepository<Cause, String> {

    @Query(value = "SELECT SEQ_CAUSE.NEXTVAL FROM DUAL", nativeQuery = true)
    Long getNextSequenceValue();
}
