package org.fsegs.server.controller;

import org.fsegs.server.entity.Voeu;
import org.fsegs.server.service.VoeuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/voeux")
@CrossOrigin(origins = "http://localhost:5173")
public class VoeuController {

    @Autowired
    private VoeuService voeuService;

    @GetMapping
    public List<Voeu> getAllVoeux() {
        return voeuService.getAllVoeux();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Voeu> getVoeuById(@PathVariable Long id) {
        return voeuService.getVoeuById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Voeu createVoeu(@RequestBody Voeu voeu) {
        return voeuService.saveVoeu(voeu);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Voeu> updateVoeu(@PathVariable Long id, @RequestBody Voeu voeu) {
        if (!voeuService.getVoeuById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        voeu.setId(id);
        return ResponseEntity.ok(voeuService.saveVoeu(voeu));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVoeu(@PathVariable Long id) {
        if (!voeuService.getVoeuById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        voeuService.deleteVoeu(id);
        return ResponseEntity.noContent().build();
    }
}