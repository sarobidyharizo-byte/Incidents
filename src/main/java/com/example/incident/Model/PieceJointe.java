package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonIgnore;


@Entity
@Table(name = "INC_PIECE_JOINTE")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PieceJointe {

    @Id
    @Column(name = "ID_PIECE_JOINTE", length = 30)
    @JsonIgnore
    private String idPieceJointe;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_INCIDENT", nullable = false)
    private Incident incident;

    @Column(name = "NOM_FICHIER", length = 255, nullable = false)
    private String nomFichier;

    @Column(name = "TYPE_MIME", length = 100)
    private String typeMime;

    @Column(name = "TAILLE")
    private Long taille;

    @Lob
    @Column(name = "CONTENU", nullable = false)
    private byte[] contenu;

    @Column(name = "AUTEUR_MATRICULE", length = 20, nullable = false)
    private String auteurMatricule;

    @Column(name = "DATE_INSERT", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateInsert;

    @PrePersist
    public void prePersist() {
        if (this.dateInsert == null) {
            this.dateInsert = new Date();
        }
    }
}
