package org.fsegs.server.controller;

import org.fsegs.server.entity.Epreuve;
import org.fsegs.server.repository.EpreuveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/epreuves")
@CrossOrigin(origins = "http://localhost:5173")
public class EpreuveController {

    @Autowired
    private EpreuveRepository epreuveRepository;

    @GetMapping
    public List<Epreuve> getAllEpreuves() {
        return epreuveRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Epreuve> getEpreuveById(@PathVariable Long id) {
        return epreuveRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Epreuve createEpreuve(@RequestBody Epreuve epreuve) {
        return epreuveRepository.save(epreuve);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Epreuve> updateEpreuve(@PathVariable Long id, @RequestBody Epreuve epreuve) {
        if (!epreuveRepository.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        epreuve.setId(id);
        return ResponseEntity.ok(epreuveRepository.save(epreuve));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEpreuve(@PathVariable Long id) {
        if (!epreuveRepository.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        epreuveRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}