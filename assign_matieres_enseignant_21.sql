-- Assign Matieres to Enseignant 21
-- Assuming Matiere IDs 8, 9, 10 exist (from sample_data_inserts.sql)

INSERT INTO `enseignant_matiere` (`enseignant_id`, `matiere_id`) VALUES
(21, 8),
(21, 9),
(21, 10)
ON DUPLICATE KEY UPDATE `enseignant_id` = `enseignant_id`;
