package org.fsegs.server.service;

import org.fsegs.server.entity.Epreuve;
import org.fsegs.server.entity.SeanceExamen;
import org.fsegs.server.repository.EpreuveRepository;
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
class EpreuveServiceTest {

    @Mock
    private EpreuveRepository epreuveRepository;

    @Mock
    private SeanceRequirementService seanceRequirementService;

    @InjectMocks
    private EpreuveService epreuveService;

    private Epreuve epreuve;
    private SeanceExamen seance;
    private SeanceExamen newSeance;

    @BeforeEach
    void setUp() {
        seance = new SeanceExamen();
        seance.setId(1L);

        newSeance = new SeanceExamen();
        newSeance.setId(2L);

        epreuve = new Epreuve();
        epreuve.setId(1L);
        epreuve.setSeanceExamen(seance);
    }

    @Test
    void testSave_NewEpreuve() {
        // Arrange
        Epreuve newEpreuve = new Epreuve();
        newEpreuve.setSeanceExamen(newSeance);
        when(epreuveRepository.save(any(Epreuve.class))).thenReturn(newEpreuve);

        // Act
        Epreuve result = epreuveService.save(newEpreuve);

        // Assert
        assertEquals(newEpreuve, result);
        verify(epreuveRepository).save(newEpreuve);
        verify(seanceRequirementService).recalculateRequirementsForSeance(newSeance);
        verify(seanceRequirementService, never()).recalculateRequirementsForSeance(seance);
    }

    @Test
    void testSave_UpdateEpreuve_ChangeSeance() {
        // Arrange
        Epreuve existing = new Epreuve();
        existing.setId(1L);
        existing.setSeanceExamen(seance);
        when(epreuveRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(epreuveRepository.save(any(Epreuve.class))).thenReturn(epreuve);

        epreuve.setSeanceExamen(newSeance);

        // Act
        Epreuve result = epreuveService.save(epreuve);

        // Assert
        assertEquals(epreuve, result);
        verify(epreuveRepository).findById(1L);
        verify(epreuveRepository).save(epreuve);
        verify(seanceRequirementService).recalculateRequirementsForSeance(seance); // previous
        verify(seanceRequirementService).recalculateRequirementsForSeance(newSeance); // new
    }

    @Test
    void testSave_UpdateEpreuve_RemoveSeance() {
        // Arrange
        Epreuve existing = new Epreuve();
        existing.setId(1L);
        existing.setSeanceExamen(seance);
        when(epreuveRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(epreuveRepository.save(any(Epreuve.class))).thenReturn(epreuve);

        epreuve.setSeanceExamen(null);

        // Act
        Epreuve result = epreuveService.save(epreuve);

        // Assert
        assertEquals(epreuve, result);
        verify(epreuveRepository).findById(1L);
        verify(epreuveRepository).save(epreuve);
        verify(seanceRequirementService).recalculateRequirementsForSeance(seance); // previous
        verify(seanceRequirementService, never()).recalculateRequirementsForSeance(newSeance.getId());
    }

    @Test
    void testFindById_Found() {
        // Arrange
        when(epreuveRepository.findById(1L)).thenReturn(Optional.of(epreuve));

        // Act
        Optional<Epreuve> result = epreuveService.findById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(epreuve, result.get());
        verify(epreuveRepository).findById(1L);
    }

    @Test
    void testFindById_NotFound() {
        // Arrange
        when(epreuveRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        Optional<Epreuve> result = epreuveService.findById(1L);

        // Assert
        assertFalse(result.isPresent());
        verify(epreuveRepository).findById(1L);
    }

    @Test
    void testDelete_Success() {
        // Arrange
        when(epreuveRepository.findById(1L)).thenReturn(Optional.of(epreuve));
        doNothing().when(epreuveRepository).delete(any(Epreuve.class));

        // Act
        epreuveService.delete(1L);

        // Assert
        verify(epreuveRepository).findById(1L);
        verify(epreuveRepository).delete(epreuve);
        verify(seanceRequirementService).recalculateRequirementsForSeance(seance);
    }

    @Test
    void testDelete_EpreuveNotFound() {
        // Arrange
        when(epreuveRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            epreuveService.delete(1L);
        });
        assert exception.getMessage().contains("Épreuve introuvable");
        verify(epreuveRepository).findById(1L);
        verify(epreuveRepository, never()).delete(any(Epreuve.class));
    }

    @Test
    void testDelete_NoSeance() {
        // Arrange
        epreuve.setSeanceExamen(null);
        when(epreuveRepository.findById(1L)).thenReturn(Optional.of(epreuve));
        doNothing().when(epreuveRepository).delete(any(Epreuve.class));

        // Act
        epreuveService.delete(1L);

        // Assert
        verify(epreuveRepository).findById(1L);
        verify(epreuveRepository).delete(epreuve);
        verify(seanceRequirementService, never()).recalculateRequirementsForSeance((SeanceExamen) any());
    }

    @Test
    void testFindAll() {
        // Arrange
        List<Epreuve> expectedList = List.of(epreuve);
        when(epreuveRepository.findAll()).thenReturn(expectedList);

        // Act
        List<Epreuve> result = epreuveService.findAll();

        // Assert
        assertEquals(expectedList, result);
        verify(epreuveRepository).findAll();
    }
}