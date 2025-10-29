package org.fsegs.server.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"seancesExamen", "responsableSE"})
@EqualsAndHashCode(exclude = {"seancesExamen", "responsableSE"})
public class CalendrierExamen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String anneeScolaire;

    @OneToMany(mappedBy = "calendrierExamen")
    @JsonIgnore
    private Set<SeanceExamen> seancesExamen;

    @ManyToOne
    @JoinColumn(name = "responsable_se_id")
    private ResponsableSE responsableSE;
}