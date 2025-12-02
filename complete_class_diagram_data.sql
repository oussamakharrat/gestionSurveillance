-- Complete data population script for class diagram implementation
-- Run this after insert_grade_horaire_data.sql

-- Ensure we have some matieres with nbPaquets set
UPDATE `matiere` SET `nb_paquets` = 3 WHERE `id` = 8;
UPDATE `matiere` SET `nb_paquets` = 2 WHERE `id` = 9;
UPDATE `matiere` SET `nb_paquets` = 4 WHERE `id` = 10;
UPDATE `matiere` SET `nb_paquets` = 2 WHERE `id` = 101;
UPDATE `matiere` SET `nb_paquets` = 3 WHERE `id` = 102;

-- Update seance_examen to link to horaires and set dates
UPDATE `seance_examen` SET `horaire_id` = 1, `date` = '2025-01-20' WHERE `id` = 101; -- Mon 8:30
UPDATE `seance_examen` SET `horaire_id` = 2, `date` = '2025-01-20' WHERE `id` = 102; -- Mon 11:30
UPDATE `seance_examen` SET `horaire_id` = 1, `date` = '2025-01-21' WHERE `id` = 103; -- Tue 8:30
UPDATE `seance_examen` SET `horaire_id` = 3, `date` = '2025-01-21' WHERE `id` = 104; -- Tue 14:30
UPDATE `seance_examen` SET `horaire_id` = 1, `date` = '2025-01-22' WHERE `id` = 105; -- Wed 8:30
UPDATE `seance_examen` SET `horaire_id` = 2, `date` = '2025-01-22' WHERE `id` = 106; -- Wed 11:30
UPDATE `seance_examen` SET `horaire_id` = 2, `date` = '2025-01-23' WHERE `id` = 107; -- Thu 11:30
UPDATE `seance_examen` SET `horaire_id` = 3, `date` = '2025-01-23' WHERE `id` = 108; -- Thu 14:30
UPDATE `seance_examen` SET `horaire_id` = 1, `date` = '2025-01-24' WHERE `id` = 109; -- Fri 8:30
UPDATE `seance_examen` SET `horaire_id` = 1, `date` = '2025-01-25' WHERE `id` = 110; -- Sat 8:30

-- Update existing enseignants to link to grades
UPDATE `enseignant` SET `grade_id` = 1 WHERE `id` = 19 AND `grade_id` IS NULL; -- Professeur
UPDATE `enseignant` SET `grade_id` = 2 WHERE `id` = 21 AND `grade_id` IS NULL; -- Maître de Conférences
