package org.fsegs.server.repository;

import org.fsegs.server.entity.CalendrierExamen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CalendrierExamenRepository extends JpaRepository<CalendrierExamen, Long> {
}