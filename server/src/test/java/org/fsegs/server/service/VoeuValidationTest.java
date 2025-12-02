package org.fsegs.server.service;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.entity.Epreuve;
import org.fsegs.server.entity.Matiere;
import org.fsegs.server.entity.SeanceExamen;
import org.fsegs.server.entity.Voeu;
import org.fsegs.server.repository.VoeuRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VoeuValidationTest {

    @Mock
    private VoeuRepository voeuRepository;

    @InjectMocks
    private VoeuService voeuService;

    private Enseignant enseignant;
    private SeanceExamen seance;
    private Matiere matiere;
    private Epreuve epreuve;
    private Voeu voeu;

    @BeforeEach
    void setUp() {
        matiere = new Matiere();
        matiere.setId(1L);
        matiere.setNom("Math");

        enseignant = new Enseignant();
        enseignant.setId(1L);
        enseignant.setMatieres(new HashSet<>());

        seance = new SeanceExamen();
        seance.setId(1L);
        seance.setEpreuves(new HashSet<>());

        epreuve = new Epreuve();
        epreuve.setId(1L);
        epreuve.setMatiere(matiere);
        seance.getEpreuves().add(epreuve);

        voeu = new Voeu();
        voeu.setEnseignant(enseignant);
        voeu.setSeanceExamen(seance);
    }

    @Test
    void testSaveVoeu_Conflict() {
        // Enseignant teaches the subject in the exam session
        enseignant.getMatieres().add(matiere);

        assertThrows(IllegalArgumentException.class, () -> voeuService.saveVoeu(voeu));
    }

    @Test
    void testSaveVoeu_NoConflict() {
        // Enseignant does NOT teach the subject
        Matiere otherMatiere = new Matiere();
        otherMatiere.setId(2L);
        enseignant.getMatieres().add(otherMatiere);

        when(voeuRepository.save(any(Voeu.class))).thenReturn(voeu);

        voeuService.saveVoeu(voeu);

        verify(voeuRepository).save(voeu);
    }
}
