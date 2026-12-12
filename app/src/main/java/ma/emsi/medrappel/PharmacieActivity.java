/*
 * Projet       : MedRappel
 * Fichier      : PharmacieActivity.java
 * Description  : Pharmacies autour de la position courante (geolocalisation + API REST), repli demo
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

import ma.emsi.medrappel.adapter.PharmacieAdapter;
import ma.emsi.medrappel.data.PharmacieApiClient;
import ma.emsi.medrappel.data.PharmacieRepository;
import ma.emsi.medrappel.model.Pharmacie;

public class PharmacieActivity extends AppCompatActivity {

    private static final int REQUEST_LOCATION = 303;

    private PharmacieAdapter adapter;
    private final List<Pharmacie> pharmacies = new ArrayList<>();
    private ProgressBar progress;
    private FusedLocationProviderClient fusedClient;
    private Location positionActuelle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacie);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        progress = findViewById(R.id.progressPharmacies);
        pharmacies.addAll(PharmacieRepository.getInstance().getToutes());

        ListView listPharmacies = findViewById(R.id.listPharmacies);
        adapter = new PharmacieAdapter(this, pharmacies);
        listPharmacies.setAdapter(adapter);

        listPharmacies.setOnItemClickListener((parent, view, position, id) ->
                afficherActions(adapter.getItem(position)));

        findViewById(R.id.btnCarte).setOnClickListener(v -> ouvrirCartePosition());

        fusedClient = LocationServices.getFusedLocationProviderClient(this);
        if (localisationAccordee()) {
            recupererPosition();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION},
                    REQUEST_LOCATION);
        }
    }

    private boolean localisationAccordee() {
        return ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION) {
            for (int resultat : grantResults) {
                if (resultat == PackageManager.PERMISSION_GRANTED) {
                    recupererPosition();
                    return;
                }
            }
        }
    }

    private void recupererPosition() {
        if (!localisationAccordee()) {
            return;
        }
        try {
            fusedClient.getLastLocation().addOnSuccessListener(location -> {
                if (location != null) {
                    positionActuelle = location;
                    chargerPharmaciesReelles();
                } else {
                    chargerPositionActuelle();
                }
            });
        } catch (SecurityException ignored) {
            // Permission retiree entre-temps : la liste de demonstration reste affichee.
        }
    }

    private void chargerPositionActuelle() {
        try {
            fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            positionActuelle = location;
                            chargerPharmaciesReelles();
                        } else {
                            Toast.makeText(this, R.string.position_non_disponible,
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        } catch (SecurityException ignored) {
            Toast.makeText(this, R.string.position_non_disponible, Toast.LENGTH_SHORT).show();
        }
    }

    private void chargerPharmaciesReelles() {
        if (positionActuelle == null) {
            return;
        }
        double latitude = positionActuelle.getLatitude();
        double longitude = positionActuelle.getLongitude();
        progress.setVisibility(View.VISIBLE);
        new Thread(() -> {
            try {
                List<Pharmacie> trouvees =
                        PharmacieApiClient.rechercherAutour(latitude, longitude);
                runOnUiThread(() -> {
                    progress.setVisibility(View.GONE);
                    if (!trouvees.isEmpty()) {
                        pharmacies.clear();
                        pharmacies.addAll(trouvees);
                        adapter.notifyDataSetChanged();
                        Toast.makeText(this,
                                getString(R.string.pharmacies_trouvees, trouvees.size()),
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, R.string.aucune_pharmacie_trouvee,
                                Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    progress.setVisibility(View.GONE);
                    Toast.makeText(this, R.string.erreur_reseau_pharmacies,
                            Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void afficherActions(Pharmacie pharmacie) {
        boolean sansTelephone = pharmacie.getTelephone() == null
                || pharmacie.getTelephone().trim().isEmpty();
        String deuxieme = sansTelephone
                ? getString(R.string.ouvrir_carte)
                : getString(R.string.appeler);
        new AlertDialog.Builder(this)
                .setTitle(pharmacie.getNom())
                .setItems(new String[]{getString(R.string.itineraire), deuxieme},
                        (dialog, which) -> {
                            if (which == 0 || sansTelephone) {
                                ouvrirCartePour(pharmacie);
                            } else {
                                appeler(pharmacie.getTelephone());
                            }
                        })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }

    private void ouvrirCartePosition() {
        if (positionActuelle != null) {
            String uri = "geo:" + positionActuelle.getLatitude() + ","
                    + positionActuelle.getLongitude()
                    + "?q=" + Uri.encode("pharmacie");
            ouvrirUri(uri);
        } else {
            ouvrirCarte("pharmacie");
        }
    }

    private void ouvrirCartePour(Pharmacie pharmacie) {
        if (positionActuelle != null
                && (pharmacie.getLatitude() != 0 || pharmacie.getLongitude() != 0)) {
            String uri = "geo:" + positionActuelle.getLatitude() + ","
                    + positionActuelle.getLongitude()
                    + "?q=" + Uri.encode(pharmacie.getLatitude() + "," + pharmacie.getLongitude());
            ouvrirUri(uri);
        } else {
            ouvrirCarte(pharmacie.getNom() + ", " + pharmacie.getAdresse());
        }
    }

    private void ouvrirCarte(String requete) {
        ouvrirUri("geo:0,0?q=" + Uri.encode(requete));
    }

    private void ouvrirUri(String uri) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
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
            ouvrirCartePosition();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
