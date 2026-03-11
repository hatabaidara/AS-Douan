CREATE TABLE IF NOT EXISTS membres (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(50),
    prenom VARCHAR(50),
    age INT,
    ville VARCHAR(50),
    email VARCHAR(120),
    telephone VARCHAR(20),
    numero_licence VARCHAR(20),
    photo_base64 LONGTEXT
);
