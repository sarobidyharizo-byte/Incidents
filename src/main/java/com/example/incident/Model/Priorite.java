package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;

@Entity
@Table(name = "INC_PRIORITE")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Priorite {

    @Id
    @Column(name = "ID_PRIORITE", length = 30)
    private String idPriorite;

    @Column(name = "LIBELLE", length = 50, nullable = false, unique = true)
    private String libelle;

    @Column(name = "NIVEAU", nullable = false, unique = true)
    private Integer niveau;

    @Column(name = "DELAI_CIBLE_HEURES")
    private Integer delaiCibleHeures;
}
