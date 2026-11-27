/*
 * Projet       : MedRappel
 * Fichier      : AccueilActivity.java
 * Description  : Etape 2 - ecran d'accueil : interface, liste et menus (sans logique metier)
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;

import com.google.android.material.appbar.MaterialToolbar;

public class AccueilActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accueil);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ListView liste = findViewById(R.id.listMedicaments);
        liste.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,
                new String[]{
                        "Doliprane — 500 mg — stock 12",
                        "Amoxicilline — 1 g — stock 4",
                        "Vitamine D — 1000 UI — stock 20",
                        "Sirop Toux — 150 ml — stock 1"
                }));
        liste.setEmptyView(findViewById(R.id.tvVide));

        liste.setOnItemLongClickListener((parent, vue, position, id) -> {
            PopupMenu popup = new PopupMenu(this, vue);
            popup.inflate(R.menu.menu_item_medicament);
            popup.setOnMenuItemClickListener(item -> {
                confirmerSuppression();
                return true;
            });
            popup.show();
            return true;
        });

        findViewById(R.id.fabAjouter).setOnClickListener(v ->
                startActivity(new Intent(this, AjoutMedicamentActivity.class)));
    }

    private void confirmerSuppression() {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer le médicament ?")
                .setMessage("Confirmation de suppression — démonstration de l'interface.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (dialog, which) ->
                        Toast.makeText(this, "Médicament supprimé (démo)", Toast.LENGTH_SHORT).show())
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_accueil, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_ajouter) {
            startActivity(new Intent(this, AjoutMedicamentActivity.class));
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
            new AlertDialog.Builder(this)
                    .setTitle("À propos")
                    .setMessage("MedRappel — étape 2 : interfaces et navigation.")
                    .setPositiveButton("Fermer", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
