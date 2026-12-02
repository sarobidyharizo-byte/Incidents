package com.example.incident.Service;

import com.example.incident.Exception.ResourceNotFoundException;
import com.example.incident.Model.Application;
import com.example.incident.Model.ResponsableApplication;
import com.example.incident.Model.ResponsableApplicationId;
import com.example.incident.Repository.ApplicationRepository;
import com.example.incident.Repository.ResponsableApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

@org.springframework.stereotype.Service
public class ResponsableApplicationService {

    @Autowired
    private ResponsableApplicationRepository responsableApplicationRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    public List<ResponsableApplication> findAll() {
        return responsableApplicationRepository.findAll();
    }

    public List<ResponsableApplication> findByApplication(String idApplication) {
        return responsableApplicationRepository.findByApplicationIdApplication(idApplication);
    }

    public List<ResponsableApplication> findByMatricule(String matricule) {
        return responsableApplicationRepository.findByMatricule(matricule);
    }

   
    public List<ResponsableApplication> findPerimetreActif(String matricule) {
        return responsableApplicationRepository.findByMatriculeAndDateFinIsNull(matricule);
    }

    public ResponsableApplication create(String idApplication, String matricule) {
        Application app = applicationRepository.findById(idApplication)
                .orElseThrow(() -> new ResourceNotFoundException("Application", idApplication));

        ResponsableApplication ra = new ResponsableApplication();
        ra.setApplication(app);
        ra.setMatricule(matricule);
        ra.setDateDebut(new Date());
        return responsableApplicationRepository.save(ra);
    }

    public ResponsableApplication cloturer(String idApplication, String matricule) {
        ResponsableApplicationId pk = new ResponsableApplicationId();
        pk.setApplication(idApplication);
        pk.setMatricule(matricule);

        ResponsableApplication existing = responsableApplicationRepository.findById(pk)
                .orElseThrow(() -> new ResourceNotFoundException("ResponsableApplication",
                        idApplication + "/" + matricule));
        existing.setDateFin(new Date());
        return responsableApplicationRepository.save(existing);
    }

    public void delete(String idApplication, String matricule) {
        ResponsableApplicationId pk = new ResponsableApplicationId();
        pk.setApplication(idApplication);
        pk.setMatricule(matricule);

        ResponsableApplication existing = responsableApplicationRepository.findById(pk)
                .orElseThrow(() -> new ResourceNotFoundException("ResponsableApplication",
                        idApplication + "/" + matricule));
        responsableApplicationRepository.delete(existing);
    }
}
