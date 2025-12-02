package org.fsegs.server.service;

import org.fsegs.server.entity.Epreuve;
import org.fsegs.server.entity.SeanceExamen;
import org.fsegs.server.repository.EpreuveRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class EpreuveService {

    private final EpreuveRepository epreuveRepository;
    private final SeanceRequirementService seanceRequirementService;

    public EpreuveService(EpreuveRepository epreuveRepository,
                          SeanceRequirementService seanceRequirementService) {
        this.epreuveRepository = epreuveRepository;
        this.seanceRequirementService = seanceRequirementService;
    }

    @Transactional
    public Epreuve save(Epreuve epreuve) {
        SeanceExamen previousSeance = null;
        if (epreuve.getId() != null) {
            previousSeance = epreuveRepository.findById(epreuve.getId())
                    .map(Epreuve::getSeanceExamen)
                    .orElse(null);
        }

        Epreuve saved = epreuveRepository.save(epreuve);

        if (previousSeance != null && (saved.getSeanceExamen() == null
                || !previousSeance.getId().equals(saved.getSeanceExamen().getId()))) {
            seanceRequirementService.recalculateRequirementsForSeance(previousSeance);
        }

        if (saved.getSeanceExamen() != null) {
            seanceRequirementService.recalculateRequirementsForSeance(saved.getSeanceExamen());
        }

        return saved;
    }

    @Transactional(readOnly = true)
    public Optional<Epreuve> findById(Long id) {
        return epreuveRepository.findById(id);
    }

    @Transactional
    public void delete(Long id) {
        Epreuve existing = epreuveRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Épreuve introuvable: " + id));
        SeanceExamen seance = existing.getSeanceExamen();
        epreuveRepository.delete(existing);
        if (seance != null) {
            seanceRequirementService.recalculateRequirementsForSeance(seance);
        }
    }

    @Transactional(readOnly = true)
    public java.util.List<Epreuve> findAll() {
        return epreuveRepository.findAll();
    }
}

