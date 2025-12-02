package org.fsegs.server.controller;

import org.fsegs.server.entity.Epreuve;
import org.fsegs.server.service.EpreuveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/epreuves")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173"})
public class EpreuveController {

    @Autowired
    private EpreuveService epreuveService;

    @GetMapping
    public List<Epreuve> getAllEpreuves() {
        return epreuveService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Epreuve> getEpreuveById(@PathVariable Long id) {
        return epreuveService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Epreuve createEpreuve(@RequestBody Epreuve epreuve) {
        return epreuveService.save(epreuve);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Epreuve> updateEpreuve(@PathVariable Long id, @RequestBody Epreuve epreuve) {
        if (epreuveService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        epreuve.setId(id);
        return ResponseEntity.ok(epreuveService.save(epreuve));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEpreuve(@PathVariable Long id) {
        if (epreuveService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        epreuveService.delete(id);
        return ResponseEntity.noContent().build();
    }
}