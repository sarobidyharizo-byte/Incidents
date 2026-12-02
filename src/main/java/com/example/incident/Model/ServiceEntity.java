package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;


@Entity
@Table(name = "INC_SERVICE")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ServiceEntity {

    @Id
    @Column(name = "CODE_SERVICE", length = 30)
    private String codeService;

    @Column(name = "LIBELLE", length = 150, nullable = false)
    private String libelle;

    @Column(name = "CODE_DIRECTION", length = 30)
    private String codeDirection;
}
