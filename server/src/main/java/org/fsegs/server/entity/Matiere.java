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
@ToString(exclude = {"enseignants", "epreuves"})
@EqualsAndHashCode(exclude = {"enseignants", "epreuves"})
public class Matiere {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;
    
    @Column(nullable = false, unique = true)
    private String code;
    
    @Column(nullable = false)
    private int nbPaquets; // Number of exam packets - NOT NULL as per diagram

    @ManyToMany(mappedBy = "matieres")
    @JsonIgnore
    private Set<Enseignant> enseignants;

    @OneToMany(mappedBy = "matiere")
    @JsonIgnore
    private Set<Epreuve> epreuves;
}