package org.fsegs.server.controller;

import org.fsegs.server.entity.CalendrierExamen;
import org.fsegs.server.service.CalendrierExamenService;
import org.fsegs.server.service.PdfService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendrierExamenControllerTest {

    @Mock
    private CalendrierExamenService calendrierExamenService;

    @Mock
    private PdfService pdfService;

    @InjectMocks
    private CalendrierExamenController calendrierExamenController;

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
        when(calendrierExamenService.getAllCalendriers()).thenReturn(expectedList);

        // Act
        List<CalendrierExamen> result = calendrierExamenController.getAllCalendriers();

        // Assert
        assertEquals(expectedList, result);
        verify(calendrierExamenService).getAllCalendriers();
    }

    @Test
    void testGetCalendrierById_Found() {
        // Arrange
        when(calendrierExamenService.getCalendrierById(1L)).thenReturn(Optional.of(calendrierExamen));

        // Act
        ResponseEntity<CalendrierExamen> result = calendrierExamenController.getCalendrierById(1L);

        // Assert
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(calendrierExamen, result.getBody());
        verify(calendrierExamenService).getCalendrierById(1L);
    }

    @Test
    void testGetCalendrierById_NotFound() {
        // Arrange
        when(calendrierExamenService.getCalendrierById(1L)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<CalendrierExamen> result = calendrierExamenController.getCalendrierById(1L);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertNull(result.getBody());
        verify(calendrierExamenService).getCalendrierById(1L);
    }

    @Test
    void testCreateCalendrier() {
        // Arrange
        when(calendrierExamenService.saveCalendrier(any(CalendrierExamen.class))).thenReturn(calendrierExamen);

        // Act
        CalendrierExamen result = calendrierExamenController.createCalendrier(calendrierExamen);

        // Assert
        assertEquals(calendrierExamen, result);
        verify(calendrierExamenService).saveCalendrier(calendrierExamen);
    }

    @Test
    void testUpdateCalendrier_Found() {
        // Arrange
        when(calendrierExamenService.getCalendrierById(1L)).thenReturn(Optional.of(calendrierExamen));
        when(calendrierExamenService.saveCalendrier(any(CalendrierExamen.class))).thenReturn(calendrierExamen);

        CalendrierExamen updatedCalendrier = new CalendrierExamen();
        updatedCalendrier.setAnneeScolaire("2024-2025");

        // Act
        ResponseEntity<CalendrierExamen> result = calendrierExamenController.updateCalendrier(1L, updatedCalendrier);

        // Assert
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(calendrierExamen, result.getBody());
        verify(calendrierExamenService).getCalendrierById(1L);
        verify(calendrierExamenService).saveCalendrier(updatedCalendrier);
        assertEquals(1L, updatedCalendrier.getId());
    }

    @Test
    void testUpdateCalendrier_NotFound() {
        // Arrange
        when(calendrierExamenService.getCalendrierById(1L)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<CalendrierExamen> result = calendrierExamenController.updateCalendrier(1L, calendrierExamen);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertNull(result.getBody());
        verify(calendrierExamenService).getCalendrierById(1L);
        verify(calendrierExamenService, never()).saveCalendrier(any(CalendrierExamen.class));
    }

    @Test
    void testDeleteCalendrier_Found() {
        // Arrange
        when(calendrierExamenService.getCalendrierById(1L)).thenReturn(Optional.of(calendrierExamen));
        doNothing().when(calendrierExamenService).deleteCalendrier(1L);

        // Act
        ResponseEntity<Void> result = calendrierExamenController.deleteCalendrier(1L);

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        verify(calendrierExamenService).getCalendrierById(1L);
        verify(calendrierExamenService).deleteCalendrier(1L);
    }

    @Test
    void testDeleteCalendrier_NotFound() {
        // Arrange
        when(calendrierExamenService.getCalendrierById(1L)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Void> result = calendrierExamenController.deleteCalendrier(1L);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        verify(calendrierExamenService).getCalendrierById(1L);
        verify(calendrierExamenService, never()).deleteCalendrier(anyLong());
    }

    @Test
    void testGetExamDaysPdf() {
        // Arrange
        byte[] pdfBytes = "PDF content".getBytes();
        when(pdfService.generateExamDaysPdf()).thenReturn(pdfBytes);

        // Act
        ResponseEntity<byte[]> result = calendrierExamenController.getExamDaysPdf();

        // Assert
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(pdfBytes, result.getBody());
        assertEquals("application/pdf", result.getHeaders().getContentType().toString());
        assertNotNull(result.getHeaders().getContentDisposition());
        assertEquals("exam_days.pdf", result.getHeaders().getContentDisposition().getFilename());
        verify(pdfService).generateExamDaysPdf();
    }
}