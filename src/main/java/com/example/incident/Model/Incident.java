package com.example.incident.Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;


@Entity
@Table(name = "INC_INCIDENT")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Incident {

    @Id
    @Column(name = "ID_INCIDENT", length = 30)
    private String idIncident;

   
    @Column(name = "NUMERO_INCIDENT", length = 20, nullable = false, unique = true)
    private String numeroIncident;

    @Column(name = "OBJET", length = 200, nullable = false)
    private String objet;

    @Column(name = "DESCRIPTION", length = 4000, nullable = false)
    private String description;

    @Column(name = "DATE_SURVENANCE", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateSurvenance;

    @Column(name = "DATE_CREATION", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateCreation;

    
    @Column(name = "DECLARANT_MATRICULE", length = 20, nullable = false)
    private String declarantMatricule;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "SERVICE_CODE", nullable = false)
    private ServiceEntity service;

    
    @Column(name = "URGENCE_DECLARANT", length = 1, nullable = false)
    private String urgenceDeclarant;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_APPLICATION", nullable = false)
    private Application application;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_MODULE")
    private Module module;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_SECTION")
    private Section section;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_PRIORITE")
    private Priorite priorite;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "CODE_STATUT", nullable = false)
    private Statut statut;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_CAUSE")
    private Cause cause;

    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_INCIDENT_PARENT")
    @JsonIgnoreProperties({"incidentParent"})
    private Incident incidentParent;

   
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_CONNAISSANCE")
    private Connaissance connaissance;

    
    @Column(name = "AGENT_TRAITEMENT", length = 20)
    private String agentTraitement;

    @Column(name = "DATE_RESOLUTION")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateResolution;

    @Column(name = "DATE_CLOTURE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateCloture;

    @Column(name = "MOTIF_REOUVERTURE", length = 1000)
    private String motifReouverture;

    @Column(name = "USER_INSERT", length = 20)
    private String userInsert;

    @Column(name = "DATE_INSERT", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateInsert;

    @Column(name = "USER_MAJ", length = 20)
    private String userMaj;

    @Column(name = "DATE_MAJ")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateMaj;

    @PrePersist
    public void prePersist() {
        Date now = new Date();
        if (this.dateCreation == null) {
            this.dateCreation = now;
        }
        if (this.dateInsert == null) {
            this.dateInsert = now;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.dateMaj = new Date();
    }
}
