package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import javax.persistence.*;


@Entity
@Table(name = "INC_PROFIL_AGENT")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ProfilAgent {

    @Id
    @Column(name = "MATRICULE", length = 20)
    private String matricule;


    @Column(name = "PROFIL", length = 1, nullable = false)
    private String profil;

    @Column(name = "DROIT_REOUVERTURE", length = 1, nullable = false)
    private String droitReouverture = "N";

    @Column(name = "ACTIF", length = 1, nullable = false)
    private String actif = "O";
}
