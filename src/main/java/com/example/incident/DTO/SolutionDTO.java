package com.example.incident.DTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class SolutionDTO {

    private String diagnostic;
    private String actionEffectuee;
    private String description;
    private String resultatTest;
    private String commentaireTechnique;
    private String agentMatricule;
}
