package com.example.incident.Exception;

public class TransitionStatutInvalideException extends RuntimeException {
    public TransitionStatutInvalideException(String statutActuel, String statutCible) {
        super("Transition de statut invalide : " + statutActuel + " → " + statutCible);
    }
}
