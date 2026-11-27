/*
 * Projet       : MedRappel
 * Fichier      : PharmacieActivity.java
 * Description  : Etape 2 - pharmacies : liste, menu contextuel et dialogue
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class PharmacieActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacie);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ListView liste = findViewById(R.id.listPharmacies);
        liste.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,
                new String[]{
                        "Pharmacie Centrale — 05 22 33 44 55",
                        "Pharmacie du Marché — 05 23 45 67 89",
                        "Pharmacie de Garde — 06 12 34 56 78"
                }));
        liste.setOnItemClickListener((parent, vue, position, id) ->
                new AlertDialog.Builder(this)
                        .setTitle("Actions")
                        .setItems(new String[]{"Appeler", "Voir sur la carte"}, (dialog, which) ->
                                Toast.makeText(this, "Action (démo)", Toast.LENGTH_SHORT).show())
                        .setNegativeButton("Annuler", null)
                        .show());

        findViewById(R.id.btnCarte).setOnClickListener(v ->
                Toast.makeText(this, "Carte — démonstration de l'interface", Toast.LENGTH_SHORT).show());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_pharmacie, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_ouvrir_carte) {
            Toast.makeText(this, "Carte (démo)", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
