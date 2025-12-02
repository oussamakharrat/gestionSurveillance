-- Script to populate timetable with diverse data
-- Uses IDs starting from 100 to avoid conflicts with existing sample data

-- 1. Ensure CalendrierExamen exists (reusing ID 6 from sample data, or creating new)
INSERT IGNORE INTO `calendrier_examen` (`id`, `annee_scolaire`, `nom`, `responsable_se_id`) VALUES
(6, '2024-2025', 'Semestre 2', 1);

-- 2. Insert new Subjects (Matiere)
INSERT INTO `matiere` (`id`, `code`, `nom`) VALUES
(101, 'DRT101', 'Droit Constitutionnel'),
(102, 'ECO101', 'Économie Politique'),
(103, 'CPT101', 'Comptabilité Générale'),
(104, 'MKT101', 'Marketing Fondamental'),
(105, 'STAT101', 'Statistiques Descriptives')
ON DUPLICATE KEY UPDATE `nom` = VALUES(`nom`);

-- 3. Insert Exam Sessions (SeanceExamen) for the week
-- Assuming dates in Jan 2025. Adjust dates to match current week if needed, 
-- but the timetable logic in frontend seems to rely on day of week derived from date.
-- Let's use a specific week in Jan 2025 as in sample data.
-- Mon Jan 20, Tue Jan 21, Wed Jan 22, Thu Jan 23, Fri Jan 24, Sat Jan 25

INSERT INTO `seance_examen` (`id`, `date_heure`, `surveillants_requis`, `calendrier_examen_id`) VALUES
-- Monday
(101, '2025-01-20 08:30:00', 2, 6),
(102, '2025-01-20 11:30:00', 2, 6),
-- Tuesday
(103, '2025-01-21 08:30:00', 3, 6),
(104, '2025-01-21 14:30:00', 2, 6),
-- Wednesday
(105, '2025-01-22 08:30:00', 2, 6),
(106, '2025-01-22 11:30:00', 2, 6),
-- Thursday
(107, '2025-01-23 11:30:00', 3, 6),
(108, '2025-01-23 14:30:00', 2, 6),
-- Friday
(109, '2025-01-24 08:30:00', 2, 6),
-- Saturday
(110, '2025-01-25 08:30:00', 4, 6)
ON DUPLICATE KEY UPDATE `date_heure` = VALUES(`date_heure`);

-- 4. Link Sessions to Subjects (Epreuve)
INSERT INTO `epreuve` (`id`, `classe`, `nom`, `matiere_id`, `seance_examen_id`) VALUES
-- Mon 8:30 - Maths (ID 9)
(101, 'L1 Gestion', 'Examen Maths', 9, 101),
-- Mon 11:30 - Droit (ID 101)
(102, 'L1 Droit', 'Examen Droit Const.', 101, 102),
-- Tue 8:30 - Eco (ID 102)
(103, 'L1 Eco', 'Examen Eco Pol.', 102, 103),
-- Tue 14:30 - Compta (ID 103)
(104, 'L2 Gestion', 'Examen Compta', 103, 104),
-- Wed 8:30 - Marketing (ID 104)
(105, 'L3 Marketing', 'Examen Marketing', 104, 105),
-- Wed 11:30 - Info (ID 8)
(106, 'L1 Info', 'Examen Intro CS', 8, 106),
-- Thu 11:30 - Stats (ID 105)
(107, 'L2 Eco', 'Examen Stats', 105, 107),
-- Thu 14:30 - Physique (ID 10)
(108, 'L1 Physique', 'Examen Physique', 10, 108),
-- Fri 8:30 - Droit (ID 101)
(109, 'L2 Droit', 'Examen Droit Admin', 101, 109),
-- Sat 8:30 - Maths (ID 9) & Info (ID 8) mixed session? 
-- Let's just put Maths for now
(110, 'L1 Math-Info', 'Examen Analyse', 9, 110)
ON DUPLICATE KEY UPDATE `nom` = VALUES(`nom`);
