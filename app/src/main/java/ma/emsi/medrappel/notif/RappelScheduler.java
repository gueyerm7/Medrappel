/*
 * Projet       : MedRappel
 * Fichier      : RappelScheduler.java
 * Description  : Programmation des alarmes de rappel de prise (AlarmManager)
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel.notif;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;
import java.util.Locale;

import ma.emsi.medrappel.R;
import ma.emsi.medrappel.model.Medicament;

/**
 * Planifie une alarme a l'heure de rappel du medicament.
 * Alarme exacte si la permission speciale est accordee (Android 12+),
 * sinon alarme inexacte en repli (fenetre jusqu'a 1h sur Android 12+).
 */
public final class RappelScheduler {

    public static final String CHANNEL_ID = "rappels_medicaments";
    public static final String EXTRA_ID = "extra_rappel_id";
    public static final String EXTRA_NOM = "extra_rappel_nom";

    private RappelScheduler() {
    }

    public static void creerCanal(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null || manager.getNotificationChannel(CHANNEL_ID) != null) {
            return;
        }
        NotificationChannel canal = new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.canal_rappels),
                NotificationManager.IMPORTANCE_HIGH);
        canal.setDescription(context.getString(R.string.canal_rappels));
        manager.createNotificationChannel(canal);
    }

    public static void planifier(Context context, Medicament medicament) {
        if (medicament == null || !medicament.isRappelActif()) {
            return;
        }

        String[] parties = medicament.getHeureRappel().trim().split(":");
        if (parties.length != 2) {
            return;
        }
        int heure;
        int minute;
        try {
            heure = Integer.parseInt(parties[0]);
            minute = Integer.parseInt(parties[1]);
        } catch (NumberFormatException e) {
            return;
        }

        Calendar maintenant = Calendar.getInstance();
        Calendar cible = Calendar.getInstance();
        cible.set(Calendar.HOUR_OF_DAY, heure);
        cible.set(Calendar.MINUTE, minute);
        cible.set(Calendar.SECOND, 0);
        cible.set(Calendar.MILLISECOND, 0);
        if (!cible.after(maintenant)) {
            cible.add(Calendar.DAY_OF_YEAR, 1);
        }

        PendingIntent pendingIntent = pendingIntent(context, medicament);
        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }
        try {
            if (alarmesExactesAutorisees(alarmManager)) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, cible.getTimeInMillis(), pendingIntent);
            } else {
                alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, cible.getTimeInMillis(), pendingIntent);
            }
        } catch (RuntimeException e) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, cible.getTimeInMillis(), pendingIntent);
        }
    }

    public static boolean alarmesExactesAutorisees(AlarmManager alarmManager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager == null) {
            return Build.VERSION.SDK_INT < Build.VERSION_CODES.S;
        }
        try {
            return alarmManager.canScheduleExactAlarms();
        } catch (RuntimeException e) {
            return false;
        }
    }

    public static void annuler(Context context, int medicamentId) {
        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }
        PendingIntent pendingIntent = pendingIntent(context, medicamentId, null);
        alarmManager.cancel(pendingIntent);
        pendingIntent.cancel();
    }

    private static PendingIntent pendingIntent(Context context, Medicament medicament) {
        return pendingIntent(context, medicament.getId(), medicament.getNom());
    }

    private static PendingIntent pendingIntent(Context context, int medicamentId, String nom) {
        Intent intent = new Intent(context, RappelReceiver.class);
        intent.putExtra(EXTRA_ID, medicamentId);
        intent.putExtra(EXTRA_NOM, nom);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(context, medicamentId, intent, flags);
    }

    static String prochaineOccurrenceTexte(Medicament medicament) {
        return String.format(Locale.FRANCE, "%s %s",
                medicament.getNom(), medicament.getHeureRappel());
    }
}
