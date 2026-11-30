/*
 * Projet       : MedRappel
 * Fichier      : PharmacieRepository.java
 * Description  : Dépôt en mémoire des pharmacies de démonstration
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel.data;

import java.util.ArrayList;
import java.util.List;

import ma.emsi.medrappel.model.Pharmacie;

public final class PharmacieRepository {

    private static PharmacieRepository instance;

    private final List<Pharmacie> pharmacies = new ArrayList<>();

    private PharmacieRepository() {
        pharmacies.add(new Pharmacie(1, "Pharmacie Centrale", "12 avenue Hassan II, Casablanca", "0,6 km", false, "0522000001"));
        pharmacies.add(new Pharmacie(2, "Pharmacie du Parc", "45 boulevard Zerktouni, Casablanca", "1,2 km", true, "0522000002"));
        pharmacies.add(new Pharmacie(3, "Pharmacie Al Amal", "8 rue Ibn Battouta, Casablanca", "2,1 km", false, "0522000003"));
        pharmacies.add(new Pharmacie(4, "Pharmacie de la Gare", "Place de la gare, Casablanca", "3,4 km", true, "0522000004"));
    }

    public static synchronized PharmacieRepository getInstance() {
        if (instance == null) {
            instance = new PharmacieRepository();
        }
        return instance;
    }

    public List<Pharmacie> getToutes() {
        return pharmacies;
    }
}
