package org.fsegs.server.controller;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.entity.SeanceExamen;
import org.fsegs.server.entity.Voeu;
import org.fsegs.server.repository.EnseignantRepository;
import org.fsegs.server.repository.SeanceExamenRepository;
import org.fsegs.server.service.ChargeSurveillanceService;
import org.fsegs.server.service.SeanceAvailabilityService;
import org.fsegs.server.service.VoeuService;
import org.fsegs.server.service.PdfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/voeux")
@CrossOrigin(origins = {"http://localhost:5173", "https://localhost:5173"})
public class VoeuController {

    @Autowired
    private VoeuService voeuService;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private SeanceExamenRepository seanceExamenRepository;

    @Autowired
    private SeanceAvailabilityService seanceAvailabilityService;

    @Autowired
    private PdfService pdfService;

    @Autowired
    private ChargeSurveillanceService chargeSurveillanceService;

    private static final List<Voeu.VoeuStatus> ACTIVE_STATUSES = List.of(
            Voeu.VoeuStatus.PENDING,
            Voeu.VoeuStatus.APPROVED
    );

    private Enseignant getCurrentEnseignant() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String email = userDetails.getUsername();
            return enseignantRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Enseignant not found"));
        }
        throw new RuntimeException("Not authenticated");
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<Voeu> getAllVoeux() {
        Enseignant currentEnseignant = getCurrentEnseignant();
        return voeuService.getVoeuxByEnseignant(currentEnseignant);
    }

    @GetMapping("/{id:[0-9]+}")
    public ResponseEntity<Voeu> getVoeuById(@PathVariable Long id) {
        Enseignant currentEnseignant = getCurrentEnseignant();
        Optional<Voeu> voeu = voeuService.getVoeuById(id);

        if (voeu.isPresent() && voeu.get().getEnseignant().getId().equals(currentEnseignant.getId())) {
            return ResponseEntity.ok(voeu.get());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<?> createVoeu(@RequestBody Voeu voeu) {
        Enseignant currentEnseignant = getCurrentEnseignant();
        voeu.setEnseignant(currentEnseignant);

        int chargeMax = chargeSurveillanceService.calculateChargeSurveillance(currentEnseignant);
        if (chargeMax <= 0) {
            return ResponseEntity.badRequest().body("Aucune charge de surveillance n'est disponible pour cet enseignant.");
        }

        long activeCount = voeuService.countByStatuses(currentEnseignant, ACTIVE_STATUSES);
        if (activeCount >= chargeMax) {
            return ResponseEntity.badRequest().body("Limite atteinte : vous avez déjà sélectionné " + chargeMax + " séances.");
        }

        if (voeu.getSeanceExamen() == null || voeu.getSeanceExamen().getId() == null) {
            return ResponseEntity.badRequest().body("Séance requise");
        }

        Optional<SeanceExamen> seanceOpt = seanceExamenRepository.findById(voeu.getSeanceExamen().getId());
        if (seanceOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Séance introuvable");
        }

        SeanceExamen seance = seanceOpt.get();
        if (seanceAvailabilityService.isSeanceSaturated(seance)) {
            return ResponseEntity.badRequest().body("Cette séance est saturée");
        }

        voeu.setSeanceExamen(seance);
        try {
            return ResponseEntity.ok(voeuService.saveVoeu(voeu));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id:[0-9]+}")
    public ResponseEntity<?> deleteVoeu(@PathVariable Long id) {
        Enseignant currentEnseignant = getCurrentEnseignant();
        Optional<Voeu> voeu = voeuService.getVoeuById(id);

        if (voeu.isPresent() && voeu.get().getEnseignant().getId().equals(currentEnseignant.getId())) {
            voeuService.deleteVoeu(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id:[0-9]+}/approve")
    public ResponseEntity<?> approveVoeu(@PathVariable Long id) {
        try {
            Enseignant currentEnseignant = getCurrentEnseignant();
            Optional<Voeu> voeu = voeuService.getVoeuById(id);

            if (voeu.isPresent() && voeu.get().getEnseignant().getId().equals(currentEnseignant.getId())) {
                Voeu approvedVoeu = voeuService.approveVoeu(id);
                return ResponseEntity.ok(approvedVoeu);
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            e.printStackTrace(); // Log the error
            return ResponseEntity.internalServerError().body("Error approving voeu: " + e.getMessage());
        }
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> downloadWishesPdf() {
        Enseignant currentEnseignant = getCurrentEnseignant();
        byte[] pdfBytes = pdfService.generateWishesPdf(currentEnseignant);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "voeux_" + currentEnseignant.getNom() + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }
}