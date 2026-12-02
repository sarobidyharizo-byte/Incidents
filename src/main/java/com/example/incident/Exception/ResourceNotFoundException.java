package com.example.incident.Exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String ressource, String id) {
        super(ressource + " introuvable : " + id);
    }
}
