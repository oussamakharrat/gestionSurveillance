package org.fsegs.server.service;

import org.fsegs.server.entity.Epreuve;
import org.fsegs.server.entity.SeanceExamen;
import org.fsegs.server.repository.EpreuveRepository;
import org.fsegs.server.repository.SeanceExamenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeanceRequirementServiceTest {

    @Mock
    private SeanceExamenRepository seanceExamenRepository;

    @Mock
    private EpreuveRepository epreuveRepository;

    @InjectMocks
    private SeanceRequirementService seanceRequirementService;

    private SeanceExamen seance;
    private Epreuve epreuve1;
    private Epreuve epreuve2;

    @BeforeEach
    void setUp() {
        seance = new SeanceExamen();
        seance.setId(1L);

        epreuve1 = new Epreuve();
        epreuve1.setPaquets(2);

        epreuve2 = new Epreuve();
        epreuve2.setPaquets(3);
    }

    @Test
    void testRecalculateRequirementsForSeance_ById_Success() {
        // Arrange
        when(seanceExamenRepository.findById(1L)).thenReturn(Optional.of(seance));
        when(epreuveRepository.findBySeanceExamen(seance)).thenReturn(List.of(epreuve1, epreuve2));
        when(seanceExamenRepository.save(any(SeanceExamen.class))).thenReturn(seance);

        // Act
        int result = seanceRequirementService.recalculateRequirementsForSeance(1L);

        // Assert
        // totalPaquets = 2 + 3 = 5, required = ceil(5 * 1.5) = 8
        assertEquals(8, result);
        assertEquals(8, seance.getSurveillantsRequis());
        verify(seanceExamenRepository).findById(1L);
        verify(epreuveRepository).findBySeanceExamen(seance);
        verify(seanceExamenRepository).save(seance);
    }

    @Test
    void testRecalculateRequirementsForSeance_ById_SeanceNotFound() {
        // Arrange
        when(seanceExamenRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            seanceRequirementService.recalculateRequirementsForSeance(1L);
        });
        assert exception.getMessage().contains("Séance introuvable");
        verify(seanceExamenRepository).findById(1L);
        verifyNoMoreInteractions(seanceExamenRepository, epreuveRepository);
    }

    @Test
    void testRecalculateRequirementsForSeance_ByObject_NoEpreuves() {
        // Arrange
        when(epreuveRepository.findBySeanceExamen(seance)).thenReturn(List.of());
        when(seanceExamenRepository.save(any(SeanceExamen.class))).thenReturn(seance);

        // Act
        int result = seanceRequirementService.recalculateRequirementsForSeance(seance);

        // Assert
        // totalPaquets = 0, required = ceil(0 * 1.5) = 0
        assertEquals(0, result);
        assertEquals(0, seance.getSurveillantsRequis());
        verify(epreuveRepository).findBySeanceExamen(seance);
        verify(seanceExamenRepository).save(seance);
    }

    @Test
    void testRecalculateRequirementsForSeance_ByObject_WithEpreuves() {
        // Arrange
        when(epreuveRepository.findBySeanceExamen(seance)).thenReturn(List.of(epreuve1, epreuve2));
        when(seanceExamenRepository.save(any(SeanceExamen.class))).thenReturn(seance);

        // Act
        int result = seanceRequirementService.recalculateRequirementsForSeance(seance);

        // Assert
        // totalPaquets = 2 + 3 = 5, required = ceil(5 * 1.5) = 8
        assertEquals(8, result);
        assertEquals(8, seance.getSurveillantsRequis());
        verify(epreuveRepository).findBySeanceExamen(seance);
        verify(seanceExamenRepository).save(seance);
    }

    @Test
    void testRecalculateRequirementsForSeance_ByObject_NegativePaquets() {
        // Arrange
        epreuve1.setPaquets(-1); // should be max(0, -1) = 0
        epreuve2.setPaquets(4);
        when(epreuveRepository.findBySeanceExamen(seance)).thenReturn(List.of(epreuve1, epreuve2));
        when(seanceExamenRepository.save(any(SeanceExamen.class))).thenReturn(seance);

        // Act
        int result = seanceRequirementService.recalculateRequirementsForSeance(seance);

        // Assert
        // totalPaquets = 0 + 4 = 4, required = ceil(4 * 1.5) = 6
        assertEquals(6, result);
        assertEquals(6, seance.getSurveillantsRequis());
        verify(epreuveRepository).findBySeanceExamen(seance);
        verify(seanceExamenRepository).save(seance);
    }

    @Test
    void testRecalculateRequirementsForSeance_ByObject_FractionalCeil() {
        // Arrange
        epreuve1.setPaquets(1); // 1 * 1.5 = 1.5 -> ceil to 2
        when(epreuveRepository.findBySeanceExamen(seance)).thenReturn(List.of(epreuve1));
        when(seanceExamenRepository.save(any(SeanceExamen.class))).thenReturn(seance);

        // Act
        int result = seanceRequirementService.recalculateRequirementsForSeance(seance);

        // Assert
        assertEquals(2, result);
        assertEquals(2, seance.getSurveillantsRequis());
        verify(epreuveRepository).findBySeanceExamen(seance);
        verify(seanceExamenRepository).save(seance);
    }
}