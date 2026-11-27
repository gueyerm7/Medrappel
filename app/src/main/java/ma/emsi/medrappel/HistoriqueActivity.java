/*
 * Projet       : MedRappel
 * Fichier      : HistoriqueActivity.java
 * Description  : Etape 2 - historique : liste et menus de démonstration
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

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class HistoriqueActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historique);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ListView liste = findViewById(R.id.listPrises);
        liste.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,
                new String[]{
                        "Doliprane — 30/11/2026 à 20:00",
                        "Vitamine D — 29/11/2026 à 12:30",
                        "Amoxicilline — 28/11/2026 à 08:00"
                }));
        liste.setEmptyView(findViewById(R.id.tvVide));

        findViewById(R.id.fabAjouter).setOnClickListener(v ->
                Toast.makeText(this, "Ajout d'une prise (démo)", Toast.LENGTH_SHORT).show());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_historique, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_tri_date) {
            Toast.makeText(this, "Tri par date (démo)", Toast.LENGTH_SHORT).show();
            return true;
        }
        if (id == R.id.action_tri_nom) {
            Toast.makeText(this, "Tri par nom (démo)", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
