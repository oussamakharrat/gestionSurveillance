package org.fsegs.server.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Horaire {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int hDebut; // Start time (e.g., 830 for 8:30)

    @Column(nullable = false)
    private int hFin; // End time (e.g., 1030 for 10:30)
}
