package com.example.incident.Exception;

import java.util.List;

public class ChampsObligatoiresException extends RuntimeException {

    private final List<String> champsManquants;

    public ChampsObligatoiresException(List<String> champsManquants) {
        super("Champ(s) obligatoire(s) manquant(s) : " + String.join(", ", champsManquants));
        this.champsManquants = champsManquants;
    }

    public List<String> getChampsManquants() {
        return champsManquants;
    }
}
