package com.example.incident.Repository;

import com.example.incident.Model.ResponsableApplication;
import com.example.incident.Model.ResponsableApplicationId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResponsableApplicationRepository
        extends JpaRepository<ResponsableApplication, ResponsableApplicationId> {

    List<ResponsableApplication> findByApplicationIdApplication(String idApplication);

    List<ResponsableApplication> findByMatricule(String matricule);

    List<ResponsableApplication> findByMatriculeAndDateFinIsNull(String matricule);
}
