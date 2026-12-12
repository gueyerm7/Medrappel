/*
 * Projet       : MedRappel
 * Fichier      : PriseDao.java
 * Description  : Acces aux donnees des prises persistees (Room)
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

import java.util.List;

import ma.emsi.medrappel.model.Prise;

@Dao
public interface PriseDao {

    @Query("SELECT * FROM prises ORDER BY id ASC")
    List<Prise> getAll();

    @Insert
    long insert(Prise prise);

    @Query("DELETE FROM prises WHERE id = :id")
    void deleteById(int id);

    @Query("SELECT COUNT(*) FROM prises")
    int count();
}
