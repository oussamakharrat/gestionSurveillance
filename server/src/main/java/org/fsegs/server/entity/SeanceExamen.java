package org.fsegs.server.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;
import java.time.LocalDate;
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

    @Column(nullable = false)
    private LocalDateTime dateHeure; // Full date and time for backward compatibility
    
    @Column(nullable = false)
    private LocalDate date; // Separate date field as per class diagram
    
    @ManyToOne
    @JoinColumn(name = "horaire_id", nullable = false) // NOT NULL - every seance must have a time slot
    private Horaire horaire;
    
    @Column(nullable = false)
    private int surveillantsRequis; // Number of supervisors required

    @OneToMany(mappedBy = "seanceExamen", fetch = FetchType.EAGER)
    private Set<Epreuve> epreuves;

    @OneToMany(mappedBy = "seanceExamen")
    @JsonIgnore
    private Set<Voeu> voeux;

    @ManyToOne
    @JoinColumn(name = "calendrier_examen_id", nullable = false) // NOT NULL - every seance must belong to a calendar
    @JsonIgnore
    private CalendrierExamen calendrierExamen;

    @ManyToMany
    @JoinTable(
        name = "seance_examen_surveillant",
        joinColumns = @JoinColumn(name = "seance_examen_id"),
        inverseJoinColumns = @JoinColumn(name = "enseignant_id")
    )
    private Set<Enseignant> surveillants;
}