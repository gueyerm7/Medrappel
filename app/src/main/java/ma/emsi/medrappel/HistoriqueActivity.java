/*
 * Projet       : MedRappel
 * Fichier      : HistoriqueActivity.java
 * Description  : Écran de l'historique des prises avec tri et ajout de prise
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

import ma.emsi.medrappel.adapter.PriseAdapter;
import ma.emsi.medrappel.data.MedicamentRepository;
import ma.emsi.medrappel.data.PriseRepository;
import ma.emsi.medrappel.model.Medicament;
import ma.emsi.medrappel.model.Prise;

public class HistoriqueActivity extends AppCompatActivity {

    private PriseRepository priseRepository;
    private MedicamentRepository medicamentRepository;
    private PriseAdapter adapter;
    private List<Prise> prises = new ArrayList<>();
    private TextView tvResume;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historique);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        priseRepository = PriseRepository.getInstance(this);
        medicamentRepository = MedicamentRepository.getInstance(this);
        tvResume = findViewById(R.id.tvResume);

        ListView listPrises = findViewById(R.id.listPrises);
        adapter = new PriseAdapter(this, prises);
        listPrises.setAdapter(adapter);
        listPrises.setEmptyView(findViewById(R.id.tvVide));

        listPrises.setOnItemLongClickListener((parent, view, position, id) -> {
            confirmerSuppression(adapter.getItem(position));
            return true;
        });

        FloatingActionButton fab = findViewById(R.id.fabAjouter);
        fab.setOnClickListener(v -> ajouterPrise());

        chargerPrises();
    }

    private void majResume() {
        tvResume.setText(getString(R.string.historique_resume, prises.size()));
    }

    private void chargerPrises() {
        priseRepository.getToutes(liste -> {
            prises.clear();
            prises.addAll(liste);
            adapter.notifyDataSetChanged();
            majResume();
        });
    }

    private void ajouterPrise() {
        medicamentRepository.getTous(medicaments -> {
            if (medicaments.isEmpty()) {
                Toast.makeText(this, R.string.aucun_medicament_pour_prise, Toast.LENGTH_SHORT).show();
                return;
            }

            final String[] noms = new String[medicaments.size()];
            for (int i = 0; i < medicaments.size(); i++) {
                noms[i] = medicaments.get(i).getNom();
            }

            new AlertDialog.Builder(this)
                    .setTitle(R.string.choisir_medicament)
                    .setItems(noms, (dialog, which) -> {
                        Medicament choisi = medicaments.get(which);
                        choisirDate(choisi.getId(), choisi.getNom());
                    })
                    .setNegativeButton(R.string.annuler, null)
                    .show();
        });
    }

    private void choisirDate(int medicamentId, String nomMedicament) {
        Calendar calendrier = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) ->
                choisirHeure(medicamentId, nomMedicament, year, month, dayOfMonth),
                calendrier.get(Calendar.YEAR), calendrier.get(Calendar.MONTH),
                calendrier.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void choisirHeure(int medicamentId, String nomMedicament, int year, int month, int dayOfMonth) {
        Calendar calendrier = Calendar.getInstance();
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            Calendar datePrise = Calendar.getInstance();
            datePrise.set(year, month, dayOfMonth, hourOfDay, minute, 0);
            datePrise.set(Calendar.MILLISECOND, 0);

            Prise nouvelle = new Prise(0, nomMedicament,
                    datePrise.getTimeInMillis(), Prise.STATUT_PRISE);
            nouvelle.setMedicamentId(medicamentId);
            priseRepository.ajouter(nouvelle, () ->
                    medicamentRepository.decrementerStock(medicamentId, lignes -> {
                        chargerPrises();
                        if (lignes > 0) {
                            Toast.makeText(this, R.string.prise_ajoutee_stock,
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, R.string.prise_stock_epuise,
                                    Toast.LENGTH_SHORT).show();
                        }
                    }));
        }, calendrier.get(Calendar.HOUR_OF_DAY), calendrier.get(Calendar.MINUTE), true).show();
    }

    private void confirmerSuppression(Prise prise) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.supprimer_prise_titre)
                .setMessage(getString(R.string.supprimer_prise_message,
                        prise.getNomMedicament(), prise.getDateTexte(), prise.getHeureTexte()))
                .setNegativeButton(R.string.annuler, null)
                .setPositiveButton(R.string.supprimer, (dialog, which) -> {
                    int medicamentId = prise.getMedicamentId();
                    priseRepository.supprimer(prise.getId(), () -> {
                        if (medicamentId > 0) {
                            medicamentRepository.incrementerStock(medicamentId, () -> {
                                chargerPrises();
                                Toast.makeText(this, R.string.prise_supprimee,
                                        Toast.LENGTH_SHORT).show();
                            });
                        } else {
                            chargerPrises();
                            Toast.makeText(this, R.string.prise_supprimee,
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    private void trierParDate() {
        Collections.sort(prises, (p1, p2) -> Long.compare(p2.getDateHeure(), p1.getDateHeure()));
        adapter.notifyDataSetChanged();
        Toast.makeText(this, R.string.tri_effectue, Toast.LENGTH_SHORT).show();
    }

    private void trierParNom() {
        Collections.sort(prises, (p1, p2) -> {
            int comparaison = p1.getNomMedicament().compareToIgnoreCase(p2.getNomMedicament());
            if (comparaison == 0) {
                return Long.compare(p2.getDateHeure(), p1.getDateHeure());
            }
            return comparaison;
        });
        adapter.notifyDataSetChanged();
        Toast.makeText(this, R.string.tri_effectue, Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_historique, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_tri_date) {
            trierParDate();
            return true;
        }
        if (item.getItemId() == R.id.action_tri_nom) {
            trierParNom();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
