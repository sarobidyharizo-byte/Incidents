package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;


@Entity
@Table(name = "INC_SOLUTION")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Solution {

    @Id
    @Column(name = "ID_SOLUTION", length = 30)
    private String idSolution;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_INCIDENT", nullable = false, unique = true)
    private Incident incident;

    @Column(name = "DIAGNOSTIC", length = 2000)
    private String diagnostic;

    @Column(name = "ACTION_EFFECTUEE", length = 2000)
    private String actionEffectuee;

    @Column(name = "DESCRIPTION", length = 4000, nullable = false)
    private String description;

    @Column(name = "RESULTAT_TEST", length = 2000)
    private String resultatTest;

    @Column(name = "COMMENTAIRE_TECHNIQUE", length = 2000)
    private String commentaireTechnique;

    @Column(name = "AGENT_MATRICULE", length = 20, nullable = false)
    private String agentMatricule;

    @Column(name = "DATE_CREATION", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateCreation;

    @PrePersist
    public void prePersist() {
        if (this.dateCreation == null) {
            this.dateCreation = new Date();
        }
    }
}
