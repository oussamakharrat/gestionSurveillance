package org.fsegs.server.repository;

import org.fsegs.server.entity.ResponsableSE;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResponsableSERepository extends JpaRepository<ResponsableSE, Long> {
}