package org.fsegs.server.repository;

import org.fsegs.server.entity.Epreuve;
import org.fsegs.server.entity.SeanceExamen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EpreuveRepository extends JpaRepository<Epreuve, Long> {
    @Query("SELECT DISTINCT e.seanceExamen.id FROM Epreuve e WHERE e.matiere.id IN :matiereIds AND e.seanceExamen IS NOT NULL")
    List<Long> findDistinctSeanceIdsByMatiereIds(@Param("matiereIds") List<Long> matiereIds);

    List<Epreuve> findBySeanceExamen(SeanceExamen seanceExamen);
}