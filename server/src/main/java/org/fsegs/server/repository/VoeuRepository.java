package org.fsegs.server.repository;

import org.fsegs.server.entity.Voeu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VoeuRepository extends JpaRepository<Voeu, Long> {
}