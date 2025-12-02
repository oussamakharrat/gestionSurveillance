package org.fsegs.server.controller;

import org.fsegs.server.entity.Matiere;
import org.fsegs.server.repository.MatiereRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matieres")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173"})
public class MatiereController {

    @Autowired
    private MatiereRepository matiereRepository;

    @GetMapping
    public List<Matiere> getAllMatieres() {
        return matiereRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Matiere> getMatiereById(@PathVariable Long id) {
        return matiereRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Matiere createMatiere(@RequestBody Matiere matiere) {
        return matiereRepository.save(matiere);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Matiere> updateMatiere(@PathVariable Long id, @RequestBody Matiere matiere) {
        if (!matiereRepository.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        matiere.setId(id);
        return ResponseEntity.ok(matiereRepository.save(matiere));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMatiere(@PathVariable Long id) {
        if (!matiereRepository.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        matiereRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}