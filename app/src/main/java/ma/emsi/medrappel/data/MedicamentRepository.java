/*
 * Projet       : MedRappel
 * Fichier      : MedicamentRepository.java
 * Description  : Dépôt Room des médicaments (persistance locale, étape 3)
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

import ma.emsi.medrappel.model.Medicament;
import ma.emsi.medrappel.notif.RappelScheduler;

/**
 * Les médicaments sont persistés dans une base Room (SQLite).
 * Toutes les opérations ont lieu sur un thread d'arrière-plan ;
 * les résultats sont rendus sur le thread principal via les callbacks.
 */
public final class MedicamentRepository {

    public interface Callback<T> {
        void onResult(T result);
    }

    private static MedicamentRepository instance;

    private final Context appContext;
    private final MedicamentDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private MedicamentRepository(Context context) {
        appContext = context.getApplicationContext();
        dao = AppDatabase.getInstance(appContext).medicamentDao();
        // Premier lancement : insérer les médicaments de démonstration si la base est vide.
        executor.execute(() -> {
            if (dao.count() == 0) {
                Medicament[] demo = {
                        new Medicament(0, "Doliprane", "Comprimé", "500 mg", 12, 4,
                                "08/2027", "20:00", "1 comprimé matin et soir", "Matin", "3400930001234"),
                        new Medicament(0, "Amoxicilline", "Comprimé", "1 g", 4, 5,
                                "02/2027", "08:00", "1 comprimé matin et soir", "Matin", "3400930005678"),
                        new Medicament(0, "Vitamine D", "Gélule", "1000 UI", 20, 5,
                                "12/2026", "12:30", "1 gélule par jour", "Midi", "3400930009012"),
                        new Medicament(0, "Sirop Toux", "Sirop", "150 ml", 1, 2,
                                "05/2027", "21:00", "1 cuillère le soir", "Soir", "3400930003456"),
                        new Medicament(0, "Ventoline", "Spray", "100 µg", 2, 1,
                                "09/2027", "", "2 bouffées si nécessaire", "Midi", "3400930007890")
                };
                for (Medicament medicament : demo) {
                    medicament.setId((int) dao.insert(medicament));
                    RappelScheduler.planifier(appContext, medicament);
                }
            }
        });
    }

    public static synchronized MedicamentRepository getInstance(Context context) {
        if (instance == null) {
            instance = new MedicamentRepository(context.getApplicationContext());
        }
        return instance;
    }

    public void getTous(Callback<List<Medicament>> callback) {
        executor.execute(() -> {
            List<Medicament> liste = dao.getAll();
            mainHandler.post(() -> callback.onResult(liste));
        });
    }

    public void getParId(int id, Callback<Medicament> callback) {
        executor.execute(() -> {
            Medicament medicament = dao.getById(id);
            mainHandler.post(() -> callback.onResult(medicament));
        });
    }

    public void getParCodeBarres(String code, Callback<Medicament> callback) {
        executor.execute(() -> {
            Medicament medicament = dao.getByCodeBarres(code);
            mainHandler.post(() -> callback.onResult(medicament));
        });
    }

    public void decrementerStock(int id, Callback<Integer> callback) {
        executor.execute(() -> {
            int lignes = dao.decrementerStock(id);
            mainHandler.post(() -> callback.onResult(lignes));
        });
    }

    public void incrementerStock(int id, Runnable onDone) {
        executor.execute(() -> {
            dao.incrementerStock(id);
            postMain(onDone);
        });
    }

    public void ajouter(Medicament medicament, Runnable onDone) {
        executor.execute(() -> {
            dao.insert(medicament);
            postMain(onDone);
        });
    }

    public void ajouter(Medicament medicament, Callback<Long> callback) {
        executor.execute(() -> {
            long idGenere = dao.insert(medicament);
            medicament.setId((int) idGenere);
            mainHandler.post(() -> callback.onResult(idGenere));
        });
    }

    public void modifier(Medicament medicament, Runnable onDone) {
        executor.execute(() -> {
            dao.update(medicament);
            postMain(onDone);
        });
    }

    public void supprimer(int id, Runnable onDone) {
        executor.execute(() -> {
            dao.deleteById(id);
            postMain(onDone);
        });
    }

    public void getNombreAlertesStock(Callback<Integer> callback) {
        executor.execute(() -> {
            int total = dao.countAlertesStock();
            mainHandler.post(() -> callback.onResult(total));
        });
    }

    private void postMain(Runnable action) {
        if (action != null) {
            mainHandler.post(action);
        }
    }
}
