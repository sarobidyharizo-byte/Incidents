package com.example.incident.Repository;

import com.example.incident.Model.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SectionRepository extends JpaRepository<Section, String> {

    @Query(value = "SELECT SEQ_SECTION.NEXTVAL FROM DUAL", nativeQuery = true)
Long getNextSequenceValue();

}
