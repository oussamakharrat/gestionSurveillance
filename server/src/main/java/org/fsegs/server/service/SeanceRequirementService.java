package org.fsegs.server.service;

import org.fsegs.server.entity.Epreuve;
import org.fsegs.server.entity.SeanceExamen;
import org.fsegs.server.repository.EpreuveRepository;
import org.fsegs.server.repository.SeanceExamenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SeanceRequirementService {

    private final SeanceExamenRepository seanceExamenRepository;
    private final EpreuveRepository epreuveRepository;

    public SeanceRequirementService(SeanceExamenRepository seanceExamenRepository,
                                    EpreuveRepository epreuveRepository) {
        this.seanceExamenRepository = seanceExamenRepository;
        this.epreuveRepository = epreuveRepository;
    }

    @Transactional
    public int recalculateRequirementsForSeance(Long seanceId) {
        SeanceExamen seance = seanceExamenRepository.findById(seanceId)
                .orElseThrow(() -> new IllegalArgumentException("Séance introuvable: " + seanceId));
        return recalculateRequirementsForSeance(seance);
    }

    @Transactional
    public int recalculateRequirementsForSeance(SeanceExamen seance) {
        List<Epreuve> epreuves = epreuveRepository.findBySeanceExamen(seance);
        int totalPaquets = epreuves.stream()
                .mapToInt(epreuve -> Math.max(0, epreuve.getPaquets()))
                .sum();

        int required = (int) Math.ceil(totalPaquets * 1.5);
        seance.setSurveillantsRequis(required);
        seanceExamenRepository.save(seance);
        return required;
    }
}

