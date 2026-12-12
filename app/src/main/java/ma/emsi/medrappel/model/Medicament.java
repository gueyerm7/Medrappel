/*
 * Projet       : MedRappel
 * Fichier      : Medicament.java
 * Description  : Modèle représentant un médicament de l'armoire à pharmacie
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "medicaments")
public class Medicament implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String nom;
    private String forme;
    private String dosage;
    private int quantite;
    private int seuilAlerte;
    private String datePeremption;
    private String heureRappel;
    private String posologie;
    private String moment;
    private String codeBarres;

    public Medicament() {
    }

    public Medicament(int id, String nom, String forme, String dosage, int quantite,
                      int seuilAlerte, String datePeremption, String heureRappel,
                      String posologie, String moment, String codeBarres) {
        this.id = id;
        this.nom = nom;
        this.forme = forme;
        this.dosage = dosage;
        this.quantite = quantite;
        this.seuilAlerte = seuilAlerte;
        this.datePeremption = datePeremption;
        this.heureRappel = heureRappel;
        this.posologie = posologie;
        this.moment = moment;
        this.codeBarres = codeBarres;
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

    public String getForme() {
        return forme;
    }

    public void setForme(String forme) {
        this.forme = forme;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public int getSeuilAlerte() {
        return seuilAlerte;
    }

    public void setSeuilAlerte(int seuilAlerte) {
        this.seuilAlerte = seuilAlerte;
    }

    public String getDatePeremption() {
        return datePeremption;
    }

    public void setDatePeremption(String datePeremption) {
        this.datePeremption = datePeremption;
    }

    public String getHeureRappel() {
        return heureRappel;
    }

    public void setHeureRappel(String heureRappel) {
        this.heureRappel = heureRappel;
    }

    public String getPosologie() {
        return posologie;
    }

    public void setPosologie(String posologie) {
        this.posologie = posologie;
    }

    public String getMoment() {
        return moment;
    }

    public void setMoment(String moment) {
        this.moment = moment;
    }

    public String getCodeBarres() {
        return codeBarres;
    }

    public void setCodeBarres(String codeBarres) {
        this.codeBarres = codeBarres;
    }

    public boolean isStockBas() {
        return quantite <= seuilAlerte;
    }

    public boolean isRappelActif() {
        return heureRappel != null && !heureRappel.trim().isEmpty();
    }
}
