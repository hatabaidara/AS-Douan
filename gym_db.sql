-- Créer la base de données
CREATE DATABASE IF NOT EXISTS gym_db;
USE gym_db;

-- Créer la table des membres
CREATE TABLE IF NOT EXISTS membres (
    id INT AUTO_INCREMENT PRIMARY KEY,
    licence_number VARCHAR(20) NOT NULL UNIQUE,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    telephone VARCHAR(20),
    mensualite DOUBLE DEFAULT 0,
    photo VARCHAR(500),
    date_inscription DATE DEFAULT (CURRENT_DATE)
);
