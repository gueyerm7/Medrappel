/*
 * Projet       : MedRappel
 * Fichier      : Pharmacie.java
 * Description  : Modèle représentant une pharmacie de proximité
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel.model;

public class Pharmacie {

    private int id;
    private String nom;
    private String adresse;
    private String distance;
    private boolean deGarde;
    private String telephone;
    private double latitude;
    private double longitude;

    public Pharmacie() {
    }

    public Pharmacie(int id, String nom, String adresse, String distance,
                     boolean deGarde, String telephone) {
        this.id = id;
        this.nom = nom;
        this.adresse = adresse;
        this.distance = distance;
        this.deGarde = deGarde;
        this.telephone = telephone;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public boolean isDeGarde() {
        return deGarde;
    }

    public void setDeGarde(boolean deGarde) {
        this.deGarde = deGarde;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
}
