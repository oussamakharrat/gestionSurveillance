-- Database Schema for Exam Surveillance Management System
-- Tables: enseignants, seances_examen, voeux
-- Based on Redux slices and component structures

-- Create database
CREATE DATABASE IF NOT EXISTS gestion_surveillance;
USE gestion_surveillance;

-- Table: enseignants
-- Stores teacher information
CREATE TABLE enseignants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(255) NOT NULL,
    prenom VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE,
    password VARCHAR(255),
    grade VARCHAR(255),
    charge_enseignement INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Table: seances_examen
-- Stores exam session information
CREATE TABLE seances_examen (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    date_heure DATETIME NOT NULL,
    surveillants_requis INT NOT NULL DEFAULT 0,
    calendrier_examen_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Table: epreuves
-- Stores exam details linked to sessions and matieres
CREATE TABLE epreuves (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(255) NOT NULL,
    classe VARCHAR(255) NOT NULL,
    filiere VARCHAR(255) NOT NULL,
    paquets INT NOT NULL DEFAULT 1,
    matiere_id BIGINT,
    seance_examen_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (seance_examen_id) REFERENCES seances_examen(id) ON DELETE SET NULL
);

-- Table: voeux
-- Stores teacher preferences for exam sessions
CREATE TABLE voeux (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    priorite INT NOT NULL CHECK (priorite BETWEEN 1 AND 3),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    enseignant_id BIGINT NOT NULL,
    seance_examen_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_voeu (enseignant_id, seance_examen_id),
    FOREIGN KEY (enseignant_id) REFERENCES enseignants(id) ON DELETE CASCADE,
    FOREIGN KEY (seance_examen_id) REFERENCES seances_examen(id) ON DELETE CASCADE
);

-- Indexes for performance
CREATE INDEX idx_enseignants_email ON enseignants(email);
CREATE INDEX idx_enseignants_nom_prenom ON enseignants(nom, prenom);
CREATE INDEX idx_seances_examen_date_heure ON seances_examen(date_heure);
CREATE INDEX idx_seances_examen_calendrier ON seances_examen(calendrier_examen_id);
CREATE INDEX idx_epreuves_seance ON epreuves(seance_examen_id);
CREATE INDEX idx_epreuves_filiere ON epreuves(filiere);
CREATE INDEX idx_voeux_enseignant ON voeux(enseignant_id);
CREATE INDEX idx_voeux_seance ON voeux(seance_examen_id);
CREATE INDEX idx_voeux_priorite ON voeux(priorite);
CREATE INDEX idx_voeux_status ON voeux(status);

-- Sample data for testing
INSERT INTO enseignants (nom, prenom, email, grade, charge_enseignement) VALUES
('Dupont', 'Jean', 'jean.dupont@university.edu', 'Professeur', 150),
('Martin', 'Marie', 'marie.martin@university.edu', 'Maître de conférences', 120),
('Dubois', 'Pierre', 'pierre.dubois@university.edu', 'Professeur Habilité', 180),
('Garcia', 'Sophie', 'sophie.garcia@university.edu', 'Chargé de cours', 90),
('Lefebvre', 'Michel', 'michel.lefebvre@university.edu', 'Professeur', 160);

INSERT INTO seances_examen (date_heure, surveillants_requis) VALUES
('2025-01-15 08:30:00', 2),
('2025-01-15 11:30:00', 3),
('2025-01-15 14:30:00', 2),
('2025-01-16 08:30:00', 2),
('2025-01-16 11:30:00', 3),
('2025-01-16 14:30:00', 2),
('2025-01-17 08:30:00', 2),
('2025-01-17 11:30:00', 3),
('2025-01-17 14:30:00', 2);

INSERT INTO epreuves (nom, classe, filiere, paquets, seance_examen_id) VALUES
('Algèbre', 'L3-Math', 'Mathématiques', 2, 1),
('Finance', 'L3-Eco', 'Sciences Économiques', 3, 2),
('Programmation', 'L3-Info', 'Informatique', 2, 3);

INSERT INTO voeux (priorite, enseignant_id, seance_examen_id) VALUES
(1, 1, 1),
(2, 1, 2),
(3, 1, 3),
(1, 2, 4),
(2, 2, 5),
(1, 3, 6),
(2, 3, 7),
(3, 3, 8),
(1, 4, 9),
(2, 4, 1),
(1, 5, 2),
(2, 5, 3),
(3, 5, 4);