package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;

@Entity
@Table(name = "INC_STATUT")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Statut {

    @Id
    @Column(name = "CODE_STATUT", length = 20)
    private String codeStatut;

    @Column(name = "LIBELLE", length = 50, nullable = false)
    private String libelle;

    @Column(name = "ORDRE", nullable = false)
    private Integer ordre;

    @Column(name = "EST_FINAL", length = 1, nullable = false)
    private String estFinal = "N";
}
