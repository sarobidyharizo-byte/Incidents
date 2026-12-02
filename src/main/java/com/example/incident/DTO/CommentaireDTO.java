package com.example.incident.DTO;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CommentaireDTO {

    private String auteurMatricule;
    private String texte;
    private String interne;
}
