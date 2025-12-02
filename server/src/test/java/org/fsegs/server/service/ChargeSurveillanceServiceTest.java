package org.fsegs.server.service;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.entity.Matiere;
import org.fsegs.server.repository.EpreuveRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChargeSurveillanceServiceTest {

    @Mock
    private EpreuveRepository epreuveRepository;

    @InjectMocks
    private ChargeSurveillanceService chargeSurveillanceService;

    private Enseignant enseignant;
    private Matiere matiere1;
    private Matiere matiere2;

    @BeforeEach
    void setUp() {
        enseignant = new Enseignant();
        enseignant.setChargeEnseignement(10);

        matiere1 = new Matiere();
        matiere1.setId(1L);
        matiere2 = new Matiere();
        matiere2.setId(2L);

        Set<Matiere> matieres = new HashSet<>();
        matieres.add(matiere1);
        matieres.add(matiere2);
        enseignant.setMatieres(matieres);
    }

    @Test
    void testCalculateChargeSurveillance_WithMatieres() {
        // Arrange
        List<Long> seanceIds = List.of(1L, 2L, 3L); // 3 distinct seances
        when(epreuveRepository.findDistinctSeanceIdsByMatiereIds(anyList())).thenReturn(seanceIds);

        // Act
        int result = chargeSurveillanceService.calculateChargeSurveillance(enseignant);

        // Assert
        // chargeSurveillance = (10 * 1.5) - 3 = 15 - 3 = 12
        assertEquals(12, result);
        verify(epreuveRepository).findDistinctSeanceIdsByMatiereIds(List.of(1L, 2L));
    }

    @Test
    void testCalculateChargeSurveillance_NoMatieres() {
        // Arrange
        enseignant.setMatieres(new HashSet<>());

        // Act
        int result = chargeSurveillanceService.calculateChargeSurveillance(enseignant);

        // Assert
        // chargeSurveillance = (10 * 1.5) - 0 = 15
        assertEquals(15, result);
        verify(epreuveRepository, never()).findDistinctSeanceIdsByMatiereIds(anyList());
    }

    @Test
    void testCalculateChargeSurveillance_NullMatieres() {
        // Arrange
        enseignant.setMatieres(null);

        // Act
        int result = chargeSurveillanceService.calculateChargeSurveillance(enseignant);

        // Assert
        // chargeSurveillance = (10 * 1.5) - 0 = 15
        assertEquals(15, result);
        verify(epreuveRepository, never()).findDistinctSeanceIdsByMatiereIds(anyList());
    }

    @Test
    void testCalculateChargeSurveillance_NegativeResult() {
        // Arrange
        enseignant.setChargeEnseignement(1); // 1.5 - 3 = -1.5 -> 0
        List<Long> seanceIds = List.of(1L, 2L, 3L);
        when(epreuveRepository.findDistinctSeanceIdsByMatiereIds(anyList())).thenReturn(seanceIds);

        // Act
        int result = chargeSurveillanceService.calculateChargeSurveillance(enseignant);

        // Assert
        assertEquals(0, result);
    }

    @Test
    void testCalculateChargeSurveillance_ZeroChargeEnseignement() {
        // Arrange
        enseignant.setChargeEnseignement(0);
        List<Long> seanceIds = List.of(1L);
        when(epreuveRepository.findDistinctSeanceIdsByMatiereIds(anyList())).thenReturn(seanceIds);

        // Act
        int result = chargeSurveillanceService.calculateChargeSurveillance(enseignant);

        // Assert
        // chargeSurveillance = (0 * 1.5) - 1 = -1 -> 0
        assertEquals(0, result);
    }
}