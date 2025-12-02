package org.fsegs.server.service;

import org.fsegs.server.entity.SeanceExamen;
import org.fsegs.server.repository.VoeuRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeanceAvailabilityServiceTest {

    @Mock
    private VoeuRepository voeuRepository;

    @InjectMocks
    private SeanceAvailabilityService seanceAvailabilityService;

    private SeanceExamen seance;

    @BeforeEach
    void setUp() {
        seance = new SeanceExamen();
        seance.setId(1L);
        seance.setSurveillantsRequis(3);
    }

    @Test
    void testIsSeanceSaturated_Saturated() {
        // Arrange
        when(voeuRepository.countBySeanceExamen(seance)).thenReturn(3L);

        // Act
        boolean result = seanceAvailabilityService.isSeanceSaturated(seance);

        // Assert
        assertTrue(result);
        verify(voeuRepository).countBySeanceExamen(seance);
    }

    @Test
    void testIsSeanceSaturated_NotSaturated() {
        // Arrange
        when(voeuRepository.countBySeanceExamen(seance)).thenReturn(2L);

        // Act
        boolean result = seanceAvailabilityService.isSeanceSaturated(seance);

        // Assert
        assertFalse(result);
        verify(voeuRepository).countBySeanceExamen(seance);
    }

    @Test
    void testIsSeanceSaturated_NullSeance() {
        // Act
        boolean result = seanceAvailabilityService.isSeanceSaturated(null);

        // Assert
        assertTrue(result);
        verifyNoInteractions(voeuRepository);
    }

    @Test
    void testGetAvailableSpots_Available() {
        // Arrange
        when(voeuRepository.countBySeanceExamen(seance)).thenReturn(1L);

        // Act
        int result = seanceAvailabilityService.getAvailableSpots(seance);

        // Assert
        assertEquals(2, result);
        verify(voeuRepository).countBySeanceExamen(seance);
    }

    @Test
    void testGetAvailableSpots_NoAvailable() {
        // Arrange
        when(voeuRepository.countBySeanceExamen(seance)).thenReturn(3L);

        // Act
        int result = seanceAvailabilityService.getAvailableSpots(seance);

        // Assert
        assertEquals(0, result);
        verify(voeuRepository).countBySeanceExamen(seance);
    }

    @Test
    void testGetAvailableSpots_MoreVoeuxThanRequired() {
        // Arrange
        when(voeuRepository.countBySeanceExamen(seance)).thenReturn(5L);

        // Act
        int result = seanceAvailabilityService.getAvailableSpots(seance);

        // Assert
        assertEquals(0, result);
        verify(voeuRepository).countBySeanceExamen(seance);
    }

    @Test
    void testGetAvailableSpots_NullSeance() {
        // Act
        int result = seanceAvailabilityService.getAvailableSpots(null);

        // Assert
        assertEquals(0, result);
        verifyNoInteractions(voeuRepository);
    }

    @Test
    void testFilterAvailableSeances_AllAvailable() {
        // Arrange
        SeanceExamen seance2 = new SeanceExamen();
        seance2.setId(2L);
        seance2.setSurveillantsRequis(2);
        List<SeanceExamen> seances = List.of(seance, seance2);

        when(voeuRepository.countBySeanceExamen(seance)).thenReturn(1L);
        when(voeuRepository.countBySeanceExamen(seance2)).thenReturn(0L);

        // Act
        List<SeanceExamen> result = seanceAvailabilityService.filterAvailableSeances(seances);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.contains(seance));
        assertTrue(result.contains(seance2));
        verify(voeuRepository, times(2)).countBySeanceExamen(any(SeanceExamen.class));
    }

    @Test
    void testFilterAvailableSeances_SomeAvailable() {
        // Arrange
        SeanceExamen seance2 = new SeanceExamen();
        seance2.setId(2L);
        seance2.setSurveillantsRequis(2);
        List<SeanceExamen> seances = List.of(seance, seance2);

        when(voeuRepository.countBySeanceExamen(seance)).thenReturn(3L); // saturated
        when(voeuRepository.countBySeanceExamen(seance2)).thenReturn(1L); // available

        // Act
        List<SeanceExamen> result = seanceAvailabilityService.filterAvailableSeances(seances);

        // Assert
        assertEquals(1, result.size());
        assertTrue(result.contains(seance2));
        verify(voeuRepository, times(2)).countBySeanceExamen(any(SeanceExamen.class));
    }

    @Test
    void testFilterAvailableSeances_NoneAvailable() {
        // Arrange
        SeanceExamen seance2 = new SeanceExamen();
        seance2.setId(2L);
        seance2.setSurveillantsRequis(2);
        List<SeanceExamen> seances = List.of(seance, seance2);

        when(voeuRepository.countBySeanceExamen(seance)).thenReturn(3L);
        when(voeuRepository.countBySeanceExamen(seance2)).thenReturn(2L);

        // Act
        List<SeanceExamen> result = seanceAvailabilityService.filterAvailableSeances(seances);

        // Assert
        assertTrue(result.isEmpty());
        verify(voeuRepository, times(2)).countBySeanceExamen(any(SeanceExamen.class));
    }

    @Test
    void testFilterAvailableSeances_EmptyList() {
        // Arrange
        List<SeanceExamen> seances = List.of();

        // Act
        List<SeanceExamen> result = seanceAvailabilityService.filterAvailableSeances(seances);

        // Assert
        assertTrue(result.isEmpty());
        verifyNoInteractions(voeuRepository);
    }
}