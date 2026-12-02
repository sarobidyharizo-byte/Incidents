package com.example.incident.DTO;

import com.example.incident.Model.Incident;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StatistiquesDTO {
    private long totalIncidents;
    private long incidentsNouveaux;
    private long incidentsEnCours;
    private long incidentsResolus;
    private long incidentsClotures;
    private long incidentsCritiques;
    private Map<String, Long> parStatut;
    private Map<String, Long> parPriorite;
    private Map<String, Long> parApplication;
    private Map<String, Long> parCategorie;
    private Map<String, Long> parMois;
    private double tauxResolution;
    private List<Incident> incidentsRecents;
}
