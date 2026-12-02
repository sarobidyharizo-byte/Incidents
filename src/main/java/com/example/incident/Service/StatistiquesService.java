package com.example.incident.Service;

import com.example.incident.DTO.StatistiquesDTO;
import com.example.incident.Repository.IncidentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatistiquesService {

    @Autowired
    private IncidentRepository incidentRepository;

    public StatistiquesDTO getStatistiquesGlobales() {
        StatistiquesDTO dto = new StatistiquesDTO();
        
        long total = incidentRepository.count();
        dto.setTotalIncidents(total);
        
        long resolus = incidentRepository.countByStatutCodeStatut("RESOLU");
        long clotures = incidentRepository.countByStatutCodeStatut("CLOTURE");
        
        dto.setIncidentsNouveaux(incidentRepository.countByStatutCodeStatut("NOUVEAU"));
        dto.setIncidentsEnCours(incidentRepository.countByStatutCodeStatut("EN_COURS"));
        dto.setIncidentsResolus(resolus);
        dto.setIncidentsClotures(clotures);
        
        // priorite >= 3 (haute ou critique)
        dto.setIncidentsCritiques(incidentRepository.countByPrioriteNiveauGreaterThanEqual(3));
        
        dto.setParStatut(convertListToMap(incidentRepository.countGroupByStatut()));
        dto.setParPriorite(convertListToMap(incidentRepository.countGroupByPriorite()));
        dto.setParApplication(convertListToMap(incidentRepository.countGroupByApplication()));
        dto.setParCategorie(convertListToMap(incidentRepository.countGroupByCategorie()));
        dto.setParMois(convertListToMap(incidentRepository.countGroupByMois()));
        
        if (total > 0) {
            double taux = (double) (resolus + clotures) / total * 100.0;
            dto.setTauxResolution(Math.round(taux * 100.0) / 100.0);
        } else {
            dto.setTauxResolution(0.0);
        }
        
        dto.setIncidentsRecents(incidentRepository.findTop10ByOrderByDateCreationDesc());
        
        return dto;
    }

    public StatistiquesDTO getStatistiquesParApplication(String idApplication) {
        StatistiquesDTO dto = new StatistiquesDTO();
        
        long total = incidentRepository.countByApplicationIdApplication(idApplication);
        dto.setTotalIncidents(total);
        
        long resolus = incidentRepository.countByApplicationIdApplicationAndStatutCodeStatut(idApplication, "RESOLU");
        long clotures = incidentRepository.countByApplicationIdApplicationAndStatutCodeStatut(idApplication, "CLOTURE");
        
        dto.setIncidentsNouveaux(incidentRepository.countByApplicationIdApplicationAndStatutCodeStatut(idApplication, "NOUVEAU"));
        dto.setIncidentsEnCours(incidentRepository.countByApplicationIdApplicationAndStatutCodeStatut(idApplication, "EN_COURS"));
        dto.setIncidentsResolus(resolus);
        dto.setIncidentsClotures(clotures);
        
        if (total > 0) {
            double taux = (double) (resolus + clotures) / total * 100.0;
            dto.setTauxResolution(Math.round(taux * 100.0) / 100.0);
        } else {
            dto.setTauxResolution(0.0);
        }
        
        // Other stats may require specific queries or can be left null/empty for per-application scope if not specified
        
        return dto;
    }

    private Map<String, Long> convertListToMap(List<Object[]> list) {
        Map<String, Long> map = new HashMap<>();
        for (Object[] result : list) {
            if (result[0] != null && result[1] != null) {
                map.put(String.valueOf(result[0]), ((Number) result[1]).longValue());
            }
        }
        return map;
    }
}
