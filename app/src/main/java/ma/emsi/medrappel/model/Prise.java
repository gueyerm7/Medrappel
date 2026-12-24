/*
 * Projet       : MedRappel
 * Fichier      : Prise.java
 * Description  : Modèle représentant une prise de médicament dans l'historique
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@Entity(tableName = "prises")
public class Prise {

    public static final String STATUT_PRISE = "PRISE";
    public static final String STATUT_MANQUEE = "MANQUEE";
    public static final String STATUT_REPORTEE = "REPORTEE";

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int medicamentId;
    private String nomMedicament;
    private long dateHeure;
    private String statut;

    public Prise() {
    }

    public Prise(int id, String nomMedicament, long dateHeure, String statut) {
        this.id = id;
        this.nomMedicament = nomMedicament;
        this.dateHeure = dateHeure;
        this.statut = statut;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMedicamentId() {
        return medicamentId;
    }

    public void setMedicamentId(int medicamentId) {
        this.medicamentId = medicamentId;
    }

    public String getNomMedicament() {
        return nomMedicament;
    }

    public void setNomMedicament(String nomMedicament) {
        this.nomMedicament = nomMedicament;
    }

    public long getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(long dateHeure) {
        this.dateHeure = dateHeure;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getJourTexte() {
        return new SimpleDateFormat("dd", Locale.FRANCE).format(new Date(dateHeure));
    }

    public String getMoisTexte() {
        return new SimpleDateFormat("MMM", Locale.FRANCE)
                .format(new Date(dateHeure))
                .replace(".", "")
                .toUpperCase(Locale.FRANCE);
    }

    public String getDateTexte() {
        return new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(new Date(dateHeure));
    }

    public String getHeureTexte() {
        return new SimpleDateFormat("HH:mm", Locale.FRANCE).format(new Date(dateHeure));
    }
}
