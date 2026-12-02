package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;

@Entity
@Table(name = "INC_CAUSE")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Cause {

    @Id
    @Column(name = "ID_CAUSE", length = 30)
    private String idCause;

    @Column(name = "LIBELLE", length = 100, nullable = false, unique = true)
    private String libelle;

    @Column(name = "DESCRIPTION", length = 500)
    private String description;
}
