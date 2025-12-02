package org.fsegs.server.service;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.entity.SeanceExamen;
import org.fsegs.server.entity.Voeu;
import org.fsegs.server.repository.EnseignantRepository;
import org.fsegs.server.repository.SeanceExamenRepository;
import org.fsegs.server.repository.VoeuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

@Service
public class SurveillanceAssignmentService {

    @Autowired
    private SeanceExamenRepository seanceExamenRepository;

    @Autowired
    private VoeuRepository voeuRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Transactional
    public void assignSurveillants() {
        List<SeanceExamen> seances = seanceExamenRepository.findAll();

        for (SeanceExamen seance : seances) {
            List<Voeu> voeuxForSeance = voeuRepository.findBySeanceExamenOrderByPrioriteAsc(seance);

            int required = seance.getSurveillantsRequis();
            HashSet<Enseignant> assignedEnseignants = new HashSet<>();

            for (Voeu voeu : voeuxForSeance) {
                Enseignant enseignant = voeu.getEnseignant();
                boolean available = isAvailableOnDay(enseignant, seance.getDateHeure());

                if (available && assignedEnseignants.size() < required) {
                    assignedEnseignants.add(enseignant);
                    voeu.setStatus(Voeu.VoeuStatus.APPROVED);
                    // Increment chargeEnseignement for surveillance workload
                    enseignant.setChargeEnseignement(enseignant.getChargeEnseignement() + 1);
                    enseignantRepository.save(enseignant);
                } else {
                    voeu.setStatus(Voeu.VoeuStatus.REJECTED);
                }
            }

            voeuRepository.saveAll(voeuxForSeance);
            seance.setSurveillants(assignedEnseignants);
            seanceExamenRepository.save(seance);
        }
    }

    @Transactional
    public void releaseSurveillant(Long seanceId, Long enseignantId) {
        SeanceExamen seance = seanceExamenRepository.findById(seanceId)
            .orElseThrow(() -> new RuntimeException("Seance not found"));
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
            .orElseThrow(() -> new RuntimeException("Enseignant not found"));

        // Find the voeu for this assignment
        Voeu voeu = voeuRepository.findByEnseignantAndSeanceExamen(enseignant, seance)
                .orElse(null);
        
        if (voeu != null && voeu.getStatus() == Voeu.VoeuStatus.APPROVED) {
            // Set status back to PENDING
            voeu.setStatus(Voeu.VoeuStatus.PENDING);
            voeuRepository.save(voeu);

            // Remove from seance's surveillants
            seance.getSurveillants().remove(enseignant);
            seanceExamenRepository.save(seance);

            // Decrement chargeEnseignement (assuming it tracks surveillance workload)
            enseignant.setChargeEnseignement(enseignant.getChargeEnseignement() - 1);
            enseignantRepository.save(enseignant);
        }
    }

    private boolean isAvailableOnDay(Enseignant enseignant, LocalDateTime dateTime) {
        if (enseignant.getJoursIndisponibles() == null || enseignant.getJoursIndisponibles().isEmpty()) {
            return true; // Available if no unavailable days specified
        }

        DayOfWeek sessionDay = dateTime.getDayOfWeek();
        String[] unavailableDays = enseignant.getJoursIndisponibles().split(",");

        return Arrays.stream(unavailableDays)
            .map(String::trim)
            .map(String::toUpperCase)
            .noneMatch(day -> day.equals(sessionDay.name()));
    }
}