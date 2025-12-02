-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Nov 16, 2025 at 03:11 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `gestion_surveillance`
--

-- --------------------------------------------------------

--
-- Table structure for table `calendrier_examen`
--

CREATE TABLE `calendrier_examen` (
  `id` bigint(20) NOT NULL,
  `annee_scolaire` varchar(255) DEFAULT NULL,
  `nom` varchar(255) DEFAULT NULL,
  `responsable_se_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `calendrier_examen`
--

INSERT INTO `calendrier_examen` (`id`, `annee_scolaire`, `nom`, `responsable_se_id`) VALUES
(4, '2025-2026', 'cal', 1),
(5, '2024-2025', 'Semestre 1', 1);

-- --------------------------------------------------------

--
-- Table structure for table `enseignant`
--

CREATE TABLE `enseignant` (
  `id` bigint(20) NOT NULL,
  `charge_enseignement` int(11) NOT NULL,
  `grade` varchar(255) DEFAULT NULL,
  `nom` varchar(255) DEFAULT NULL,
  `prenom` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `jours_indisponibles` varchar(255) DEFAULT NULL,
  `role` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `enseignant`
--

INSERT INTO `enseignant` (`id`, `charge_enseignement`, `grade`, `nom`, `prenom`, `email`, `password`, `jours_indisponibles`, `role`) VALUES
(2, 200, 'Professeur', 'Martin', 'Marie', NULL, NULL, NULL, NULL),
(3, 6, 'dvdv', 'vddv', 'vddv', NULL, NULL, NULL, NULL),
(4, 2, 'Professeur Habilité', 'oussema', 'kharrat', 'oussama.kharrat13@gmail.com', '$2a$10$IpaeRqgs7EJzUjOlZj66NO1unCZnXvAr5.kyg9VMgT36FBcD2cHyq', NULL, NULL),
(5, 150, 'Professeur', 'Dupont', 'Jean', 'jean.dupont@university.edu', NULL, NULL, NULL),
(6, 120, 'Maître de conférences', 'Martin', 'Marie', 'marie.martin@university.edu', NULL, NULL, NULL),
(7, 180, 'Professeur Habilité', 'Dubois', 'Pierre', 'pierre.dubois@university.edu', NULL, NULL, NULL),
(8, 90, 'Chargé de cours', 'Garcia', 'Sophie', 'sophie.garcia@university.edu', NULL, NULL, NULL),
(9, 160, 'Professeur', 'Lefebvre', 'Michel', 'michel.lefebvre@university.edu', NULL, NULL, NULL),
(10, 200, 'Professeur', 'Martin', 'Marie', 'marie.martin@university.edu', '$2a$10$encryptedpassword1', NULL, NULL),
(11, 150, 'Maître de conférences', 'Dubois', 'Pierre', 'pierre.dubois@university.edu', '$2a$10$encryptedpassword2', NULL, NULL),
(12, 120, 'Chargé de cours', 'Garcia', 'Sophie', 'sophie.garcia@university.edu', '$2a$10$encryptedpassword3', NULL, NULL),
(13, 180, 'Professeur Habilité', 'Lefebvre', 'Michel', 'michel.lefebvre@university.edu', '$2a$10$encryptedpassword4', NULL, NULL),
(14, 160, 'Maître de conférences', 'Moreau', 'Isabelle', 'isabelle.moreau@university.edu', '$2a$10$encryptedpassword5', NULL, NULL),
(15, 100, 'Chargé de cours', 'Simon', 'Antoine', 'antoine.simon@university.edu', '$2a$10$encryptedpassword6', NULL, NULL),
(17, 0, 'Administrateur', 'Admin', 'SE', 'admin@university.edu', 'pass123', NULL, 'ADMIN'),
(18, 60, 'Maître de Conférences', 'Kazama', 'Leo', 'leo.kazama@gmail.com', '$2a$10$wZDZfQ0FLzloFLZjYlTvGeF85ao6vcvR9/TQ6Pqbc6qBrNTjZvpJi', NULL, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `enseignant_matiere`
--

CREATE TABLE `enseignant_matiere` (
  `enseignant_id` bigint(20) NOT NULL,
  `matiere_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `enseignant_matiere`
--

INSERT INTO `enseignant_matiere` (`enseignant_id`, `matiere_id`) VALUES
(2, 1),
(2, 2),
(3, 2),
(3, 3),
(4, 3),
(4, 4),
(5, 4),
(5, 5),
(6, 1),
(6, 5),
(7, 2),
(7, 3);

-- --------------------------------------------------------

--
-- Table structure for table `epreuve`
--

CREATE TABLE `epreuve` (
  `id` bigint(20) NOT NULL,
  `classe` varchar(255) DEFAULT NULL,
  `nom` varchar(255) DEFAULT NULL,
  `matiere_id` bigint(20) DEFAULT NULL,
  `seance_examen_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `epreuve`
--

INSERT INTO `epreuve` (`id`, `classe`, `nom`, `matiere_id`, `seance_examen_id`) VALUES
(1, '5', 'sdfsd', 2, 1),
(2, 'L3 INFO', 'Examen Final Algorithmique', 1, 1),
(3, 'L2 MATH', 'Contrôle Continu Analyse', 2, 2),
(4, 'M1 PHYS', 'Examen Physique', 3, 3),
(5, 'M2 CHIM', 'TP Chimie', 4, 4),
(6, 'L1 BIO', 'Contrôle Biologie', 5, 5);

-- --------------------------------------------------------

--
-- Table structure for table `matiere`
--

CREATE TABLE `matiere` (
  `id` bigint(20) NOT NULL,
  `code` varchar(255) DEFAULT NULL,
  `nom` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `matiere`
--

INSERT INTO `matiere` (`id`, `code`, `nom`) VALUES
(1, '5', 'mat '),
(2, '25', 'mate'),
(3, 'INFO101', 'Algorithmique et Programmation'),
(4, 'MATH201', 'Analyse Mathématique'),
(5, 'PHYS301', 'Physique Quantique'),
(6, 'CHIM401', 'Chimie Organique'),
(7, 'BIO501', 'Biologie Moléculaire');

-- --------------------------------------------------------

--
-- Table structure for table `responsablese`
--

CREATE TABLE `responsablese` (
  `id` bigint(20) NOT NULL,
  `email` varchar(255) DEFAULT NULL,
  `nom` varchar(255) DEFAULT NULL,
  `prenom` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `responsablese`
--

INSERT INTO `responsablese` (`id`, `email`, `nom`, `prenom`) VALUES
(1, 'oussama.kharrat13@gmail.com', '坊LeoNAF', 'vbdfdf'),
(2, 'admin@university.edu', 'Dupont', 'Jean');

-- --------------------------------------------------------

--
-- Table structure for table `seance_examen`
--

CREATE TABLE `seance_examen` (
  `id` bigint(20) NOT NULL,
  `date_heure` datetime(6) DEFAULT NULL,
  `surveillants_requis` int(11) NOT NULL,
  `calendrier_examen_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `seance_examen`
--

INSERT INTO `seance_examen` (`id`, `date_heure`, `surveillants_requis`, `calendrier_examen_id`) VALUES
(1, '2025-10-26 12:29:00.000000', 1, 4),
(2, '2025-01-15 08:30:00.000000', 2, NULL),
(3, '2025-01-15 11:30:00.000000', 3, NULL),
(4, '2025-01-15 14:30:00.000000', 2, NULL),
(5, '2025-01-16 08:30:00.000000', 2, NULL),
(6, '2025-01-16 11:30:00.000000', 3, NULL),
(7, '2025-01-16 14:30:00.000000', 2, NULL),
(8, '2025-01-17 08:30:00.000000', 2, NULL),
(9, '2025-01-17 11:30:00.000000', 3, NULL),
(10, '2025-01-17 14:30:00.000000', 2, NULL),
(11, '2024-12-15 08:30:00.000000', 2, 4),
(12, '2024-12-15 11:30:00.000000', 3, 4),
(13, '2024-12-15 14:30:00.000000', 2, 4),
(14, '2024-12-16 08:30:00.000000', 2, 4),
(15, '2024-12-16 11:30:00.000000', 3, 4),
(16, '2024-12-16 14:30:00.000000', 2, 4),
(17, '2024-12-17 08:30:00.000000', 2, 4),
(18, '2024-12-17 11:30:00.000000', 3, 4);

-- --------------------------------------------------------

--
-- Table structure for table `seance_examen_surveillant`
--

CREATE TABLE `seance_examen_surveillant` (
  `seance_examen_id` bigint(20) NOT NULL,
  `enseignant_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `seance_examen_surveillant`
--

INSERT INTO `seance_examen_surveillant` (`seance_examen_id`, `enseignant_id`) VALUES
(1, 2),
(1, 3),
(2, 4),
(2, 5),
(2, 6),
(3, 2),
(3, 7),
(4, 3),
(4, 4),
(5, 5),
(5, 6),
(5, 7),
(6, 2),
(6, 3),
(7, 4),
(7, 5),
(8, 6),
(8, 7);

-- --------------------------------------------------------

--
-- Table structure for table `voeu`
--

CREATE TABLE `voeu` (
  `id` bigint(20) NOT NULL,
  `priorite` int(11) NOT NULL,
  `enseignant_id` bigint(20) DEFAULT NULL,
  `seance_examen_id` bigint(20) DEFAULT NULL,
  `status` enum('APPROVED','PENDING','REJECTED') DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `voeu`
--

INSERT INTO `voeu` (`id`, `priorite`, `enseignant_id`, `seance_examen_id`, `status`) VALUES
(1, 1, 2, 1, NULL),
(40, 1, 2, 1, NULL),
(41, 2, 2, 2, NULL),
(42, 3, 2, 3, NULL),
(43, 1, 3, 4, NULL),
(44, 2, 3, 5, NULL),
(45, 1, 4, 6, NULL),
(46, 2, 4, 7, NULL),
(47, 3, 4, 8, NULL),
(48, 1, 5, 1, NULL),
(49, 2, 5, 2, NULL),
(50, 1, 6, 3, NULL),
(51, 2, 6, 4, NULL),
(52, 3, 6, 5, NULL),
(53, 1, 7, 6, NULL),
(54, 2, 7, 7, NULL);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `calendrier_examen`
--
ALTER TABLE `calendrier_examen`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKbssmln0x6jrlxxx6fu0rvgxgb` (`responsable_se_id`);

--
-- Indexes for table `enseignant`
--
ALTER TABLE `enseignant`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `enseignant_matiere`
--
ALTER TABLE `enseignant_matiere`
  ADD PRIMARY KEY (`enseignant_id`,`matiere_id`),
  ADD KEY `FKnyrqea0sey7822bnlgl65di65` (`matiere_id`);

--
-- Indexes for table `epreuve`
--
ALTER TABLE `epreuve`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK6wqmvhu0aoeoinv0ul696inym` (`matiere_id`),
  ADD KEY `FKj9y88yc0q1lx01gx9ff3ksyma` (`seance_examen_id`);

--
-- Indexes for table `matiere`
--
ALTER TABLE `matiere`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `responsablese`
--
ALTER TABLE `responsablese`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `seance_examen`
--
ALTER TABLE `seance_examen`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKpnfru14gg41gkib3s4opsm0at` (`calendrier_examen_id`);

--
-- Indexes for table `seance_examen_surveillant`
--
ALTER TABLE `seance_examen_surveillant`
  ADD PRIMARY KEY (`seance_examen_id`,`enseignant_id`),
  ADD KEY `FKaojt522p61gqsb5houlmmpxem` (`enseignant_id`);

--
-- Indexes for table `voeu`
--
ALTER TABLE `voeu`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKbabf2v9xm1dopxipjbyirjihf` (`enseignant_id`),
  ADD KEY `FKuofh5lma8hhfm8lewtathlrx` (`seance_examen_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `calendrier_examen`
--
ALTER TABLE `calendrier_examen`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `enseignant`
--
ALTER TABLE `enseignant`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=19;

--
-- AUTO_INCREMENT for table `epreuve`
--
ALTER TABLE `epreuve`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `matiere`
--
ALTER TABLE `matiere`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `responsablese`
--
ALTER TABLE `responsablese`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `seance_examen`
--
ALTER TABLE `seance_examen`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=19;

--
-- AUTO_INCREMENT for table `voeu`
--
ALTER TABLE `voeu`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=55;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `calendrier_examen`
--
ALTER TABLE `calendrier_examen`
  ADD CONSTRAINT `FKbssmln0x6jrlxxx6fu0rvgxgb` FOREIGN KEY (`responsable_se_id`) REFERENCES `responsablese` (`id`);

--
-- Constraints for table `enseignant_matiere`
--
ALTER TABLE `enseignant_matiere`
  ADD CONSTRAINT `FK18ai0veva7324xjkaw7y0q78p` FOREIGN KEY (`enseignant_id`) REFERENCES `enseignant` (`id`),
  ADD CONSTRAINT `FKnyrqea0sey7822bnlgl65di65` FOREIGN KEY (`matiere_id`) REFERENCES `matiere` (`id`);

--
-- Constraints for table `epreuve`
--
ALTER TABLE `epreuve`
  ADD CONSTRAINT `FK6wqmvhu0aoeoinv0ul696inym` FOREIGN KEY (`matiere_id`) REFERENCES `matiere` (`id`),
  ADD CONSTRAINT `FKj9y88yc0q1lx01gx9ff3ksyma` FOREIGN KEY (`seance_examen_id`) REFERENCES `seance_examen` (`id`);

--
-- Constraints for table `seance_examen`
--
ALTER TABLE `seance_examen`
  ADD CONSTRAINT `FKpnfru14gg41gkib3s4opsm0at` FOREIGN KEY (`calendrier_examen_id`) REFERENCES `calendrier_examen` (`id`);

--
-- Constraints for table `seance_examen_surveillant`
--
ALTER TABLE `seance_examen_surveillant`
  ADD CONSTRAINT `FK7k3pjqcdpioovha8c32t8ktyb` FOREIGN KEY (`seance_examen_id`) REFERENCES `seance_examen` (`id`),
  ADD CONSTRAINT `FKaojt522p61gqsb5houlmmpxem` FOREIGN KEY (`enseignant_id`) REFERENCES `enseignant` (`id`);

--
-- Constraints for table `voeu`
--
ALTER TABLE `voeu`
  ADD CONSTRAINT `FKbabf2v9xm1dopxipjbyirjihf` FOREIGN KEY (`enseignant_id`) REFERENCES `enseignant` (`id`),
  ADD CONSTRAINT `FKuofh5lma8hhfm8lewtathlrx` FOREIGN KEY (`seance_examen_id`) REFERENCES `seance_examen` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
