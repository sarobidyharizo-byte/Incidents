package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "INC_COMMENTAIRE")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Commentaire {

    @Id
    @Column(name = "ID_COMMENTAIRE", length = 30)
    private String idCommentaire;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_INCIDENT", nullable = false)
    private Incident incident;

    @Column(name = "AUTEUR_MATRICULE", length = 20, nullable = false)
    private String auteurMatricule;

    @Column(name = "TEXTE", length = 4000, nullable = false)
    private String texte;

    /** O = commentaire interne (invisible au déclarant) */
    @Column(name = "INTERNE", length = 1, nullable = false)
    private String interne = "N";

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
