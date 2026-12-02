package com.example.incident.DTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AffectationDTO {

    private String agentMatricule;
    private String affectePar;
    private String motif;
}
