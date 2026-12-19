CREATE DATABASE IF NOT EXISTS dbessai CHARACTER SET utf8mb4;
USE dbessai;

CREATE TABLE IF NOT EXISTS personne (
    num INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    age INT NOT NULL CHECK (age >= 0)
);

INSERT IGNORE INTO personne (num, nom, prenom, age) VALUES
    (1, 'Slait', 'Abdelilah', 22),
    (2, 'Alaoui', 'Sara', 20),
    (3, 'Bennani', 'Amine', 25);
