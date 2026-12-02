package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;

@Entity
@Table(name = "INC_SECTION")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Section {

    @Id
    @Column(name = "ID_SECTION", length = 30)
    private String idSection;

    @Column(name = "NOM_SECTION", length = 100)
    private String nom_section;

    @Column(name = "LIBELLE_SECTION", length = 500)
    private String libelle_section;

}
