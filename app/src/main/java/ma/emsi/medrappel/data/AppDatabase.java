/*
 * Projet       : MedRappel
 * Fichier      : AppDatabase.java
 * Description  : Base de donnees Room locale (medicaments et prises)
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import ma.emsi.medrappel.model.Medicament;
import ma.emsi.medrappel.model.Prise;

@Database(entities = {Medicament.class, Prise.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract MedicamentDao medicamentDao();

    public abstract PriseDao priseDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "medrappel.db")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
