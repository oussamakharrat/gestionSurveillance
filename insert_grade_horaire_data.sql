-- Script to populate Grade and Horaire tables with initial data

-- Insert Grades
INSERT INTO `grade` (`id`, `grade`, `charge_surveillance`) VALUES
(1, 'Professeur', 3),
(2, 'Maître de Conférences', 2),
(3, 'Assistant', 1)
ON DUPLICATE KEY UPDATE `charge_surveillance` = VALUES(`charge_surveillance`);

-- Insert Horaires (time slots)
INSERT INTO `horaire` (`id`, `h_debut`, `h_fin`) VALUES
(1, 830, 1030),   -- 8:30 - 10:30
(2, 1130, 1330),  -- 11:30 - 13:30
(3, 1430, 1630)   -- 14:30 - 16:30
ON DUPLICATE KEY UPDATE `h_debut` = VALUES(`h_debut`);
