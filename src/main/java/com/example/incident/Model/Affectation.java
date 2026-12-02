package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "INC_AFFECTATION")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Affectation {

    @Id
    @Column(name = "ID_AFFECTATION", length = 30)
    private String idAffectation;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_INCIDENT", nullable = false)
    private Incident incident;

    @Column(name = "AGENT_MATRICULE", length = 20, nullable = false)
    private String agentMatricule;

    @Column(name = "AFFECTE_PAR", length = 20, nullable = false)
    private String affectePar;

    @Column(name = "DATE_AFFECTATION", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateAffectation;

    @Column(name = "DATE_FIN")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateFin;

    @Column(name = "MOTIF", length = 500)
    private String motif;

    @PrePersist
    public void prePersist() {
        if (this.dateAffectation == null) {
            this.dateAffectation = new Date();
        }
    }
}
