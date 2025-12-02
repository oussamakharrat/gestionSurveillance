package org.fsegs.server.service;

import org.fsegs.server.entity.CalendrierExamen;
import org.fsegs.server.repository.CalendrierExamenRepository;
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
class CalendrierExamenServiceTest {

    @Mock
    private CalendrierExamenRepository calendrierExamenRepository;

    @InjectMocks
    private CalendrierExamenService calendrierExamenService;

    private CalendrierExamen calendrierExamen;

    @BeforeEach
    void setUp() {
        calendrierExamen = new CalendrierExamen();
        calendrierExamen.setId(1L);
        calendrierExamen.setAnneeScolaire("2023-2024");
    }

    @Test
    void testGetAllCalendriers() {
        // Arrange
        List<CalendrierExamen> expectedList = List.of(calendrierExamen);
        when(calendrierExamenRepository.findAll()).thenReturn(expectedList);

        // Act
        List<CalendrierExamen> result = calendrierExamenService.getAllCalendriers();

        // Assert
        assertEquals(expectedList, result);
        verify(calendrierExamenRepository).findAll();
    }

    @Test
    void testGetCalendrierById_Found() {
        // Arrange
        when(calendrierExamenRepository.findById(1L)).thenReturn(Optional.of(calendrierExamen));

        // Act
        Optional<CalendrierExamen> result = calendrierExamenService.getCalendrierById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(calendrierExamen, result.get());
        verify(calendrierExamenRepository).findById(1L);
    }

    @Test
    void testGetCalendrierById_NotFound() {
        // Arrange
        when(calendrierExamenRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        Optional<CalendrierExamen> result = calendrierExamenService.getCalendrierById(1L);

        // Assert
        assertFalse(result.isPresent());
        verify(calendrierExamenRepository).findById(1L);
    }

    @Test
    void testSaveCalendrier() {
        // Arrange
        when(calendrierExamenRepository.save(any(CalendrierExamen.class))).thenReturn(calendrierExamen);

        // Act
        CalendrierExamen result = calendrierExamenService.saveCalendrier(calendrierExamen);

        // Assert
        assertEquals(calendrierExamen, result);
        verify(calendrierExamenRepository).save(calendrierExamen);
    }

    @Test
    void testDeleteCalendrier() {
        // Act
        calendrierExamenService.deleteCalendrier(1L);

        // Assert
        verify(calendrierExamenRepository).deleteById(1L);
    }
}