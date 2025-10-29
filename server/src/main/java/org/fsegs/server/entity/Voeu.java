package org.fsegs.server.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import com.fasterxml.jackson.annotation.JsonIgnore;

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

    @ManyToOne
    @JoinColumn(name = "enseignant_id")
    @JsonIgnore
    private Enseignant enseignant;

    @ManyToOne
    @JoinColumn(name = "seance_examen_id")
    @JsonIgnore
    private SeanceExamen seanceExamen;
}