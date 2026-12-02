package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;

@Entity
@Table(name = "INC_MODULE")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Module {

    @Id
    @Column(name = "ID_MODULE", length = 30)
    private String idModule;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ID_APPLICATION", nullable = false)
    private Application application;

    @Column(name = "CODE", length = 30, nullable = false)
    private String code;

    @Column(name = "LIBELLE", length = 100, nullable = false)
    private String libelle;

    @Column(name = "ACTIF", length = 1, nullable = false)
    private String actif = "O";
}
