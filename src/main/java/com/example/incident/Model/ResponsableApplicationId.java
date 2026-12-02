package com.example.incident.Model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ResponsableApplicationId implements Serializable {

    private static final long serialVersionUID = 1L;

    private String application;   
    private String matricule;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ResponsableApplicationId that = (ResponsableApplicationId) o;
        return Objects.equals(application, that.application) &&
               Objects.equals(matricule, that.matricule);
    }

    @Override
    public int hashCode() {
        return Objects.hash(application, matricule);
    }
}
