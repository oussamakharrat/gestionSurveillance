package org.fsegs.server.validation;

import org.fsegs.server.entity.Voeu;
import org.springframework.stereotype.Component;

@Component
public class VoeuValidator {

    public void validateVoeu(Voeu voeu) {
        if (voeu.getEnseignant() == null) {
            throw new IllegalArgumentException("Enseignant is required");
        }
        if (voeu.getSeanceExamen() == null) {
            throw new IllegalArgumentException("SeanceExamen is required");
        }
        if (voeu.getPriorite() < 1 || voeu.getPriorite() > 3) {
            throw new IllegalArgumentException("Priorite must be between 1 and 3");
        }
    }
}