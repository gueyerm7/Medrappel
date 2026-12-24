/*
 * Projet       : MedRappel
 * Fichier      : AjoutMedicamentActivity.java
 * Description  : Écran d'ajout et de modification d'un médicament
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Locale;

import ma.emsi.medrappel.data.MedicamentRepository;
import ma.emsi.medrappel.model.Medicament;
import ma.emsi.medrappel.notif.RappelScheduler;
import ma.emsi.medrappel.util.ValidationMedicament;

public class AjoutMedicamentActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "extra_id";
    public static final String EXTRA_MESSAGE = "extra_message";

    private static final int REQUEST_SCAN = 202;
    private static final int REQUEST_SCAN_PERMISSION = 203;

    private static final String STATE_NOM = "state_nom";
    private static final String STATE_DOSAGE = "state_dosage";
    private static final String STATE_QUANTITE = "state_quantite";
    private static final String STATE_SEUIL = "state_seuil";
    private static final String STATE_POSOLOGIE = "state_posologie";
    private static final String STATE_CODE = "state_code";
    private static final String STATE_FORME = "state_forme";
    private static final String STATE_DATE = "state_date";
    private static final String STATE_HEURE = "state_heure";
    private static final String STATE_RAPPEL = "state_rappel";
    private static final String STATE_MOMENT = "state_moment";

    private MedicamentRepository repository;
    private int idModification = -1;
    private Medicament medicamentExistant;
    private boolean etatRestaure;

    private TextInputLayout tilNom;
    private TextInputLayout tilDosage;
    private TextInputLayout tilQuantite;
    private TextInputLayout tilSeuil;
    private TextInputEditText etNom;
    private TextInputEditText etDosage;
    private TextInputEditText etQuantite;
    private TextInputEditText etSeuil;
    private TextInputEditText etPosologie;
    private TextInputEditText etCodeBarres;
    private Spinner spinnerForme;
    private MaterialButton btnDate;
    private MaterialButton btnHeure;
    private CheckBox checkRappel;
    private RadioGroup radioMoment;

    private String dateChoisie = "";
    private String heureChoisie = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_medicament);

        repository = MedicamentRepository.getInstance(this);
        idModification = getIntent().getIntExtra(EXTRA_ID, -1);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tilNom = findViewById(R.id.tilNom);
        tilDosage = findViewById(R.id.tilDosage);
        tilQuantite = findViewById(R.id.tilQuantite);
        tilSeuil = findViewById(R.id.tilSeuil);
        etNom = findViewById(R.id.etNom);
        etDosage = findViewById(R.id.etDosage);
        etQuantite = findViewById(R.id.etQuantite);
        etSeuil = findViewById(R.id.etSeuil);
        etPosologie = findViewById(R.id.etPosologie);
        etCodeBarres = findViewById(R.id.etCodeBarres);
        spinnerForme = findViewById(R.id.spinnerForme);
        btnDate = findViewById(R.id.btnDate);
        btnHeure = findViewById(R.id.btnHeure);
        checkRappel = findViewById(R.id.checkRappel);
        radioMoment = findViewById(R.id.radioMoment);

        ArrayAdapter<CharSequence> adapterFormes = ArrayAdapter.createFromResource(
                this, R.array.formes, android.R.layout.simple_spinner_item);
        adapterFormes.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerForme.setAdapter(adapterFormes);

        btnDate.setOnClickListener(v -> choisirDate());
        btnHeure.setOnClickListener(v -> choisirHeure());
        findViewById(R.id.btnScanner).setOnClickListener(v -> lancerScan());
        findViewById(R.id.btnEnregistrer).setOnClickListener(v -> enregistrer());
        findViewById(R.id.btnAnnuler).setOnClickListener(v -> finish());

        checkRappel.setOnCheckedChangeListener((buttonView, isChecked) -> {
            btnHeure.setEnabled(isChecked);
            if (!isChecked) {
                heureChoisie = "";
                btnHeure.setText(R.string.heure_non_definie);
            }
        });

        etatRestaure = savedInstanceState != null;

        if (idModification != -1) {
            chargerMedicament();
        }

        if (etatRestaure) {
            restaurerEtat(savedInstanceState);
        }
    }

    /**
     * Restaure les valeurs saisies après une rotation de l'écran
     * (l'activité est détruite puis recréée par le système).
     */
    private void restaurerEtat(Bundle etat) {
        etNom.setText(etat.getString(STATE_NOM, ""));
        etDosage.setText(etat.getString(STATE_DOSAGE, ""));
        etQuantite.setText(etat.getString(STATE_QUANTITE, ""));
        etSeuil.setText(etat.getString(STATE_SEUIL, ""));
        etPosologie.setText(etat.getString(STATE_POSOLOGIE, ""));
        etCodeBarres.setText(etat.getString(STATE_CODE, ""));
        spinnerForme.setSelection(etat.getInt(STATE_FORME, 0));

        dateChoisie = etat.getString(STATE_DATE, "");
        if (!dateChoisie.isEmpty()) {
            btnDate.setText(dateChoisie);
        }

        heureChoisie = etat.getString(STATE_HEURE, "");
        boolean rappel = etat.getBoolean(STATE_RAPPEL, false);
        checkRappel.setChecked(rappel);
        if (rappel && !heureChoisie.isEmpty()) {
            btnHeure.setEnabled(true);
            btnHeure.setText(heureChoisie);
        }

        int momentId = etat.getInt(STATE_MOMENT, R.id.radioMatin);
        android.widget.RadioButton radio = findViewById(momentId);
        if (radio != null) {
            radio.setChecked(true);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_NOM, texte(etNom));
        outState.putString(STATE_DOSAGE, texte(etDosage));
        outState.putString(STATE_QUANTITE, texte(etQuantite));
        outState.putString(STATE_SEUIL, texte(etSeuil));
        outState.putString(STATE_POSOLOGIE, texte(etPosologie));
        outState.putString(STATE_CODE, texte(etCodeBarres));
        outState.putInt(STATE_FORME, spinnerForme.getSelectedItemPosition());
        outState.putString(STATE_DATE, dateChoisie);
        outState.putString(STATE_HEURE, heureChoisie);
        outState.putBoolean(STATE_RAPPEL, checkRappel.isChecked());
        outState.putInt(STATE_MOMENT, radioMoment.getCheckedRadioButtonId());
    }

    private void chargerMedicament() {
        repository.getParId(idModification, charge -> {
            medicamentExistant = charge;
            if (medicamentExistant == null) {
                finish();
                return;
            }

            // Apres une rotation, l'etat restaure prime sur les valeurs chargees.
            if (etatRestaure) {
                return;
            }

            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(R.string.modifier_titre);
            }

            etNom.setText(medicamentExistant.getNom());
            etDosage.setText(medicamentExistant.getDosage());
            etQuantite.setText(String.valueOf(medicamentExistant.getQuantite()));
            etSeuil.setText(String.valueOf(medicamentExistant.getSeuilAlerte()));
            etPosologie.setText(medicamentExistant.getPosologie());
            etCodeBarres.setText(medicamentExistant.getCodeBarres());

            ArrayAdapter adapter = (ArrayAdapter) spinnerForme.getAdapter();
            int position = adapter.getPosition(medicamentExistant.getForme());
            if (position >= 0) {
                spinnerForme.setSelection(position);
            }

            dateChoisie = medicamentExistant.getDatePeremption();
            if (dateChoisie != null && !dateChoisie.isEmpty()) {
                btnDate.setText(dateChoisie);
            }

            if (medicamentExistant.isRappelActif()) {
                checkRappel.setChecked(true);
                btnHeure.setEnabled(true);
                heureChoisie = medicamentExistant.getHeureRappel();
                btnHeure.setText(heureChoisie);
            }

            if (getString(R.string.moment_midi).equals(medicamentExistant.getMoment())) {
                ((android.widget.RadioButton) findViewById(R.id.radioMidi)).setChecked(true);
            } else if (getString(R.string.moment_soir).equals(medicamentExistant.getMoment())) {
                ((android.widget.RadioButton) findViewById(R.id.radioSoir)).setChecked(true);
            }
        });
    }

    private void choisirDate() {
        Calendar calendrier = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            dateChoisie = String.format(Locale.FRANCE, "%02d/%02d/%04d", dayOfMonth, month + 1, year);
            btnDate.setText(dateChoisie);
        }, calendrier.get(Calendar.YEAR), calendrier.get(Calendar.MONTH),
                calendrier.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void choisirHeure() {
        Calendar calendrier = Calendar.getInstance();
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            heureChoisie = String.format(Locale.FRANCE, "%02d:%02d", hourOfDay, minute);
            btnHeure.setText(heureChoisie);
        }, calendrier.get(Calendar.HOUR_OF_DAY), calendrier.get(Calendar.MINUTE), true).show();
    }

    private void lancerScan() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            demarrerScan();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, REQUEST_SCAN_PERMISSION);
        }
    }

    private void demarrerScan() {
        startActivityForResult(new Intent(this, ScanActivity.class), REQUEST_SCAN);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_SCAN_PERMISSION) {
            boolean accordee = grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            if (accordee) {
                demarrerScan();
            } else {
                Toast.makeText(this, R.string.scan_permission_refusee, Toast.LENGTH_SHORT).show();
                simulerScan();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SCAN && resultCode == RESULT_OK && data != null) {
            String code = data.getStringExtra(ScanActivity.EXTRA_CODE_BARRES);
            if (code != null && !code.isEmpty()) {
                etCodeBarres.setText(code);
                // Un code-barres ne contient ni nom ni dosage : on cherche dans la base locale.
                repository.getParCodeBarres(code, connu -> {
                    if (connu != null) {
                        remplirDepuisConnu(connu);
                        Toast.makeText(this,
                                getString(R.string.scan_connu, connu.getNom()),
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, getString(R.string.scan_code_lu, code),
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }
    }

    /**
     * Pre-remplit nom, dosage et forme depuis un medicament deja en base
     * (meme code-barres). Ne touche pas aux autres champs saisis.
     */
    private void remplirDepuisConnu(Medicament connu) {
        if (etatRestaure) {
            return;
        }
        etNom.setText(connu.getNom());
        etDosage.setText(connu.getDosage());

        ArrayAdapter adapter = (ArrayAdapter) spinnerForme.getAdapter();
        if (adapter != null) {
            int position = adapter.getPosition(connu.getForme());
            if (position >= 0) {
                spinnerForme.setSelection(position);
            }
        }
    }

    private void simulerScan() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.scan_titre)
                .setMessage(R.string.scan_message)
                .setItems(R.array.scan_demo, (dialog, which) -> {
                    String[] noms = getResources().getStringArray(R.array.scan_noms);
                    String[] dosages = getResources().getStringArray(R.array.scan_dosages);
                    String[] codes = getResources().getStringArray(R.array.scan_codes);
                    etNom.setText(noms[which]);
                    etDosage.setText(dosages[which]);
                    etCodeBarres.setText(codes[which]);
                    Toast.makeText(this, R.string.scan_bouton, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }

    private void enregistrer() {
        tilNom.setError(null);
        tilDosage.setError(null);
        tilQuantite.setError(null);
        tilSeuil.setError(null);

        String nom = texte(etNom);
        String dosage = texte(etDosage);
        String quantiteTexte = texte(etQuantite);
        String seuilTexte = texte(etSeuil);

        boolean valide = true;

        if (nom.isEmpty()) {
            tilNom.setError(getString(R.string.erreur_nom));
            valide = false;
        }
        if (dosage.isEmpty()) {
            tilDosage.setError(getString(R.string.erreur_dosage));
            valide = false;
        }

        Integer quantiteParsed = ValidationMedicament.parserQuantite(quantiteTexte);
        int quantite = -1;
        if (quantiteParsed == null) {
            tilQuantite.setError(getString(R.string.erreur_quantite));
            valide = false;
        } else {
            quantite = quantiteParsed;
        }

        Integer seuilParsed = ValidationMedicament.parserSeuil(seuilTexte);
        int seuil = -1;
        if (seuilParsed == null) {
            tilSeuil.setError(getString(R.string.erreur_seuil));
            valide = false;
        } else {
            seuil = seuilParsed;
        }

        String codeBarres = texte(etCodeBarres);
        etCodeBarres.setError(null);
        if (!ValidationMedicament.codeBarresValide(codeBarres)) {
            etCodeBarres.setError(getString(R.string.erreur_code_barres));
            valide = false;
        }

        if (dateChoisie.isEmpty()) {
            Toast.makeText(this, R.string.erreur_date, Toast.LENGTH_SHORT).show();
            valide = false;
        } else if (!ValidationMedicament.datePeremptionValide(dateChoisie)) {
            Toast.makeText(this, R.string.erreur_date_passee, Toast.LENGTH_SHORT).show();
            valide = false;
        }

        if (checkRappel.isChecked() && heureChoisie.isEmpty()) {
            Toast.makeText(this, R.string.erreur_heure, Toast.LENGTH_SHORT).show();
            valide = false;
        }

        if (!valide) {
            Toast.makeText(this, R.string.erreur_formulaire, Toast.LENGTH_SHORT).show();
            return;
        }

        if (idModification != -1 && medicamentExistant == null) {
            Toast.makeText(this, R.string.erreur_formulaire, Toast.LENGTH_SHORT).show();
            return;
        }

        Medicament medicament = (idModification == -1) ? new Medicament() : medicamentExistant;
        medicament.setNom(nom);
        medicament.setForme(spinnerForme.getSelectedItem().toString());
        medicament.setDosage(dosage);
        medicament.setQuantite(quantite);
        medicament.setSeuilAlerte(seuil);
        medicament.setDatePeremption(dateChoisie);
        medicament.setHeureRappel(checkRappel.isChecked() ? heureChoisie : "");
        medicament.setPosologie(texte(etPosologie));
        medicament.setCodeBarres(texte(etCodeBarres));
        medicament.setMoment(momentSelectionne());

        final String message = (idModification == -1)
                ? getString(R.string.medicament_ajoute)
                : getString(R.string.medicament_modifie);

        Runnable termine = () -> {
            Intent resultat = new Intent();
            resultat.putExtra(EXTRA_MESSAGE, message);
            setResult(RESULT_OK, resultat);
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            finish();
        };

        if (idModification == -1) {
            repository.ajouter(medicament, idGenere -> {
                medicament.setId(idGenere.intValue());
                appliquerRappel(medicament);
                termine.run();
            });
        } else {
            repository.modifier(medicament, () -> {
                appliquerRappel(medicament);
                termine.run();
            });
        }
    }

    private void appliquerRappel(Medicament medicament) {
        if (medicament.isRappelActif()) {
            RappelScheduler.planifier(this, medicament);
        } else {
            RappelScheduler.annuler(this, medicament.getId());
        }
    }

    private String momentSelectionne() {
        android.widget.RadioButton radioMidi = findViewById(R.id.radioMidi);
        android.widget.RadioButton radioSoir = findViewById(R.id.radioSoir);
        if (radioMidi.isChecked()) {
            return getString(R.string.moment_midi);
        }
        if (radioSoir.isChecked()) {
            return getString(R.string.moment_soir);
        }
        return getString(R.string.moment_matin);
    }

    private String texte(TextInputEditText champ) {
        return champ.getText() == null ? "" : champ.getText().toString().trim();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_ajout, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_enregistrer) {
            enregistrer();
            return true;
        }
        if (item.getItemId() == R.id.action_annuler) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
