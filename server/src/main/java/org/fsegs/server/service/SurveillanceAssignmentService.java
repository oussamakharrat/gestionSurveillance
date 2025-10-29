package org.fsegs.server.service;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.entity.SeanceExamen;
import org.fsegs.server.entity.Voeu;
import org.fsegs.server.repository.EnseignantRepository;
import org.fsegs.server.repository.SeanceExamenRepository;
import org.fsegs.server.repository.VoeuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SurveillanceAssignmentService {

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private SeanceExamenRepository seanceExamenRepository;

    @Autowired
    private VoeuRepository voeuRepository;

    public void assignSurveillants() {
        List<SeanceExamen> seances = seanceExamenRepository.findAll();

        for (SeanceExamen seance : seances) {
            List<Voeu> voeuxForSeance = voeuRepository.findAll().stream()
                .filter(v -> v.getSeanceExamen().getId().equals(seance.getId()))
                .sorted((v1, v2) -> Integer.compare(v1.getPriorite(), v2.getPriorite()))
                .collect(Collectors.toList());

            int required = seance.getSurveillantsRequis();
            List<Enseignant> assigned = voeuxForSeance.stream()
                .limit(required)
                .map(Voeu::getEnseignant)
                .collect(Collectors.toList());

            seance.setSurveillants(new java.util.HashSet<>(assigned));
            seanceExamenRepository.save(seance);
        }
    }
}