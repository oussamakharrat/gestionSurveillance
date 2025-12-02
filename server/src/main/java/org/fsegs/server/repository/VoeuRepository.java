package org.fsegs.server.repository;

import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.entity.SeanceExamen;
import org.fsegs.server.entity.Voeu;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoeuRepository extends JpaRepository<Voeu, Long> {
    @EntityGraph(attributePaths = {"seanceExamen", "enseignant"})
    List<Voeu> findByEnseignant(Enseignant enseignant);

    @EntityGraph(attributePaths = {"seanceExamen", "enseignant"})
    Optional<Voeu> findById(Long id);

    @Query("SELECT COUNT(v) FROM Voeu v WHERE v.seanceExamen = :seance AND v.status <> org.fsegs.server.entity.Voeu$VoeuStatus.REJECTED")
    long countBySeanceExamen(@Param("seance") SeanceExamen seance);

    @EntityGraph(attributePaths = {"enseignant", "seanceExamen"})
    List<Voeu> findBySeanceExamenOrderByPrioriteAsc(SeanceExamen seanceExamen);

    @Query("SELECT COUNT(v) FROM Voeu v WHERE v.enseignant = :enseignant AND v.status IN :statuses")
    long countByEnseignantAndStatuses(@Param("enseignant") Enseignant enseignant,
                                       @Param("statuses") List<Voeu.VoeuStatus> statuses);

    Optional<Voeu> findByEnseignantAndSeanceExamen(Enseignant enseignant, SeanceExamen seanceExamen);
}