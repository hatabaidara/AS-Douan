/**
 * Modèle représentant un membre de la salle de sport.
 * Contient toutes les informations d'un membre.
 */
public class Member {

    private int id;
    private String licenceNumber;  // Numéro de licence (généré automatiquement)
    private String nom;
    private String prenom;
    private String telephone;
    private double mensualite;
    private String photo;          // Chemin vers la photo du membre
    private String dateInscription;

    // Constructeur vide
    public Member() {}

    // Constructeur complet
    public Member(int id, String licenceNumber, String nom, String prenom,
                  String telephone, double mensualite, String photo, String dateInscription) {
        this.id = id;
        this.licenceNumber = licenceNumber;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.mensualite = mensualite;
        this.photo = photo;
        this.dateInscription = dateInscription;
    }

    // --- Getters et Setters ---

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getLicenceNumber() { return licenceNumber; }
    public void setLicenceNumber(String licenceNumber) { this.licenceNumber = licenceNumber; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public double getMensualite() { return mensualite; }
    public void setMensualite(double mensualite) { this.mensualite = mensualite; }

    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }

    public String getDateInscription() { return dateInscription; }
    public void setDateInscription(String dateInscription) { this.dateInscription = dateInscription; }
}
