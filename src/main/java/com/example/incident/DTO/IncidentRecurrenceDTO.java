package com.example.incident.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class IncidentRecurrenceDTO {

    private String type;
    private double similarite;
    private String idIncident;
    private String numeroIncident;
    private String objet;
    private String description;
    private String idApplication;
    private String nomApplication;
    private String idConnaissance;
    private String titreConnaissance;
    private String cause;
    private String diagnostic;
    private String actionEffectuee;
    private String descriptionSolution;
    private String resultatTest;
    private String commentaireTechnique;
    private String recommandation;
}
