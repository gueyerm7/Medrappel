/*
 * Projet       : MedRappel
 * Fichier      : PharmacieActivity.java
 * Description  : Écran de recherche des pharmacies et ouverture de la carte
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import ma.emsi.medrappel.adapter.PharmacieAdapter;
import ma.emsi.medrappel.data.PharmacieRepository;
import ma.emsi.medrappel.model.Pharmacie;

public class PharmacieActivity extends AppCompatActivity {

    private PharmacieAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacie);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        ListView listPharmacies = findViewById(R.id.listPharmacies);
        adapter = new PharmacieAdapter(this, PharmacieRepository.getInstance().getToutes());
        listPharmacies.setAdapter(adapter);

        listPharmacies.setOnItemClickListener((parent, view, position, id) ->
                afficherActions(adapter.getItem(position)));

        findViewById(R.id.btnCarte).setOnClickListener(v -> ouvrirCarte("pharmacie"));
    }

    private void afficherActions(Pharmacie pharmacie) {
        new AlertDialog.Builder(this)
                .setTitle(pharmacie.getNom())
                .setItems(new String[]{getString(R.string.itineraire), getString(R.string.appeler)},
                        (dialog, which) -> {
                            if (which == 0) {
                                ouvrirCarte(pharmacie.getNom() + ", " + pharmacie.getAdresse());
                            } else {
                                appeler(pharmacie.getTelephone());
                            }
                        })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }

    private void ouvrirCarte(String requete) {
        Intent intent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("geo:0,0?q=" + Uri.encode(requete)));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.aucune_app_carte, Toast.LENGTH_SHORT).show();
        }
    }

    private void appeler(String numero) {
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + numero));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.aucune_app_tel, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_pharmacie, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_ouvrir_carte) {
            ouvrirCarte("pharmacie");
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
