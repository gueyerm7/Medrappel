/*
 * Projet       : MedRappel
 * Fichier      : BootReceiver.java
 * Description  : Reprogrammation des rappels apres le redemarrage de l'appareil
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel.notif;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import java.util.List;

import ma.emsi.medrappel.data.AppDatabase;
import ma.emsi.medrappel.model.Medicament;

/**
 * Les alarmes Android ne survivent pas a un redemarrage de l'appareil :
 * ce recepteur relit la base Room au demarrage et reprogramme chaque rappel actif.
 */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }
        Context appContext = context.getApplicationContext();
        new Thread(() -> {
            List<Medicament> medicaments =
                    AppDatabase.getInstance(appContext).medicamentDao().getAll();
            for (Medicament medicament : medicaments) {
                RappelScheduler.planifier(appContext, medicament);
            }
        }).start();
    }
}
