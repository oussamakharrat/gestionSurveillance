-- Sample data insertion script for user id=18 (Leo Kazama)
-- This script inserts additional voeux for the existing user

-- Assuming the calendar and sessions from previous script exist
-- If not, run sample_data_inserts.sql first

-- Insert additional voeux for user 18
INSERT INTO `voeu` (`id`, `priorite`, `enseignant_id`, `seance_examen_id`, `status`) VALUES
(60, 1, 18, 20, 'PENDING'),
(61, 2, 18, 21, 'PENDING'),
(62, 1, 18, 22, 'APPROVED');

-- Link the professor to some subjects (optional)
INSERT INTO `enseignant_matiere` (`enseignant_id`, `matiere_id`) VALUES
(18, 8),
(18, 9);