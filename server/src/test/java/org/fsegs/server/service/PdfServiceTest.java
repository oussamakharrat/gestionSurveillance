package org.fsegs.server.service;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.entity.Grade;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PdfServiceTest {

    @Mock
    private SeanceExamenRepository seanceExamenRepository;

    @Mock
    private EnseignantRepository enseignantRepository;

    @Mock
    private VoeuRepository voeuRepository;

    @Mock
    private ChargeSurveillanceService chargeSurveillanceService;

    @InjectMocks
    private PdfService pdfService;

    private SeanceExamen seance;
    private Enseignant enseignant;
    private Voeu voeu;

    @BeforeEach
    void setUp() {
        seance = new SeanceExamen();
        seance.setId(1L);
        seance.setDateHeure(LocalDateTime.now());
        seance.setSurveillantsRequis(2);

        enseignant = new Enseignant();
        Grade g = new Grade();
        g.setChargeSurveillance(4);
        g.setGrade("Professeur");
        enseignant.setId(1L);
        enseignant.setNom("Doe");
        enseignant.setPrenom("John");
        enseignant.setGrade(g);
        enseignant.setChargeEnseignement(10);

        voeu = new Voeu();
        voeu.setEnseignant(enseignant);
        voeu.setSeanceExamen(seance);
        voeu.setPriorite(1);
        voeu.setStatus(Voeu.VoeuStatus.PENDING);
    }

    @Test
    void testGenerateExamDaysPdf() {
        // Arrange
        when(seanceExamenRepository.findAll()).thenReturn(List.of(seance));

        // Act
        byte[] result = pdfService.generateExamDaysPdf();

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        verify(seanceExamenRepository).findAll();
    }

    @Test
    void testGenerateExamDaysPdf_EmptyList() {
        // Arrange
        when(seanceExamenRepository.findAll()).thenReturn(List.of());

        // Act
        byte[] result = pdfService.generateExamDaysPdf();

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        verify(seanceExamenRepository).findAll();
    }

    @Test
    void testGenerateTeachersPdf() {
        // Arrange
        when(enseignantRepository.findAll()).thenReturn(List.of(enseignant));

        // Act
        byte[] result = pdfService.generateTeachersPdf();

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        verify(enseignantRepository).findAll();
    }

    @Test
    void testGenerateTeachersPdf_EmptyList() {
        // Arrange
        when(enseignantRepository.findAll()).thenReturn(List.of());

        // Act
        byte[] result = pdfService.generateTeachersPdf();

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        verify(enseignantRepository).findAll();
    }

    @Test
    void testGenerateWishesPdf() {
        // Arrange
        when(voeuRepository.findByEnseignant(enseignant)).thenReturn(List.of(voeu));
        when(chargeSurveillanceService.calculateChargeSurveillance(enseignant)).thenReturn(5);

        // Act
        byte[] result = pdfService.generateWishesPdf(enseignant);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        verify(voeuRepository).findByEnseignant(enseignant);
        verify(chargeSurveillanceService).calculateChargeSurveillance(enseignant);
    }

    @Test
    void testGenerateWishesPdf_NoVoeux() {
        // Arrange
        when(voeuRepository.findByEnseignant(enseignant)).thenReturn(List.of());
        when(chargeSurveillanceService.calculateChargeSurveillance(enseignant)).thenReturn(5);

        // Act
        byte[] result = pdfService.generateWishesPdf(enseignant);

        // Assert
        assertNotNull(result);
        assertTrue(result.length > 0);
        verify(voeuRepository).findByEnseignant(enseignant);
        verify(chargeSurveillanceService).calculateChargeSurveillance(enseignant);
    }

    @Test
    void testGenerateWishesPdf_ExceptionHandling() {
        // Arrange
        when(voeuRepository.findByEnseignant(enseignant)).thenThrow(new RuntimeException("DB error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            pdfService.generateWishesPdf(enseignant);
        });
        assert exception.getMessage().contains("DB error");
        verify(voeuRepository).findByEnseignant(enseignant);
    }
}