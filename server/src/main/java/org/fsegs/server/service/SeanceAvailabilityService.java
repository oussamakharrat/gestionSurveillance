package org.fsegs.server.service;

import org.fsegs.server.entity.SeanceExamen;
import org.fsegs.server.repository.VoeuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SeanceAvailabilityService {

    @Autowired
    private VoeuRepository voeuRepository;

    /**
     * Check if a séance is saturated (all required surveillants have been assigned)
     * A séance is saturated if: count of voeux >= surveillantsRequis
     */
    public boolean isSeanceSaturated(SeanceExamen seance) {
        if (seance == null) {
            return true;
        }

        long countVoeux = voeuRepository.countBySeanceExamen(seance);
        return countVoeux >= seance.getSurveillantsRequis();
    }

    /**
     * Get the number of available spots in a séance
     */
    public int getAvailableSpots(SeanceExamen seance) {
        if (seance == null) {
            return 0;
        }

        long countVoeux = voeuRepository.countBySeanceExamen(seance);
        return Math.max(0, seance.getSurveillantsRequis() - (int) countVoeux);
    }

    /**
     * Filter séances to return only available (non-saturated) ones
     */
    public List<SeanceExamen> filterAvailableSeances(List<SeanceExamen> seances) {
        return seances.stream()
                .filter(seance -> !isSeanceSaturated(seance))
                .collect(Collectors.toList());
    }
}

