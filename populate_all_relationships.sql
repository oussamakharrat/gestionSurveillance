-- Complete database population with all relationships
-- This script ensures NO NULL foreign keys and all relationships are properly established

-- ============================================
-- 1. POPULATE GRADE TABLE
-- ============================================
INSERT INTO `grade` (`id`, `grade`, `charge_surveillance`) VALUES
(1, 'Professeur', 3),
(2, 'Maître de Conférences', 2),
(3, 'Assistant', 1),
(4, 'Professeur Agrégé', 4)
ON DUPLICATE KEY UPDATE 
    `charge_surveillance` = VALUES(`charge_surveillance`);

-- ============================================
-- 2. POPULATE HORAIRE TABLE
-- ============================================
INSERT INTO `horaire` (`id`, `h_debut`, `h_fin`) VALUES
(1, 830, 1030),   -- 8:30 - 10:30
(2, 1130, 1330),  -- 11:30 - 13:30
(3, 1430, 1630)   -- 14:30 - 16:30
ON DUPLICATE KEY UPDATE 
    `h_debut` = VALUES(`h_debut`),
    `h_fin` = VALUES(`h_fin`);

-- ============================================
-- 3. UPDATE ALL ENSEIGNANTS TO HAVE GRADES
-- ============================================
-- Update existing enseignants to have grade_id (no NULLs)
UPDATE `enseignant` SET `grade_id` = 1, `tel` = '0612345678' WHERE `id` = 1 AND (`grade_id` IS NULL OR `tel` IS NULL);
UPDATE `enseignant` SET `grade_id` = 2, `tel` = '0623456789' WHERE `id` = 19 AND (`grade_id` IS NULL OR `tel` IS NULL);
UPDATE `enseignant` SET `grade_id` = 2, `tel` = '0634567890' WHERE `id` = 21 AND (`grade_id` IS NULL OR `tel` IS NULL);

-- Set default grade for any other enseignants without grade
UPDATE `enseignant` SET `grade_id` = 3 WHERE `grade_id` IS NULL;
UPDATE `enseignant` SET `tel` = '0600000000' WHERE `tel` IS NULL OR `tel` = '';

-- ============================================
-- 4. POPULATE MATIERES WITH nbPaquets
-- ============================================
-- Ensure all matieres have nbPaquets set (no NULLs)
UPDATE `matiere` SET `nb_paquets` = 3 WHERE `id` = 8 AND (`nb_paquets` IS NULL OR `nb_paquets` = 0);
UPDATE `matiere` SET `nb_paquets` = 2 WHERE `id` = 9 AND (`nb_paquets` IS NULL OR `nb_paquets` = 0);
UPDATE `matiere` SET `nb_paquets` = 4 WHERE `id` = 10 AND (`nb_paquets` IS NULL OR `nb_paquets` = 0);
UPDATE `matiere` SET `nb_paquets` = 2 WHERE `id` = 101 AND (`nb_paquets` IS NULL OR `nb_paquets` = 0);
UPDATE `matiere` SET `nb_paquets` = 3 WHERE `id` = 102 AND (`nb_paquets` IS NULL OR `nb_paquets` = 0);
UPDATE `matiere` SET `nb_paquets` = 2 WHERE `id` = 103 AND (`nb_paquets` IS NULL OR `nb_paquets` = 0);
UPDATE `matiere` SET `nb_paquets` = 3 WHERE `id` = 104 AND (`nb_paquets` IS NULL OR `nb_paquets` = 0);
UPDATE `matiere` SET `nb_paquets` = 2 WHERE `id` = 105 AND (`nb_paquets` IS NULL OR `nb_paquets` = 0);

-- Set default nbPaquets for any matiere without it
UPDATE `matiere` SET `nb_paquets` = 2 WHERE `nb_paquets` IS NULL OR `nb_paquets` = 0;

-- ============================================
-- 5. POPULATE CALENDRIER_EXAMEN
-- ============================================
INSERT INTO `calendrier_examen` (`id`, `annee_scolaire`, `nom`, `responsable_se_id`) VALUES
(1, '2024-2025', 'Session Normale - Semestre 1', 1),
(2, '2024-2025', 'Session Normale - Semestre 2', 1),
(3, '2024-2025', 'Session Rattrapage', 1)
ON DUPLICATE KEY UPDATE 
    `annee_scolaire` = VALUES(`annee_scolaire`),
    `nom` = VALUES(`nom`);

-- ============================================
-- 6. POPULATE SEANCE_EXAMEN WITH ALL RELATIONSHIPS
-- ============================================
-- Delete existing seances to recreate with proper relationships
DELETE FROM `seance_examen` WHERE `id` >= 100;

-- Monday sessions
INSERT INTO `seance_examen` (`id`, `date_heure`, `date`, `horaire_id`, `surveillants_requis`, `calendrier_examen_id`) VALUES
(101, '2025-01-20 08:30:00', '2025-01-20', 1, 3, 2),
(102, '2025-01-20 11:30:00', '2025-01-20', 2, 2, 2),
(103, '2025-01-20 14:30:00', '2025-01-20', 3, 2, 2);

-- Tuesday sessions
INSERT INTO `seance_examen` (`id`, `date_heure`, `date`, `horaire_id`, `surveillants_requis`, `calendrier_examen_id`) VALUES
(104, '2025-01-21 08:30:00', '2025-01-21', 1, 3, 2),
(105, '2025-01-21 11:30:00', '2025-01-21', 2, 2, 2),
(106, '2025-01-21 14:30:00', '2025-01-21', 3, 2, 2);

-- Wednesday sessions
INSERT INTO `seance_examen` (`id`, `date_heure`, `date`, `horaire_id`, `surveillants_requis`, `calendrier_examen_id`) VALUES
(107, '2025-01-22 08:30:00', '2025-01-22', 1, 2, 2),
(108, '2025-01-22 11:30:00', '2025-01-22', 2, 3, 2),
(109, '2025-01-22 14:30:00', '2025-01-22', 3, 2, 2);

-- Thursday sessions
INSERT INTO `seance_examen` (`id`, `date_heure`, `date`, `horaire_id`, `surveillants_requis`, `calendrier_examen_id`) VALUES
(110, '2025-01-23 08:30:00', '2025-01-23', 1, 2, 2),
(111, '2025-01-23 11:30:00', '2025-01-23', 2, 3, 2),
(112, '2025-01-23 14:30:00', '2025-01-23', 3, 2, 2);

-- Friday sessions
INSERT INTO `seance_examen` (`id`, `date_heure`, `date`, `horaire_id`, `surveillants_requis`, `calendrier_examen_id`) VALUES
(113, '2025-01-24 08:30:00', '2025-01-24', 1, 2, 2),
(114, '2025-01-24 11:30:00', '2025-01-24', 2, 2, 2),
(115, '2025-01-24 14:30:00', '2025-01-24', 3, 3, 2);

-- Saturday sessions
INSERT INTO `seance_examen` (`id`, `date_heure`, `date`, `horaire_id`, `surveillants_requis`, `calendrier_examen_id`) VALUES
(116, '2025-01-25 08:30:00', '2025-01-25', 1, 4, 2),
(117, '2025-01-25 11:30:00', '2025-01-25', 2, 2, 2);

-- ============================================
-- 7. POPULATE EPREUVES (Links Matiere to SeanceExamen)
-- ============================================
DELETE FROM `epreuve` WHERE `id` >= 100;

INSERT INTO `epreuve` (`id`, `classe`, `nom`, `matiere_id`, `seance_examen_id`) VALUES
-- Monday
(101, 'L1 Info', 'Examen Intro CS', 8, 101),
(102, 'L1 Math', 'Examen Calcul', 9, 102),
(103, 'L1 Physique', 'Examen Physique Quantique', 10, 103),

-- Tuesday
(104, 'L1 Droit', 'Examen Droit Constitutionnel', 101, 104),
(105, 'L1 Eco', 'Examen Economie Politique', 102, 105),
(106, 'L2 Gestion', 'Examen Comptabilité', 103, 106),

-- Wednesday
(107, 'L3 Marketing', 'Examen Marketing Fondamental', 104, 107),
(108, 'L2 Eco', 'Examen Statistiques', 105, 108),
(109, 'L2 Info', 'Examen Programmation', 8, 109),

-- Thursday
(110, 'L2 Math', 'Examen Analyse', 9, 110),
(111, 'L1 Droit', 'Examen Droit Civil', 101, 111),
(112, 'L3 Eco', 'Examen Macro-économie', 102, 112),

-- Friday
(113, 'L1 Gestion', 'Examen Compta Générale', 103, 113),
(114, 'L2 Marketing', 'Examen Marketing Digital', 104, 114),
(115, 'L3 Math', 'Examen Probabilités', 9, 115),

-- Saturday
(116, 'L3 Info', 'Projet Final Info', 8, 116),
(117, 'L3 Physique', 'Examen Physique Avancée', 10, 117);

-- ============================================
-- 8. VERIFY NO NULL FOREIGN KEYS
-- ============================================
-- Update any remaining NULL foreign keys with defaults
UPDATE `seance_examen` SET `horaire_id` = 1 WHERE `horaire_id` IS NULL;
UPDATE `seance_examen` SET `calendrier_examen_id` = 2 WHERE `calendrier_examen_id` IS NULL;
UPDATE `epreuve` SET `matiere_id` = 8 WHERE `matiere_id` IS NULL;
UPDATE `epreuve` SET `seance_examen_id` = 101 WHERE `seance_examen_id` IS NULL;
