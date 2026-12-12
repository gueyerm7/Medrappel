/*
 * Projet       : MedRappel
 * Fichier      : RappelReceiver.java
 * Description  : Reception des alarmes de rappel et affichage de la notification
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel.notif;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

import ma.emsi.medrappel.AccueilActivity;
import ma.emsi.medrappel.R;

public class RappelReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        int medicamentId = intent.getIntExtra(RappelScheduler.EXTRA_ID, 0);
        String nom = intent.getStringExtra(RappelScheduler.EXTRA_NOM);
        if (nom == null || nom.isEmpty()) {
            nom = "";
        }

        RappelScheduler.creerCanal(context);

        Intent ouverture = new Intent(context, AccueilActivity.class);
        ouverture.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent contenu = PendingIntent.getActivity(
                context, medicamentId, ouverture, flags);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context,
                RappelScheduler.CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(context.getString(R.string.rappel_notif_titre))
                .setContentText(context.getString(R.string.rappel_notif_texte, nom))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(contenu)
                .setAutoCancel(true);

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(medicamentId, builder.build());
        }
    }
}
