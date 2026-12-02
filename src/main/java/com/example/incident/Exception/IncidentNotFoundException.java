package com.example.incident.Exception;

public class IncidentNotFoundException extends RuntimeException {
    public IncidentNotFoundException(String id) {
        super("Incident introuvable : " + id);
    }
}
