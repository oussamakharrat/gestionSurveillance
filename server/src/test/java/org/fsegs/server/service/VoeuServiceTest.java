package org.fsegs.server.service;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.entity.Voeu;
import org.fsegs.server.repository.VoeuRepository;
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
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoeuServiceTest {

    @Mock
    private VoeuRepository voeuRepository;

    @InjectMocks
    private VoeuService voeuService;

    private Enseignant enseignant;
    private Voeu voeu;

    @BeforeEach
    void setUp() {
        enseignant = new Enseignant();
        enseignant.setId(1L);

        voeu = new Voeu();
        voeu.setId(1L);
        voeu.setEnseignant(enseignant);
    }

    @Test
    void testGetVoeuxByEnseignant() {
        // Arrange
        List<Voeu> expectedList = List.of(voeu);
        when(voeuRepository.findByEnseignant(enseignant)).thenReturn(expectedList);

        // Act
        List<Voeu> result = voeuService.getVoeuxByEnseignant(enseignant);

        // Assert
        assertEquals(expectedList, result);
        verify(voeuRepository).findByEnseignant(enseignant);
    }

    @Test
    void testGetVoeuById_Found() {
        // Arrange
        when(voeuRepository.findById(1L)).thenReturn(Optional.of(voeu));

        // Act
        Optional<Voeu> result = voeuService.getVoeuById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(voeu, result.get());
        verify(voeuRepository).findById(1L);
    }

    @Test
    void testGetVoeuById_NotFound() {
        // Arrange
        when(voeuRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        Optional<Voeu> result = voeuService.getVoeuById(1L);

        // Assert
        assertFalse(result.isPresent());
        verify(voeuRepository).findById(1L);
    }

    @Test
    void testSaveVoeu() {
        // Arrange
        when(voeuRepository.save(any(Voeu.class))).thenReturn(voeu);

        // Act
        Voeu result = voeuService.saveVoeu(voeu);

        // Assert
        assertEquals(voeu, result);
        verify(voeuRepository).save(voeu);
    }

    @Test
    void testDeleteVoeu() {
        // Act
        voeuService.deleteVoeu(1L);

        // Assert
        verify(voeuRepository).deleteById(1L);
    }

    @Test
    void testCountByStatuses() {
        // Arrange
        List<Voeu.VoeuStatus> statuses = List.of(Voeu.VoeuStatus.APPROVED, Voeu.VoeuStatus.PENDING);
        when(voeuRepository.countByEnseignantAndStatuses(enseignant, statuses)).thenReturn(5L);

        // Act
        long result = voeuService.countByStatuses(enseignant, statuses);

        // Assert
        assertEquals(5L, result);
        verify(voeuRepository).countByEnseignantAndStatuses(enseignant, statuses);
    }

    @Test
    void testCountByStatuses_EmptyStatuses() {
        // Arrange
        List<Voeu.VoeuStatus> statuses = List.of();
        when(voeuRepository.countByEnseignantAndStatuses(enseignant, statuses)).thenReturn(0L);

        // Act
        long result = voeuService.countByStatuses(enseignant, statuses);

        // Assert
        assertEquals(0L, result);
        verify(voeuRepository).countByEnseignantAndStatuses(enseignant, statuses);
    }
}