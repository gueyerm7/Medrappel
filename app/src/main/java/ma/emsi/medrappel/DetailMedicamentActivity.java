/*
 * Projet       : MedRappel
 * Fichier      : DetailMedicamentActivity.java
 * Description  : Écran de détail, de modification et de suppression d'un médicament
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
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;

import ma.emsi.medrappel.data.MedicamentRepository;
import ma.emsi.medrappel.model.Medicament;
import ma.emsi.medrappel.notif.RappelScheduler;

public class DetailMedicamentActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "extra_medicament_id";
    public static final String EXTRA_NOM = "extra_medicament_nom";

    private MedicamentRepository repository;
    private int medicamentId = -1;
    private Medicament medicament;

    private TextView tvNom;
    private TextView tvFormeDosage;
    private TextView tvStockBadge;
    private TextView tvStock;
    private TextView tvSeuil;
    private TextView tvPeremption;
    private TextView tvRappel;
    private TextView tvMoment;
    private TextView tvPosologie;
    private TextView tvCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_medicament);

        repository = MedicamentRepository.getInstance(this);
        medicamentId = getIntent().getIntExtra(EXTRA_ID, -1);

        if (medicamentId == -1) {
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        String nomRecu = getIntent().getStringExtra(EXTRA_NOM);
        if (nomRecu != null && !nomRecu.isEmpty() && getSupportActionBar() != null) {
            getSupportActionBar().setTitle(nomRecu);
        }

        tvNom = findViewById(R.id.tvNom);
        tvFormeDosage = findViewById(R.id.tvFormeDosage);
        tvStockBadge = findViewById(R.id.tvStockBadge);
        tvStock = findViewById(R.id.tvStock);
        tvSeuil = findViewById(R.id.tvSeuil);
        tvPeremption = findViewById(R.id.tvPeremption);
        tvRappel = findViewById(R.id.tvRappel);
        tvMoment = findViewById(R.id.tvMoment);
        tvPosologie = findViewById(R.id.tvPosologie);
        tvCode = findViewById(R.id.tvCode);

        findViewById(R.id.btnModifier).setOnClickListener(v -> modifier());
        findViewById(R.id.btnSupprimer).setOnClickListener(v -> confirmerSuppression());
    }

    private void charger() {
        repository.getParId(medicamentId, charge -> {
            medicament = charge;
            if (medicament == null) {
                finish();
                return;
            }

            tvNom.setText(medicament.getNom());
            tvFormeDosage.setText(medicament.getForme() + " • " + medicament.getDosage());
            tvStock.setText(getString(R.string.valeur_stock, medicament.getQuantite()));
            tvSeuil.setText(getString(R.string.valeur_seuil, medicament.getSeuilAlerte()));
            tvPeremption.setText(medicament.getDatePeremption());
            tvRappel.setText(medicament.isRappelActif() ? medicament.getHeureRappel() : getString(R.string.rappel_aucun));
            tvMoment.setText(medicament.getMoment());
            tvPosologie.setText(medicament.getPosologie());
            tvCode.setText(medicament.getCodeBarres());

            if (medicament.isStockBas()) {
                tvStockBadge.setText(R.string.stock_bas);
                tvStockBadge.setBackgroundResource(R.drawable.bg_chip_low);
                tvStockBadge.setTextColor(ContextCompat.getColor(this, R.color.danger));
            } else {
                tvStockBadge.setText(R.string.stock_ok);
                tvStockBadge.setBackgroundResource(R.drawable.bg_chip_ok);
                tvStockBadge.setTextColor(ContextCompat.getColor(this, R.color.success));
            }
        });
    }

    private void modifier() {
        Intent intent = new Intent(this, AjoutMedicamentActivity.class);
        intent.putExtra(AjoutMedicamentActivity.EXTRA_ID, medicamentId);
        startActivity(intent);
    }

    private void confirmerSuppression() {
        if (medicament == null) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.supprimer_titre)
                .setMessage(getString(R.string.supprimer_message, medicament.getNom()))
                .setNegativeButton(R.string.annuler, null)
                .setPositiveButton(R.string.supprimer, (dialog, which) -> {
                    repository.supprimer(medicamentId, () -> {
                        RappelScheduler.annuler(this, medicamentId);
                        Toast.makeText(this, R.string.medicament_supprime, Toast.LENGTH_SHORT).show();
                        finish();
                    });
                })
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        charger();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_modifier) {
            modifier();
            return true;
        }
        if (item.getItemId() == R.id.action_supprimer) {
            confirmerSuppression();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
