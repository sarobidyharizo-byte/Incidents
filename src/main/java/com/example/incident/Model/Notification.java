package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "INC_NOTIFICATION")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Notification {

    @Id
    @Column(name = "ID_NOTIFICATION", length = 30)
    private String idNotification;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_INCIDENT", nullable = false)
    private Incident incident;

    @Column(name = "DESTINATAIRE_MATRICULE", length = 20, nullable = false)
    private String destinataireMatricule;

    @Column(name = "EVENEMENT", length = 30, nullable = false)
    private String evenement;

    @Column(name = "MESSAGE", length = 1000, nullable = false)
    private String message;

    /** LUCY ou MAIL */
    @Column(name = "CANAL", length = 10, nullable = false)
    private String canal;

    @Column(name = "DATE_ENVOI", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateEnvoi;

    @Column(name = "LUE", length = 1, nullable = false)
    private String lue = "N";

    @PrePersist
    public void prePersist() {
        if (this.dateEnvoi == null) {
            this.dateEnvoi = new Date();
        }
    }
}
