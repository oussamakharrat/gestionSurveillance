-- ============================================
-- ASSIGN MATIERES TO ENSEIGNANT ID = 1
-- ============================================

-- 1. Ensure Matieres exist (idempotent)
INSERT INTO `matiere` (`id`, `nom`, `code`, `nb_paquets`) VALUES
(1, 'Mathématiques', 'MATH101', 3),
(2, 'Physique', 'PHYS101', 2),
(3, 'Informatique', 'INFO101', 4),
(4, 'Chimie', 'CHEM101', 2),
(5, 'Biologie', 'BIO101', 2)
ON DUPLICATE KEY UPDATE 
    `nom` = VALUES(`nom`),
    `code` = VALUES(`code`),
    `nb_paquets` = VALUES(`nb_paquets`);

-- 2. Assign Matieres to Enseignant ID = 1
-- Using the junction table `enseignant_matiere`
INSERT INTO `enseignant_matiere` (`enseignant_id`, `matiere_id`) VALUES
(1, 1), -- Mathématiques
(1, 2), -- Physique
(1, 3)  -- Informatique
ON DUPLICATE KEY UPDATE 
    `enseignant_id` = VALUES(`enseignant_id`);

-- 3. Verification Query
SELECT 
    e.id AS enseignant_id,
    e.nom AS enseignant_nom,
    e.prenom AS enseignant_prenom,
    m.id AS matiere_id,
    m.nom AS matiere_nom,
    m.code AS matiere_code
FROM `enseignant` e
JOIN `enseignant_matiere` em ON e.id = em.enseignant_id
JOIN `matiere` m ON em.matiere_id = m.id
WHERE e.id = 1;
