package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;


@Entity
@Table(name = "INC_RESPONSABLE_APPLICATION")
@IdClass(ResponsableApplicationId.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ResponsableApplication {

    @Id
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_APPLICATION")
    private Application application;

    @Id
    @Column(name = "MATRICULE", length = 20)
    private String matricule;

    @Column(name = "DATE_DEBUT", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateDebut;

    @Column(name = "DATE_FIN")
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateFin;

    @PrePersist
    public void prePersist() {
        if (this.dateDebut == null) {
            this.dateDebut = new Date();
        }
    }
}
