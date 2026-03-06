-- Insérer des données d'exemple dans gym_db

USE gym_db;

-- Insérer des membres d'exemple
INSERT INTO membres (licence_number, nom, prenom, telephone, mensualite, photo, date_inscription) VALUES
('GYM-00001', 'Dupont', 'Jean', '0612345678', 50.0, '', '2026-01-01'),
('GYM-00002', 'Martin', 'Marie', '0698765432', 45.0, '', '2026-01-15'),
('GYM-00003', 'Durand', 'Pierre', '0655566677', 55.0, '', '2026-02-01');

-- Insérer des paiements d'exemple
INSERT INTO paiements (member_id, amount, status, mode, month, date) VALUES
(1, 50.0, 'Payé', 'Espèces', '2026-01', '2026-01-01'),
(1, 50.0, 'Payé', 'Carte', '2026-02', '2026-02-01'),
(1, 50.0, 'À venir', 'Virement', '2026-03', NULL),
(2, 45.0, 'Payé', 'Espèces', '2026-01', '2026-01-15'),
(2, 45.0, 'En retard', 'Carte', '2026-02', NULL),
(3, 55.0, 'Payé', 'Virement', '2026-02', '2026-02-01'),
(3, 55.0, 'À venir', 'Espèces', '2026-03', NULL);
