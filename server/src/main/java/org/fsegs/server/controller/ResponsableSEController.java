package org.fsegs.server.controller;

import org.fsegs.server.entity.ResponsableSE;
import org.fsegs.server.repository.ResponsableSERepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/responsables")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173"})
public class ResponsableSEController {

    @Autowired
    private ResponsableSERepository responsableSERepository;

    @GetMapping
    public List<ResponsableSE> getAllResponsables() {
        return responsableSERepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponsableSE> getResponsableById(@PathVariable Long id) {
        return responsableSERepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponsableSE createResponsable(@RequestBody ResponsableSE responsableSE) {
        return responsableSERepository.save(responsableSE);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponsableSE> updateResponsable(@PathVariable Long id, @RequestBody ResponsableSE responsableSE) {
        if (!responsableSERepository.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        responsableSE.setId(id);
        return ResponseEntity.ok(responsableSERepository.save(responsableSE));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResponsable(@PathVariable Long id) {
        if (!responsableSERepository.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        responsableSERepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}