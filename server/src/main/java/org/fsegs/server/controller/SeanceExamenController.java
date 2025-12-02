package org.fsegs.server.controller;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.entity.SeanceExamen;
import org.fsegs.server.repository.EnseignantRepository;
import org.fsegs.server.repository.SeanceExamenRepository;
import org.fsegs.server.service.SeanceAvailabilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/seances")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173"})
public class SeanceExamenController {

    @Autowired
    private SeanceExamenRepository seanceExamenRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private SeanceAvailabilityService seanceAvailabilityService;

    @GetMapping
    public List<SeanceExamen> getAllSeances() {
        return seanceExamenRepository.findAll();
    }

    /**
     * Get only available (non-saturated) séances for the authenticated professor
     */
    @GetMapping("/available")
    public List<SeanceExamen> getAvailableSeances() {
        List<SeanceExamen> allSeances = seanceExamenRepository.findAll();
        return seanceAvailabilityService.filterAvailableSeances(allSeances);
    }

    /**
     * Get séance with availability information
     */
    @GetMapping("/{id}/availability")
    public ResponseEntity<Map<String, Object>> getSeanceAvailability(@PathVariable Long id) {
        Optional<SeanceExamen> seanceOpt = seanceExamenRepository.findById(id);
        if (seanceOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        SeanceExamen seance = seanceOpt.get();
        Map<String, Object> response = new HashMap<>();
        response.put("seance", seance);
        response.put("isSaturated", seanceAvailabilityService.isSeanceSaturated(seance));
        response.put("availableSpots", seanceAvailabilityService.getAvailableSpots(seance));
        response.put("surveillantsRequis", seance.getSurveillantsRequis());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SeanceExamen> getSeanceById(@PathVariable Long id) {
        return seanceExamenRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public SeanceExamen createSeance(@RequestBody SeanceExamen seanceExamen) {
        return seanceExamenRepository.save(seanceExamen);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SeanceExamen> updateSeance(@PathVariable Long id, @RequestBody SeanceExamen seanceExamen) {
        if (!seanceExamenRepository.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        seanceExamen.setId(id);
        return ResponseEntity.ok(seanceExamenRepository.save(seanceExamen));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSeance(@PathVariable Long id) {
        if (!seanceExamenRepository.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        seanceExamenRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}