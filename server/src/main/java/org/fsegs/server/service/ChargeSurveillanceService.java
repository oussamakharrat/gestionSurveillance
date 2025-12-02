package org.fsegs.server.service;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.entity.Epreuve;
import org.fsegs.server.entity.Matiere;
import org.fsegs.server.repository.EpreuveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ChargeSurveillanceService {

    @Autowired
    private EpreuveRepository epreuveRepository;

    /**
     * Calculate charge de surveillance for a professor
     * Uses the grade's chargeSurveillance value
     * If grade is not set, falls back to formula: (chargeEnseignement * 1.5)
     */
    public int calculateChargeSurveillance(Enseignant enseignant) {
        // Use grade's chargeSurveillance if available
        if (enseignant.getGrade() != null) {
            return enseignant.getGrade().getChargeSurveillance();
        }
        
        // Fallback to calculation if no grade is set
        int chargeEnseignement = enseignant.getChargeEnseignement();
        double chargeSurveillance = chargeEnseignement * 1.5;
        return Math.max(0, (int) Math.round(chargeSurveillance));
    }

    /**
     * Count the number of distinct séances (seanceExamen) for professor's matieres
     * Each epreuve is in a seanceExamen, so we count distinct seanceExamen
     */
    private int countSeancesForMatieres(Set<Matiere> matieres) {
        if (matieres == null || matieres.isEmpty()) {
            return 0;
        }
        
        List<Long> matiereIds = matieres.stream()
                .map(Matiere::getId)
                .collect(Collectors.toList());
        
        return epreuveRepository.findDistinctSeanceIdsByMatiereIds(matiereIds).size();
    }
}

