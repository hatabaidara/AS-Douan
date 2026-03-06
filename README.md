# 🏋️ AS Douan - Application de Gestion de Salle de Sport

## Description
Application Java Swing pour gérer les membres et paiements d'une salle de sport. Inclut inscription, CRUD, recherche, photos, paiements mensuels, alertes de retard et statistiques.

## Technologies
- Java 11+
- Java Swing (interface)
- MySQL Community Server (base de données)
- JDBC (connexion DB)

## Structure des Fichiers
- `src/Main.java` : Point d'entrée
- `src/DatabaseConnection.java` : Connexion MySQL
- `src/Member.java` : Modèle Membre
- `src/MemberDAO.java` : DAO pour Membres
- `src/GymDashboard.java` : Interface principale avec onglets
- `src/Payment.java` : Modèle Paiement
- `src/PaymentDAO.java` : DAO pour Paiements
- `src/PaymentPanel.java` : Panneau Paiements
- `src/ReportsPanel.java` : Panneau Rapports et Export
- `gym_db.sql` : Script création DB membres
- `paiements.sql` : Script création table paiements
- `sample_data.sql` : Données d'exemple

## Installation et Configuration
1. **Installez MySQL** : Téléchargez depuis https://dev.mysql.com/downloads/mysql/
2. **Créez la DB** : Exécutez `gym_db.sql` et `paiements.sql` dans MySQL Workbench ou CLI.
3. **Insérez données exemple** : Exécutez `sample_data.sql`.
4. **Téléchargez JDBC** : mysql-connector-java-8.x.jar depuis https://dev.mysql.com/downloads/connector/j/
5. **Configurez IntelliJ** :
   - Ouvrez le projet.
   - Ajoutez le JAR JDBC : Project Structure > Libraries > + > Java > sélectionnez le JAR.
   - Modifiez `DatabaseConnection.java` si nécessaire (URL, USER, PASSWORD).

## Lancement
- Ouvrez `Main.java` dans IntelliJ.
- Exécutez (Run).
- L'interface s'ouvre avec onglets Membres, Paiements et Rapports.

## Fonctionnalités
### Onglet Membres
- Formulaire : Licence auto, Nom, Prénom, Téléphone, Mensualité, Photo.
- Tableau : Liste avec recherche.
- Actions : Ajouter, Modifier, Supprimer, Réinitialiser.

### Onglet Paiements
- Formulaire : ID Membre, Montant, Statut, Mode, Mois.
- Tableau : Liste avec recherche.
- Actions : Ajouter, Modifier, Supprimer, Réinitialiser.
- Alertes : Bouton pour retards et stats mensuelles.

### Onglet Rapports
- Générer rapport mensuel avec stats membres et paiements.
- Exporter membres en CSV.
- Exporter paiements en CSV.

## Notes
- Dates dynamiques (ex. mois actuel).
- Validation des champs.
- Messages d'erreur/succès.
- Barre de progression pendant DB opérations.

## Dépannage
- **Erreur connexion DB** : Vérifiez MySQL en cours, paramètres dans `DatabaseConnection.java`.
- **JAR manquant** : Ajoutez mysql-connector-java-8.x.jar.
- **Erreurs compilation** : Vérifiez Java 11+.

Pour support, partagez les logs d'erreur.
