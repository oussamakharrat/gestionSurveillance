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

    private String nom;
    private String code;

    @ManyToMany(mappedBy = "matieres")
    @JsonIgnore
    private Set<Enseignant> enseignants;

    @OneToMany(mappedBy = "matiere")
    @JsonIgnore
    private Set<Epreuve> epreuves;
}