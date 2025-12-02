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

    @Column(nullable = false)
    private String nom;
    
    @Column(nullable = false)
    private String prenom;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    @Column(nullable = false)
    private String tel; // Phone number - NOT NULL as per diagram
    
    @ManyToOne
    @JoinColumn(name = "grade_id", nullable = false) // NOT NULL - every enseignant must have a grade
    private Grade grade;
    
    @Column(nullable = false)
    private int chargeEnseignement;
    
    private String joursIndisponibles; // Comma-separated list of unavailable days
    
    @Column(nullable = false)
    private String role; // USER, PROFESSOR, ADMIN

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