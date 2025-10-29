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
@ToString(exclude = {"matieres", "voeux"})
@EqualsAndHashCode(exclude = {"matieres", "voeux"})
public class Enseignant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;
    private String grade;
    private int chargeEnseignement;

    @ManyToMany
    @JoinTable(
        name = "enseignant_matiere",
        joinColumns = @JoinColumn(name = "enseignant_id"),
        inverseJoinColumns = @JoinColumn(name = "matiere_id")
    )
    private Set<Matiere> matieres;

    @OneToMany(mappedBy = "enseignant")
    @JsonIgnore
    private Set<Voeu> voeux;
}