/*
 * Projet       : MedRappel
 * Fichier      : MedicamentDao.java
 * Description  : Acces aux donnees des medicaments persistes (Room)
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import ma.emsi.medrappel.model.Medicament;

@Dao
public interface MedicamentDao {

    @Query("SELECT * FROM medicaments ORDER BY id ASC")
    List<Medicament> getAll();

    @Query("SELECT * FROM medicaments WHERE id = :id")
    Medicament getById(int id);

    @Insert
    long insert(Medicament medicament);

    @Update
    void update(Medicament medicament);

    @Query("DELETE FROM medicaments WHERE id = :id")
    void deleteById(int id);

    @Query("SELECT COUNT(*) FROM medicaments")
    int count();

    @Query("SELECT COUNT(*) FROM medicaments WHERE quantite <= seuilAlerte")
    int countAlertesStock();

    @Query("SELECT * FROM medicaments WHERE codeBarres = :code LIMIT 1")
    Medicament getByCodeBarres(String code);

    @Query("UPDATE medicaments SET quantite = quantite - 1 WHERE id = :id AND quantite > 0")
    int decrementerStock(int id);

    @Query("UPDATE medicaments SET quantite = quantite + 1 WHERE id = :id")
    void incrementerStock(int id);
}
