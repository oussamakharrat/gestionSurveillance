-- Sample data insertion script for gestion_surveillance database
-- This script inserts sample data including a professor and associated voeux

-- Insert a sample professor (Enseignant)
INSERT INTO `enseignant` (`id`, `charge_enseignement`, `grade`, `nom`, `prenom`, `email`, `password`, `jours_indisponibles`, `role`) VALUES
(19, 150, 'Professeur', 'Dupont', 'Jean', 'jean.dupont@professor.edu', '$2a$10$samplehashedpassword123456789012345678901234567890', NULL, 'PROFESSOR');

-- Insert a sample calendar (CalendrierExamen)
INSERT INTO `calendrier_examen` (`id`, `annee_scolaire`, `nom`, `responsable_se_id`) VALUES
(6, '2024-2025', 'Semestre 2', 1);

-- Insert sample exam sessions (SeanceExamen)
INSERT INTO `seance_examen` (`id`, `date_heure`, `surveillants_requis`, `calendrier_examen_id`) VALUES
(20, '2025-01-20 09:00:00.000000', 2, 6),
(21, '2025-01-20 14:00:00.000000', 3, 6),
(22, '2025-01-21 09:00:00.000000', 2, 6);

-- Insert sample subjects (Matiere) if not already present
INSERT INTO `matiere` (`id`, `code`, `nom`) VALUES
(8, 'CS101', 'Introduction to Computer Science'),
(9, 'MATH201', 'Advanced Calculus'),
(10, 'PHYS301', 'Quantum Physics');

-- Insert sample exams (Epreuve) linked to sessions and subjects
INSERT INTO `epreuve` (`id`, `classe`, `nom`, `matiere_id`, `seance_examen_id`) VALUES
(8, 'L2 INFO', 'Final Exam CS101', 8, 20),
(9, 'L3 MATH', 'Midterm MATH201', 9, 21),
(10, 'M1 PHYS', 'Lab Exam PHYS301', 10, 22);

-- Insert sample wishes (Voeu) for the professor, some pending for management
INSERT INTO `voeu` (`id`, `priorite`, `enseignant_id`, `seance_examen_id`, `status`) VALUES
(56, 1, 19, 20, 'PENDING'),
(57, 2, 19, 21, 'PENDING'),
(58, 3, 19, 22, 'APPROVED'),
(59, 1, 19, 20, 'REJECTED');  -- Note: This might be a duplicate session, but for demo purposes

-- Link the professor to some subjects (optional, for completeness)
INSERT INTO `enseignant_matiere` (`enseignant_id`, `matiere_id`) VALUES
(19, 8),
(19, 9),
(19, 10);