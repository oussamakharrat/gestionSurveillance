package org.fsegs.server.controller;

import org.fsegs.server.entity.SeanceExamen;
import org.fsegs.server.repository.SeanceExamenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seances")
@CrossOrigin(origins = "http://localhost:5173")
public class SeanceExamenController {

    @Autowired
    private SeanceExamenRepository seanceExamenRepository;

    @GetMapping
    public List<SeanceExamen> getAllSeances() {
        return seanceExamenRepository.findAll();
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