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
        pharmacies.add(new Pharmacie(1, "Pharmacie de Gueliz", "Avenue Mohammed V, Gueliz, Marrakech", "0,6 km", false, "0524430001"));
        pharmacies.add(new Pharmacie(2, "Pharmacie Al Moussafirine", "Rue de la Liberte, Hivernage, Marrakech", "1,2 km", true, "0524430002"));
        pharmacies.add(new Pharmacie(3, "Pharmacie de la Medina", "Place Jemaa El Fna, Medina, Marrakech", "2,1 km", false, "0524430003"));
        pharmacies.add(new Pharmacie(4, "Pharmacie de la Gare", "Avenue Hassan II, Gare, Marrakech", "3,4 km", true, "0524430004"));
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
