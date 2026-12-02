package com.example.incident.DTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import java.util.Date;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class IncidentCreateDTO {

    // === Obligatoires ===
    private String objet;
    private String description;
    private Date dateSurvenance;
    private String declarantMatricule;
    private String serviceCode;
    private String urgenceDeclarant;       // B / G / M
    private String idApplication;
    private String idSection;
    private String idPriorite;

    // === Optionnels ===
    private String idModule;

}
