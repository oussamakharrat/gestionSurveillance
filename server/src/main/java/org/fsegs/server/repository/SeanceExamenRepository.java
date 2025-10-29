package org.fsegs.server.repository;

import org.fsegs.server.entity.SeanceExamen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SeanceExamenRepository extends JpaRepository<SeanceExamen, Long> {
}