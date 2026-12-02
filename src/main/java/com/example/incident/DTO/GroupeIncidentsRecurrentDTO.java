package com.example.incident.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class GroupeIncidentsRecurrentDTO {

    private int nombreIncidents;
    private double similariteMoyenne;
    private String objetReference;
    private String descriptionReference;
    private List<IncidentRecurrenceDTO> incidents;
}
