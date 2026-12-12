/*
 * Projet       : MedRappel
 * Fichier      : PriseRepository.java
 * Description  : Dépôt Room de l'historique des prises (persistance locale, étape 3)
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ma.emsi.medrappel.model.Prise;

/**
 * Les prises sont persistées dans la même base Room que les médicaments.
 * Les opérations ont lieu hors thread principal, résultats rendus via callbacks.
 */
public final class PriseRepository {

    public interface Callback<T> {
        void onResult(T result);
    }

    private static PriseRepository instance;

    private final PriseDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private PriseRepository(Context context) {
        dao = AppDatabase.getInstance(context).priseDao();
        // Premier lancement : insérer les prises de démonstration si la base est vide.
        executor.execute(() -> {
            if (dao.count() == 0) {
                long maintenant = System.currentTimeMillis();
                dao.insert(new Prise(0, "Doliprane", maintenant - 2 * 60 * 60 * 1000L, Prise.STATUT_PRISE));
                dao.insert(new Prise(0, "Vitamine D", maintenant - 26 * 60 * 60 * 1000L, Prise.STATUT_PRISE));
                dao.insert(new Prise(0, "Amoxicilline", maintenant - 50 * 60 * 60 * 1000L, Prise.STATUT_MANQUEE));
                dao.insert(new Prise(0, "Sirop Toux", maintenant - 74 * 60 * 60 * 1000L, Prise.STATUT_REPORTEE));
            }
        });
    }

    public static synchronized PriseRepository getInstance(Context context) {
        if (instance == null) {
            instance = new PriseRepository(context.getApplicationContext());
        }
        return instance;
    }

    public void getToutes(Callback<List<Prise>> callback) {
        executor.execute(() -> {
            List<Prise> liste = dao.getAll();
            mainHandler.post(() -> callback.onResult(liste));
        });
    }

    public void ajouter(Prise prise, Runnable onDone) {
        executor.execute(() -> {
            dao.insert(prise);
            if (onDone != null) {
                mainHandler.post(onDone);
            }
        });
    }

    public void supprimer(int id, Runnable onDone) {
        executor.execute(() -> {
            dao.deleteById(id);
            if (onDone != null) {
                mainHandler.post(onDone);
            }
        });
    }
}
