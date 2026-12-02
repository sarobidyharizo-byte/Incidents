package com.example.incident.DTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import java.util.Date;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ReouvertureDTO {

    private String motifReouverture;
    private String matricule;
    private String commentaire;
    private Date dateReapparition;
    private String descriptionNouveauProbleme;
}
