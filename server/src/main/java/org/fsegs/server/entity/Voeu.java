package org.fsegs.server.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"enseignant", "seanceExamen"})
@EqualsAndHashCode(exclude = {"enseignant", "seanceExamen"})
public class Voeu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int priorite; // 1, 2, 3 for preference levels

    @Enumerated(EnumType.STRING)
    private VoeuStatus status = VoeuStatus.PENDING; // PENDING, APPROVED, REJECTED

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "enseignant_id")
    @JsonIgnoreProperties({"matieres", "voeux", "surveillants"})
    private Enseignant enseignant;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seance_examen_id")
    @JsonIgnoreProperties({"voeux", "surveillants", "calendrierExamen"})
    private SeanceExamen seanceExamen;

    public enum VoeuStatus {
        PENDING,
        APPROVED,
        REJECTED
    }
}