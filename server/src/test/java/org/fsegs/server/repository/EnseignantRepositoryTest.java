package org.fsegs.server.repository;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.entity.Grade;
import org.fsegs.server.entity.Matiere;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class to verify that the EnseignantRepository methods work correctly,
 * especially the custom query methods that avoid Spring Data JPA query derivation conflicts.
 */
@DataJpaTest
@ActiveProfiles("test")
public class EnseignantRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Test
    public void testFindByEmail_ShouldReturnEnseignant() {
        // Given
        Enseignant enseignant = createTestEnseignant("test@university.edu");
        entityManager.persistAndFlush(enseignant);

        // When
        Optional<Enseignant> result = enseignantRepository.findByEmail("test@university.edu");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("test@university.edu");
    }

    @Test
    public void testGetEnseignantWithMatieresBy_ShouldReturnEnseignantWithMatieres() {
        // Given
        Matiere matiere1 = createTestMatiere("Mathematics", "MATH101");
        Matiere matiere2 = createTestMatiere("Physics", "PHYS101");
        
        entityManager.persist(matiere1);
        entityManager.persist(matiere2);
        
        Enseignant enseignant = createTestEnseignant("professor@university.edu");
        Set<Matiere> matieres = new HashSet<>();
        matieres.add(matiere1);
        matieres.add(matiere2);
        enseignant.setMatieres(matieres);
        
        entityManager.persistAndFlush(enseignant);
        entityManager.clear(); // Clear persistence context to ensure lazy loading is tested

        // When
        Optional<Enseignant> result = enseignantRepository.getEnseignantWithMatieresBy("professor@university.edu");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("professor@university.edu");
        assertThat(result.get().getMatieres()).isNotNull();
        assertThat(result.get().getMatieres()).hasSize(2);
        assertThat(result.get().getMatieres()).extracting("nom").containsExactlyInAnyOrder("Mathematics", "Physics");
    }

    @Test
    public void testLoadEnseignantWithMatieresByEmail_ShouldReturnEnseignantWithMatieres() {
        // Given
        Matiere matiere = createTestMatiere("Computer Science", "CS101");
        entityManager.persist(matiere);
        
        Enseignant enseignant = createTestEnseignant("cs.professor@university.edu");
        Set<Matiere> matieres = new HashSet<>();
        matieres.add(matiere);
        enseignant.setMatieres(matieres);
        
        entityManager.persistAndFlush(enseignant);
        entityManager.clear();

        // When
        Optional<Enseignant> result = enseignantRepository.loadEnseignantWithMatieresByEmail("cs.professor@university.edu");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("cs.professor@university.edu");
        assertThat(result.get().getMatieres()).isNotNull();
        assertThat(result.get().getMatieres()).hasSize(1);
        assertThat(result.get().getMatieres().iterator().next().getNom()).isEqualTo("Computer Science");
    }

    @Test
    public void testGetEnseignantWithMatieresBy_WithNonExistentEmail_ShouldReturnEmpty() {
        // When
        Optional<Enseignant> result = enseignantRepository.getEnseignantWithMatieresBy("nonexistent@university.edu");

        // Then
        assertThat(result).isEmpty();
    }

    private Enseignant createTestEnseignant(String email) {
        Enseignant enseignant = new Enseignant();
        Grade g = new Grade();
        g.setGrade("Professeur");
        g.setChargeSurveillance(4);
        enseignant.setNom("Test");
        enseignant.setPrenom("Professor");
        enseignant.setEmail(email);
        enseignant.setPassword("password");
        enseignant.setGrade(g);
        enseignant.setChargeEnseignement(100);
        enseignant.setRole("PROFESSOR");
        return enseignant;
    }

    private Matiere createTestMatiere(String nom, String code) {
        Matiere matiere = new Matiere();
        matiere.setNom(nom);
        matiere.setCode(code);
        return matiere;
    }
}