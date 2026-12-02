package com.example.incident.DTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import java.util.Date;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class IncidentUpdateDTO {

    private String objet;
    private String description;
    private Date dateSurvenance;
    private String urgenceDeclarant;
    private String idApplication;
    private String idModule;
    private String idSection;
    private String idPriorite;
    private String idCause;
    private String userMaj;
}
