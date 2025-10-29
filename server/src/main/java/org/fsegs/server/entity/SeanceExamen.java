package org.fsegs.server.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"epreuves", "voeux", "surveillants", "calendrierExamen"})
@EqualsAndHashCode(exclude = {"epreuves", "voeux", "surveillants", "calendrierExamen"})
public class SeanceExamen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateHeure;
    private int surveillantsRequis;

    @OneToMany(mappedBy = "seanceExamen")
    private Set<Epreuve> epreuves;

    @OneToMany(mappedBy = "seanceExamen")
    @JsonIgnore
    private Set<Voeu> voeux;

    @ManyToOne
    @JoinColumn(name = "calendrier_examen_id")
    private CalendrierExamen calendrierExamen;

    @ManyToMany
    @JoinTable(
        name = "seance_examen_surveillant",
        joinColumns = @JoinColumn(name = "seance_examen_id"),
        inverseJoinColumns = @JoinColumn(name = "enseignant_id")
    )
    private Set<Enseignant> surveillants;
}