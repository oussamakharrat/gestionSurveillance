package org.fsegs.server.service;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.entity.SeanceExamen;
import org.fsegs.server.entity.Voeu;
import org.fsegs.server.repository.EnseignantRepository;
import org.fsegs.server.repository.SeanceExamenRepository;
import org.fsegs.server.repository.VoeuRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SurveillanceAssignmentServiceTest {

    @Mock
    private SeanceExamenRepository seanceExamenRepository;

    @Mock
    private VoeuRepository voeuRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    @InjectMocks
    private SurveillanceAssignmentService surveillanceAssignmentService;

    private SeanceExamen seance;
    private Enseignant enseignant;
    private Voeu voeu;

    @BeforeEach
    void setUp() {
        seance = new SeanceExamen();
        seance.setId(1L);
        seance.setDateHeure(LocalDateTime.now());
        seance.setSurveillantsRequis(2);
        seance.setSurveillants(new HashSet<>());

        enseignant = new Enseignant();
        enseignant.setId(1L);
        enseignant.setChargeEnseignement(0);
        enseignant.setJoursIndisponibles("");

        voeu = new Voeu();
        voeu.setEnseignant(enseignant);
        voeu.setSeanceExamen(seance);
        voeu.setStatus(Voeu.VoeuStatus.PENDING);
    }

    @Test
    void testAssignSurveillants_SuccessfulAssignment() {
        // Arrange
        when(seanceExamenRepository.findAll()).thenReturn(List.of(seance));
        when(voeuRepository.findBySeanceExamenOrderByPrioriteAsc(seance)).thenReturn(List.of(voeu));
        when(enseignantRepository.save(any(Enseignant.class))).thenReturn(enseignant);
        when(seanceExamenRepository.save(any(SeanceExamen.class))).thenReturn(seance);
        when(voeuRepository.saveAll(anyList())).thenReturn(List.of(voeu));

        // Act
        surveillanceAssignmentService.assignSurveillants();

        // Assert
        verify(seanceExamenRepository).findAll();
        verify(voeuRepository).findBySeanceExamenOrderByPrioriteAsc(seance);
        verify(enseignantRepository).save(enseignant);
        verify(seanceExamenRepository).save(seance);
        verify(voeuRepository).saveAll(List.of(voeu));
        // Check that status is set to APPROVED
        assert voeu.getStatus() == Voeu.VoeuStatus.APPROVED;
        // Check charge incremented
        assert enseignant.getChargeEnseignement() == 1;
        // Check surveillants added
        assert seance.getSurveillants().contains(enseignant);
    }

    @Test
    void testAssignSurveillants_NoVoeux() {
        // Arrange
        when(seanceExamenRepository.findAll()).thenReturn(List.of(seance));
        when(voeuRepository.findBySeanceExamenOrderByPrioriteAsc(seance)).thenReturn(Collections.emptyList());
        when(seanceExamenRepository.save(any(SeanceExamen.class))).thenReturn(seance);

        // Act
        surveillanceAssignmentService.assignSurveillants();

        // Assert
        verify(seanceExamenRepository).findAll();
        verify(voeuRepository).findBySeanceExamenOrderByPrioriteAsc(seance);
        verify(seanceExamenRepository).save(seance);
        verifyNoMoreInteractions(enseignantRepository, voeuRepository);
    }

    @Test
    void testAssignSurveillants_EnseignantNotAvailable() {
        // Arrange
        enseignant.setJoursIndisponibles(seance.getDateHeure().getDayOfWeek().name());
        when(seanceExamenRepository.findAll()).thenReturn(List.of(seance));
        when(voeuRepository.findBySeanceExamenOrderByPrioriteAsc(seance)).thenReturn(List.of(voeu));
        when(seanceExamenRepository.save(any(SeanceExamen.class))).thenReturn(seance);
        when(voeuRepository.saveAll(anyList())).thenReturn(List.of(voeu));

        // Act
        surveillanceAssignmentService.assignSurveillants();

        // Assert
        verify(seanceExamenRepository).findAll();
        verify(voeuRepository).findBySeanceExamenOrderByPrioriteAsc(seance);
        verify(seanceExamenRepository).save(seance);
        verify(voeuRepository).saveAll(List.of(voeu));
        // Status should be REJECTED
        assert voeu.getStatus() == Voeu.VoeuStatus.REJECTED;
        // No assignment
        assert seance.getSurveillants().isEmpty();
    }

    @Test
    void testReleaseSurveillant_SuccessfulRelease() {
        // Arrange
        voeu.setStatus(Voeu.VoeuStatus.APPROVED);
        seance.getSurveillants().add(enseignant);
        enseignant.setChargeEnseignement(1);

        when(seanceExamenRepository.findById(1L)).thenReturn(Optional.of(seance));
        when(enseignantRepository.findById(1L)).thenReturn(Optional.of(enseignant));
        when(voeuRepository.findByEnseignantAndSeanceExamen(enseignant, seance)).thenReturn(Optional.of(voeu));
        when(voeuRepository.save(any(Voeu.class))).thenReturn(voeu);
        when(seanceExamenRepository.save(any(SeanceExamen.class))).thenReturn(seance);
        when(enseignantRepository.save(any(Enseignant.class))).thenReturn(enseignant);

        // Act
        surveillanceAssignmentService.releaseSurveillant(1L, 1L);

        // Assert
        verify(seanceExamenRepository).findById(1L);
        verify(enseignantRepository).findById(1L);
        verify(voeuRepository).findByEnseignantAndSeanceExamen(enseignant, seance);
        verify(voeuRepository).save(voeu);
        verify(seanceExamenRepository).save(seance);
        verify(enseignantRepository).save(enseignant);
        assert voeu.getStatus() == Voeu.VoeuStatus.PENDING;
        assert !seance.getSurveillants().contains(enseignant);
        assert enseignant.getChargeEnseignement() == 0;
    }

    @Test
    void testReleaseSurveillant_SeanceNotFound() {
        // Arrange
        when(seanceExamenRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            surveillanceAssignmentService.releaseSurveillant(1L, 1L);
        });
        assert exception.getMessage().contains("Seance not found");
    }

    @Test
    void testReleaseSurveillant_EnseignantNotFound() {
        // Arrange
        when(seanceExamenRepository.findById(1L)).thenReturn(Optional.of(seance));
        when(enseignantRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            surveillanceAssignmentService.releaseSurveillant(1L, 1L);
        });
        assert exception.getMessage().contains("Enseignant not found");
    }

    @Test
    void testReleaseSurveillant_VoeuNotApproved() {
        // Arrange
        voeu.setStatus(Voeu.VoeuStatus.PENDING);
        when(seanceExamenRepository.findById(1L)).thenReturn(Optional.of(seance));
        when(enseignantRepository.findById(1L)).thenReturn(Optional.of(enseignant));
        when(voeuRepository.findByEnseignantAndSeanceExamen(enseignant, seance)).thenReturn(Optional.of(voeu));

        // Act
        surveillanceAssignmentService.releaseSurveillant(1L, 1L);

        // Assert
        verify(seanceExamenRepository).findById(1L);
        verify(enseignantRepository).findById(1L);
        verify(voeuRepository).findByEnseignantAndSeanceExamen(enseignant, seance);
        verifyNoMoreInteractions(voeuRepository, seanceExamenRepository, enseignantRepository);
    }
}