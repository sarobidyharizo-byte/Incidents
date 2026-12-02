package com.example.incident.DTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import java.util.Date;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class IncidentRechercheDTO {

    private String numero;
    private String codeStatut;
    private String idApplication;
    private String declarantMatricule;
    private String serviceCode;
    private Date dateDebut;
    private Date dateFin;
}
