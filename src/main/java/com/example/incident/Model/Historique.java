package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;


@Entity
@Table(name = "INC_HISTORIQUE")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Historique {

    @Id
    @Column(name = "ID_HISTORIQUE", length = 30)
    private String idHistorique;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_INCIDENT", nullable = false)
    private Incident incident;

    @Column(name = "DATE_HEURE", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateHeure;

    @Column(name = "MATRICULE", length = 20, nullable = false)
    private String matricule;

    @Column(name = "ACTION", length = 30, nullable = false)
    private String action;

    @Column(name = "CHAMP", length = 50)
    private String champ;

    @Column(name = "ANCIENNE_VALEUR", length = 1000)
    private String ancienneValeur;

    @Column(name = "NOUVELLE_VALEUR", length = 1000)
    private String nouvelleValeur;

    @PrePersist
    public void prePersist() {
        if (this.dateHeure == null) {
            this.dateHeure = new Date();
        }
    }
}
