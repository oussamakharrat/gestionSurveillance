package org.fsegs.server.controller;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.repository.EnseignantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173"})
public class UserController {

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/professors")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Enseignant> getAllProfessors() {
        return enseignantRepository.findAll();
    }

    @PostMapping("/professors")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Enseignant> createProfessor(@RequestBody Enseignant enseignant) {
        // Set default role if not provided
        if (enseignant.getRole() == null) {
            enseignant.setRole("PROFESSOR");
        }

        // Encode password
        enseignant.setPassword(passwordEncoder.encode(enseignant.getPassword()));

        Enseignant saved = enseignantRepository.save(enseignant);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/professors/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Enseignant> updateProfessorRole(@PathVariable Long id, @RequestBody String role) {
        Optional<Enseignant> optionalEnseignant = enseignantRepository.findById(id);
        if (optionalEnseignant.isPresent()) {
            Enseignant enseignant = optionalEnseignant.get();
            enseignant.setRole(role);
            Enseignant saved = enseignantRepository.save(enseignant);
            return ResponseEntity.ok(saved);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/professors/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProfessor(@PathVariable Long id) {
        if (enseignantRepository.existsById(id)) {
            enseignantRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}