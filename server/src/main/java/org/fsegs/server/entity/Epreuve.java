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
@ToString(exclude = {"matiere", "seanceExamen"})
@EqualsAndHashCode(exclude = {"matiere", "seanceExamen"})
public class Epreuve {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String classe;

    @Column(nullable = false)
    private String filiere;

    @Column(nullable = false)
    private int paquets = 1;

    @ManyToOne
    @JoinColumn(name = "matiere_id")
    private Matiere matiere;

    @ManyToOne
    @JoinColumn(name = "seance_examen_id")
    @JsonIgnore
    private SeanceExamen seanceExamen;
}