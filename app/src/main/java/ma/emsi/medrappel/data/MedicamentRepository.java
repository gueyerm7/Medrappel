/*
 * Projet       : MedRappel
 * Fichier      : MedicamentRepository.java
 * Description  : Dépôt en mémoire des médicaments (données statiques du TP1)
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel.data;

import java.util.ArrayList;
import java.util.List;

import ma.emsi.medrappel.model.Medicament;

/**
 * Pour ce premier TP, les données sont statiques et conservées en mémoire.
 * La base de données (Room/SQLite) sera intégrée dans une étape ultérieure.
 */
public final class MedicamentRepository {

    private static MedicamentRepository instance;

    private final List<Medicament> medicaments = new ArrayList<>();
    private int prochainId = 1;

    private MedicamentRepository() {
        ajouter(new Medicament(0, "Doliprane", "Comprimé", "500 mg", 12, 4,
                "08/2027", "20:00", "1 comprimé matin et soir", "Matin", "3400930001234"));
        ajouter(new Medicament(0, "Amoxicilline", "Comprimé", "1 g", 4, 5,
                "02/2027", "08:00", "1 comprimé matin et soir", "Matin", "3400930005678"));
        ajouter(new Medicament(0, "Vitamine D", "Gélule", "1000 UI", 20, 5,
                "12/2026", "12:30", "1 gélule par jour", "Midi", "3400930009012"));
        ajouter(new Medicament(0, "Sirop Toux", "Sirop", "150 ml", 1, 2,
                "05/2027", "21:00", "1 cuillère le soir", "Soir", "3400930003456"));
        ajouter(new Medicament(0, "Ventoline", "Spray", "100 µg", 2, 1,
                "09/2027", "", "2 bouffées si nécessaire", "Midi", "3400930007890"));
    }

    public static synchronized MedicamentRepository getInstance() {
        if (instance == null) {
            instance = new MedicamentRepository();
        }
        return instance;
    }

    public List<Medicament> getTous() {
        return medicaments;
    }

    public Medicament getParId(int id) {
        for (Medicament medicament : medicaments) {
            if (medicament.getId() == id) {
                return medicament;
            }
        }
        return null;
    }

    public void ajouter(Medicament medicament) {
        medicament.setId(prochainId++);
        medicaments.add(medicament);
    }

    public void modifier(Medicament medicament) {
        for (int i = 0; i < medicaments.size(); i++) {
            if (medicaments.get(i).getId() == medicament.getId()) {
                medicaments.set(i, medicament);
                return;
            }
        }
    }

    public void supprimer(int id) {
        for (int i = 0; i < medicaments.size(); i++) {
            if (medicaments.get(i).getId() == id) {
                medicaments.remove(i);
                return;
            }
        }
    }

    public int getNombreAlertesStock() {
        int total = 0;
        for (Medicament medicament : medicaments) {
            if (medicament.isStockBas()) {
                total++;
            }
        }
        return total;
    }
}
