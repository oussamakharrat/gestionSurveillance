package org.fsegs.server.controller;

import org.fsegs.server.entity.CalendrierExamen;
import org.fsegs.server.service.CalendrierExamenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/calendriers")
@CrossOrigin(origins = "http://localhost:5173")
public class CalendrierExamenController {

    @Autowired
    private CalendrierExamenService calendrierExamenService;

    @GetMapping
    public List<CalendrierExamen> getAllCalendriers() {
        return calendrierExamenService.getAllCalendriers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CalendrierExamen> getCalendrierById(@PathVariable Long id) {
        return calendrierExamenService.getCalendrierById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public CalendrierExamen createCalendrier(@RequestBody CalendrierExamen calendrierExamen) {
        return calendrierExamenService.saveCalendrier(calendrierExamen);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CalendrierExamen> updateCalendrier(@PathVariable Long id, @RequestBody CalendrierExamen calendrierExamen) {
        if (!calendrierExamenService.getCalendrierById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        calendrierExamen.setId(id);
        return ResponseEntity.ok(calendrierExamenService.saveCalendrier(calendrierExamen));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCalendrier(@PathVariable Long id) {
        if (!calendrierExamenService.getCalendrierById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        calendrierExamenService.deleteCalendrier(id);
        return ResponseEntity.noContent().build();
    }
}