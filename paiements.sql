-- Utiliser la base de données gym_db
USE gym_db;

-- Créer la table des paiements
CREATE TABLE IF NOT EXISTS paiements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    member_id INT NOT NULL,
    amount DOUBLE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'À venir',
    mode VARCHAR(50),
    month VARCHAR(7) NOT NULL, -- Format YYYY-MM
    date DATE DEFAULT (CURRENT_DATE),
    FOREIGN KEY (member_id) REFERENCES membres(id) ON DELETE CASCADE,
    INDEX idx_member_month (member_id, month)
);
