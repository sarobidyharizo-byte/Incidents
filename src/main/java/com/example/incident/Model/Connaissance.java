package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;


@Entity
@Table(name = "INC_CONNAISSANCE")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Connaissance {

    @Id
    @Column(name = "ID_CONNAISSANCE", length = 30)
    private String idConnaissance;

    @Column(name = "TITRE", length = 200, nullable = false)
    private String titre;

    @Column(name = "PROBLEME", length = 2000)
    private String probleme;

    @Column(name = "CAUSE", length = 2000)
    private String cause;

    @Column(name = "SOLUTION", length = 4000)
    private String solution;

    @Column(name = "MOTS_CLES", length = 500)
    private String motsCles;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_APPLICATION", nullable = false)
    private Application application;

    @Column(name = "ID_INCIDENT_ORIGINE", length = 30)
    private String idIncidentOrigine;

    @Column(name = "NB_RATTACHEMENTS", nullable = false)
    private Integer nbRattachements = 0;

    @Column(name = "ACTIF", length = 1, nullable = false)
    private String actif = "O";

    @Column(name = "DATE_CREATION", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateCreation;

    @Column(name = "DATE_MAJ")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateMaj;

    @PrePersist
    public void prePersist() {
        if (this.dateCreation == null) {
            this.dateCreation = new Date();
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.dateMaj = new Date();
    }
}
