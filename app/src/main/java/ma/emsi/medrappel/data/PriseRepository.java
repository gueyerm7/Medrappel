/*
 * Projet       : MedRappel
 * Fichier      : PriseRepository.java
 * Description  : Dépôt en mémoire de l'historique des prises
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel.data;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import ma.emsi.medrappel.model.Prise;

/**
 * Données statiques de démonstration pour l'historique des prises.
 */
public final class PriseRepository {

    private static PriseRepository instance;

    private final List<Prise> prises = new ArrayList<>();
    private int prochainId = 1;

    private PriseRepository() {
        long maintenant = System.currentTimeMillis();
        ajouter(new Prise(0, "Doliprane", maintenant - 2 * 60 * 60 * 1000L, Prise.STATUT_PRISE));
        ajouter(new Prise(0, "Vitamine D", maintenant - 26 * 60 * 60 * 1000L, Prise.STATUT_PRISE));
        ajouter(new Prise(0, "Amoxicilline", maintenant - 50 * 60 * 60 * 1000L, Prise.STATUT_MANQUEE));
        ajouter(new Prise(0, "Sirop Toux", maintenant - 74 * 60 * 60 * 1000L, Prise.STATUT_REPORTEE));
    }

    public static synchronized PriseRepository getInstance() {
        if (instance == null) {
            instance = new PriseRepository();
        }
        return instance;
    }

    public List<Prise> getToutes() {
        return prises;
    }

    public void ajouter(Prise prise) {
        prise.setId(prochainId++);
        prises.add(prise);
    }

    public void supprimer(int id) {
        for (int i = 0; i < prises.size(); i++) {
            if (prises.get(i).getId() == id) {
                prises.remove(i);
                return;
            }
        }
    }
}
