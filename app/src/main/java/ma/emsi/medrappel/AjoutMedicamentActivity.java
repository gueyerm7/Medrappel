/*
 * Projet       : MedRappel
 * Fichier      : AjoutMedicamentActivity.java
 * Description  : Etape 2 - formulaire : widgets, Spinner, DatePicker, TimePicker, menus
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
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.Calendar;

public class AjoutMedicamentActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_medicament);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        Spinner spinner = findViewById(R.id.spinnerForme);
        ArrayAdapter<CharSequence> adaptateur = ArrayAdapter.createFromResource(
                this, R.array.formes, android.R.layout.simple_spinner_item);
        adaptateur.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adaptateur);

        Button btnDate = findViewById(R.id.btnDate);
        btnDate.setOnClickListener(v -> {
            Calendar aujourdHui = Calendar.getInstance();
            new DatePickerDialog(this, (vue, annee, mois, jour) ->
                    btnDate.setText(String.format("%02d/%02d/%04d", jour, mois + 1, annee)),
                    aujourdHui.get(Calendar.YEAR),
                    aujourdHui.get(Calendar.MONTH),
                    aujourdHui.get(Calendar.DAY_OF_MONTH)).show();
        });

        Button btnHeure = findViewById(R.id.btnHeure);
        btnHeure.setOnClickListener(v -> {
            Calendar maintenant = Calendar.getInstance();
            new TimePickerDialog(this, (vue, heure, minute) ->
                    btnHeure.setText(String.format("%02d:%02d", heure, minute)),
                    maintenant.get(Calendar.HOUR_OF_DAY),
                    maintenant.get(Calendar.MINUTE), true).show();
        });

        findViewById(R.id.btnScanner).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Scan simulé")
                        .setItems(R.array.scan_demo, (dialog, which) ->
                                Toast.makeText(this, "Code-barres sélectionné", Toast.LENGTH_SHORT).show())
                        .setNegativeButton("Annuler", null)
                        .show());

        findViewById(R.id.btnEnregistrer).setOnClickListener(v ->
                Toast.makeText(this, "Enregistrement — démonstration de l'interface", Toast.LENGTH_SHORT).show());
        findViewById(R.id.btnAnnuler).setOnClickListener(v -> finish());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_ajout, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_enregistrer) {
            Toast.makeText(this, "Enregistrer (démo)", Toast.LENGTH_SHORT).show();
            return true;
        }
        if (id == R.id.action_annuler) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
