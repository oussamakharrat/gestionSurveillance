package org.fsegs.server.controller;

import org.fsegs.server.service.SurveillanceAssignmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/surveillance")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173"})
public class SurveillanceController {

    @Autowired
    private SurveillanceAssignmentService surveillanceAssignmentService;

    @PostMapping("/assign")
    public ResponseEntity<String> assignSurveillants() {
        try {
            surveillanceAssignmentService.assignSurveillants();
            return ResponseEntity.ok("Surveillants assigned successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error assigning surveillants: " + e.getMessage());
        }
    }

    @PostMapping("/release")
    public ResponseEntity<String> releaseSurveillant(@RequestParam Long seanceId, @RequestParam Long enseignantId) {
        try {
            surveillanceAssignmentService.releaseSurveillant(seanceId, enseignantId);
            return ResponseEntity.ok("Surveillant released successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error releasing surveillant: " + e.getMessage());
        }
    }
}