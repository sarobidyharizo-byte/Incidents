package com.example.incident.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class NotificationLucyRequest {

    private String titre;
    private String contenu;
    private String[] destinataire;
}