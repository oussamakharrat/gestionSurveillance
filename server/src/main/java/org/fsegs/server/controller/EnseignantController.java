package org.fsegs.server.controller;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.repository.EnseignantRepository;
import org.fsegs.server.service.ChargeSurveillanceService;
import org.fsegs.server.service.PdfService;
import org.fsegs.server.service.VoeuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/enseignants")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173"})
public class EnseignantController {

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private PdfService pdfService;

    @Autowired
    private ChargeSurveillanceService chargeSurveillanceService;

    @Autowired
    private VoeuService voeuService;

    @GetMapping
    public List<Enseignant> getAllEnseignants() {
        return enseignantRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Enseignant> getEnseignantById(@PathVariable Long id) {
        return enseignantRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Enseignant createEnseignant(@RequestBody Enseignant enseignant) {
        return enseignantRepository.save(enseignant);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Enseignant> updateEnseignant(@PathVariable Long id, @RequestBody Enseignant enseignant) {
        if (!enseignantRepository.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        enseignant.setId(id);
        return ResponseEntity.ok(enseignantRepository.save(enseignant));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnseignant(@PathVariable Long id) {
        if (!enseignantRepository.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        enseignantRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/teachers-pdf")
    public ResponseEntity<byte[]> getTeachersPdf() {
        byte[] pdfBytes = pdfService.generateTeachersPdf();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "teachers.pdf");
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }

    @GetMapping("/me")
    public ResponseEntity<Enseignant> getCurrentEnseignant() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String currentUserEmail = authentication.getName();

            Optional<Enseignant> currentUser = enseignantRepository.findByEmail(currentUserEmail);
            if (currentUser.isPresent()) {
                return ResponseEntity.ok(currentUser.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        }

        return ResponseEntity.status(401).build();
    }

    /**
     * Get current professor with charge de surveillance information
     */
    @GetMapping("/me/charge-surveillance")
    public ResponseEntity<Map<String, Object>> getCurrentEnseignantWithCharge() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }

        String currentUserEmail = authentication.getName();
        // Try to load with matieres, fallback to regular findByEmail
        Optional<Enseignant> currentUserOpt = enseignantRepository.getEnseignantWithMatieresBy(currentUserEmail);
        if (currentUserOpt.isEmpty()) {
            currentUserOpt = enseignantRepository.findByEmail(currentUserEmail);
        }
        
        if (currentUserOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Enseignant enseignant = currentUserOpt.get();
        int chargeSurveillance = chargeSurveillanceService.calculateChargeSurveillance(enseignant);

        long voeuxActifs = voeuService.countByStatuses(enseignant, java.util.List.of(
                org.fsegs.server.entity.Voeu.VoeuStatus.PENDING,
                org.fsegs.server.entity.Voeu.VoeuStatus.APPROVED
        ));

        Map<String, Object> response = new HashMap<>();
        response.put("enseignant", enseignant);
        response.put("chargeSurveillance", chargeSurveillance);
        response.put("chargeEnseignement", enseignant.getChargeEnseignement());
        response.put("voeuxActifs", voeuxActifs);

        return ResponseEntity.ok(response);
    }
}