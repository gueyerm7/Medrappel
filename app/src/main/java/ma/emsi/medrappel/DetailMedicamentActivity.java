/*
 * Projet       : MedRappel
 * Fichier      : DetailMedicamentActivity.java
 * Description  : Etape 2 - fiche détaillée : interface et boutons de démonstration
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
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class DetailMedicamentActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_medicament);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        findViewById(R.id.btnModifier).setOnClickListener(v ->
                startActivity(new Intent(this, AjoutMedicamentActivity.class)));
        findViewById(R.id.btnSupprimer).setOnClickListener(v -> confirmerSuppression());
    }

    private void confirmerSuppression() {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer ce médicament ?")
                .setMessage("Confirmation de suppression — démonstration de l'interface.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    Toast.makeText(this, "Supprimé (démo)", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_modifier) {
            startActivity(new Intent(this, AjoutMedicamentActivity.class));
            return true;
        }
        if (id == R.id.action_supprimer) {
            confirmerSuppression();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
