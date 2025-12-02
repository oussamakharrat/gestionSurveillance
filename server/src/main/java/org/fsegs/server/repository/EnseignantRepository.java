package org.fsegs.server.repository;

import org.fsegs.server.entity.Enseignant;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EnseignantRepository extends JpaRepository<Enseignant, Long> {
    /**
     * Find enseignant by email - basic query without eager loading
     */
    Optional<Enseignant> findByEmail(String email);
    
    /**
     * Find enseignant by ID with eager loading of matieres relationship
     */
    @EntityGraph(attributePaths = {"matieres"})
    Optional<Enseignant> findById(Long id);
    
    /**
     * Find enseignant by email with eager loading of matieres relationship.
     * Using a method name that doesn't trigger Spring Data JPA query derivation
     * combined with explicit @Query annotation to avoid parsing conflicts.
     *
     * The method name 'getEnseignantWithMatieresBy' doesn't follow the standard
     * findBy pattern that triggers automatic query derivation, ensuring that
     * only our custom @Query is used.
     */
    @EntityGraph(attributePaths = {"matieres"})
    @Query("SELECT e FROM Enseignant e WHERE e.email = :email")
    Optional<Enseignant> getEnseignantWithMatieresBy(@Param("email") String email);
    
    /**
     * Alternative approach: Using a completely custom method name that avoids
     * any Spring Data JPA keywords to prevent query derivation conflicts.
     * This method serves as a backup if the above approach still causes issues.
     */
    @EntityGraph(attributePaths = {"matieres"})
    @Query("SELECT e FROM Enseignant e WHERE e.email = :email")
    Optional<Enseignant> loadEnseignantWithMatieresByEmail(@Param("email") String email);
}