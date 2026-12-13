/*
 * Projet       : MedRappel
 * Fichier      : ValidationMedicament.java
 * Description  : Regles de validation du formulaire (etape 5, testees unitairement)
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Methodes pures de validation, sans aucune dependance Android :
 * elles sont couvertes par les tests unitaires (app/src/test).
 */
public final class ValidationMedicament {

    private ValidationMedicament() {
    }

    /** Quantite valide : entier strictement positif. Retourne null si invalide. */
    public static Integer parserQuantite(String texte) {
        if (texte == null) {
            return null;
        }
        try {
            int valeur = Integer.parseInt(texte.trim());
            return valeur > 0 ? valeur : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Seuil d'alerte : vide vaut 0 ; sinon entier positif ou nul. Null si invalide. */
    public static Integer parserSeuil(String texte) {
        if (texte == null || texte.trim().isEmpty()) {
            return 0;
        }
        try {
            int valeur = Integer.parseInt(texte.trim());
            return valeur >= 0 ? valeur : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Code-barres optionnel : vide accepte, sinon 8 a 14 chiffres (EAN-8, UPC-A, EAN-13...). */
    public static boolean codeBarresValide(String code) {
        if (code == null || code.trim().isEmpty()) {
            return true;
        }
        return code.trim().matches("\\d{8,14}");
    }

    public static boolean datePeremptionValide(String texte) {
        return datePeremptionValide(texte, Calendar.getInstance());
    }

    /**
     * Date de peremption acceptee : format complet jj/MM/yyyy (DatePicker, non passee)
     * ou mois/annee MM/yyyy (anciennes donnees de demonstration, mois courant accepte).
     */
    public static boolean datePeremptionValide(String texte, Calendar maintenant) {
        if (texte == null) {
            return false;
        }
        String t = texte.trim();
        Date date = essayerFormats(t);
        if (date == null) {
            return false;
        }
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        if (t.matches("\\d{2}/\\d{4}")) {
            int annee = c.get(Calendar.YEAR);
            int mois = c.get(Calendar.MONTH);
            int anneeRef = maintenant.get(Calendar.YEAR);
            int moisRef = maintenant.get(Calendar.MONTH);
            return annee > anneeRef || (annee == anneeRef && mois >= moisRef);
        }
        return !debutJour(c).before(debutJour(maintenant));
    }

    private static Date essayerFormats(String texte) {
        String[] formats = {"dd/MM/yyyy", "MM/yyyy"};
        for (String format : formats) {
            SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.FRANCE);
            sdf.setLenient(false);
            try {
                return sdf.parse(texte);
            } catch (ParseException ignored) {
                // essayer le format suivant
            }
        }
        return null;
    }

    private static Calendar debutJour(Calendar c) {
        Calendar copie = (Calendar) c.clone();
        copie.set(Calendar.HOUR_OF_DAY, 0);
        copie.set(Calendar.MINUTE, 0);
        copie.set(Calendar.SECOND, 0);
        copie.set(Calendar.MILLISECOND, 0);
        return copie;
    }
}
