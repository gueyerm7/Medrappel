/*
 * Projet       : MedRappel
 * Fichier      : AccueilActivity.java
 * Description  : Écran d'accueil : liste des médicaments, menus et navigation
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel;

import android.Manifest;
import android.app.AlarmManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import ma.emsi.medrappel.adapter.MedicamentAdapter;
import ma.emsi.medrappel.data.MedicamentRepository;
import ma.emsi.medrappel.model.Medicament;
import ma.emsi.medrappel.notif.RappelScheduler;

public class AccueilActivity extends AppCompatActivity {

    private static final String TAG = "CycleVie";
    private static final int REQUEST_AJOUT = 101;
    private static final int REQUEST_NOTIF = 301;
    private static final int REQUEST_ALARME_EXACT = 302;

    private MedicamentRepository repository;
    private MedicamentAdapter adapter;
    private final List<Medicament> medicaments = new ArrayList<>();
    private TextView tvResume;
    private ListView listMedicaments;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accueil);
        Log.d(TAG, "AccueilActivity : onCreate()");

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        repository = MedicamentRepository.getInstance(this);

        RappelScheduler.creerCanal(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this,
                        Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIF);
        }
        demanderAlarmesExactes();
        tvResume = findViewById(R.id.tvResume);
        listMedicaments = findViewById(R.id.listMedicaments);
        progress = findViewById(R.id.progressAccueil);

        adapter = new MedicamentAdapter(this, medicaments);
        listMedicaments.setAdapter(adapter);
        listMedicaments.setEmptyView(findViewById(R.id.tvVide));

        listMedicaments.setOnItemClickListener((parent, view, position, id) ->
                ouvrirDetail(adapter.getItem(position)));

        listMedicaments.setOnItemLongClickListener((parent, view, position, id) -> {
            afficherMenuContextuel(view, adapter.getItem(position));
            return true;
        });

        FloatingActionButton fab = findViewById(R.id.fabAjouter);
        fab.setOnClickListener(v -> ouvrirAjout());
    }

    /**
     * Android 12+ exige une autorisation speciale pour les alarmes exactes.
     * On ouvre l'ecran systeme dedie ; si l'utilisateur refuse, les rappels
     * restent programmes en mode inexact (repli dans RappelScheduler).
     */
    private void demanderAlarmesExactes() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return;
        }
        AlarmManager alarmManager =
                (AlarmManager) getSystemService(ALARM_SERVICE);
        if (alarmManager == null || RappelScheduler.alarmesExactesAutorisees(alarmManager)) {
            return;
        }
        try {
            Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, REQUEST_ALARME_EXACT);
        } catch (Exception ignored) {
            // Ecran indisponible sur ce terminal : repli inexact silencieux.
        }
    }

    private void rafraichir() {
        progress.setVisibility(View.VISIBLE);
        repository.getTous(liste -> {
            progress.setVisibility(View.GONE);
            medicaments.clear();
            medicaments.addAll(liste);
            adapter.notifyDataSetChanged();

            int alertes = 0;
            for (Medicament medicament : medicaments) {
                if (medicament.isStockBas()) {
                    alertes++;
                }
            }
            tvResume.setText(getString(R.string.resume_armoire, medicaments.size(), alertes));
        });
    }

    private void ouvrirDetail(Medicament medicament) {
        Intent intent = new Intent(this, DetailMedicamentActivity.class);
        intent.putExtra(DetailMedicamentActivity.EXTRA_ID, medicament.getId());
        intent.putExtra(DetailMedicamentActivity.EXTRA_NOM, medicament.getNom());
        startActivity(intent);
    }

    private void ouvrirAjout() {
        Intent intent = new Intent(this, AjoutMedicamentActivity.class);
        startActivityForResult(intent, REQUEST_AJOUT);
    }

    private void ouvrirModification(Medicament medicament) {
        Intent intent = new Intent(this, AjoutMedicamentActivity.class);
        intent.putExtra(AjoutMedicamentActivity.EXTRA_ID, medicament.getId());
        startActivityForResult(intent, REQUEST_AJOUT);
    }

    private void afficherMenuContextuel(View ancre, Medicament medicament) {
        PopupMenu popupMenu = new PopupMenu(this, ancre);
        popupMenu.getMenuInflater().inflate(R.menu.menu_item_medicament, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_modifier) {
                ouvrirModification(medicament);
                return true;
            }
            if (item.getItemId() == R.id.action_supprimer) {
                confirmerSuppression(medicament);
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    private void confirmerSuppression(Medicament medicament) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.supprimer_titre)
                .setMessage(getString(R.string.supprimer_message, medicament.getNom()))
                .setNegativeButton(R.string.annuler, null)
                .setPositiveButton(R.string.supprimer, (dialog, which) -> {
                    repository.supprimer(medicament.getId(), () -> {
                        RappelScheduler.annuler(this, medicament.getId());
                        rafraichir();
                        Toast.makeText(this, R.string.medicament_supprime, Toast.LENGTH_SHORT).show();
                    });
                })
                .show();
    }

    private void afficherAPropos() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.a_propos)
                .setMessage(R.string.apropos_message)
                .setPositiveButton(R.string.fermer, null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_accueil, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_ajouter) {
            ouvrirAjout();
            return true;
        }
        if (id == R.id.action_historique) {
            startActivity(new Intent(this, HistoriqueActivity.class));
            return true;
        }
        if (id == R.id.action_pharmacies) {
            startActivity(new Intent(this, PharmacieActivity.class));
            return true;
        }
        if (id == R.id.action_apropos) {
            afficherAPropos();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_AJOUT && resultCode == RESULT_OK && data != null) {
            String message = data.getStringExtra(AjoutMedicamentActivity.EXTRA_MESSAGE);
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "AccueilActivity : onStart()");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "AccueilActivity : onResume()");
        rafraichir();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "AccueilActivity : onPause()");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "AccueilActivity : onStop()");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "AccueilActivity : onDestroy()");
    }
}
