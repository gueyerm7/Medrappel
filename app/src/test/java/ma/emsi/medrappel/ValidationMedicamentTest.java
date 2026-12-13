/*
 * Projet       : MedRappel
 * Fichier      : ValidationMedicamentTest.java
 * Description  : Tests unitaires des regles de validation du formulaire
 * Responsable(s) :
 *   - MOUHAMED GUEYE
 *   - OUSSAMA NIGRO
 *   - ASMA MGHIMIMI
 *   - KHAOULA BENADDI
 */
package ma.emsi.medrappel;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Calendar;
import java.util.GregorianCalendar;

import ma.emsi.medrappel.util.ValidationMedicament;

public class ValidationMedicamentTest {

    private Calendar reference13Decembre2026() {
        return new GregorianCalendar(2026, Calendar.DECEMBER, 13);
    }

    @Test
    public void quantiteValide() {
        assertEquals(Integer.valueOf(12), ValidationMedicament.parserQuantite("12"));
        assertEquals(Integer.valueOf(7), ValidationMedicament.parserQuantite(" 7 "));
    }

    @Test
    public void quantiteInvalide() {
        assertNull(ValidationMedicament.parserQuantite("0"));
        assertNull(ValidationMedicament.parserQuantite("-3"));
        assertNull(ValidationMedicament.parserQuantite("abc"));
        assertNull(ValidationMedicament.parserQuantite(""));
        assertNull(ValidationMedicament.parserQuantite(null));
    }

    @Test
    public void seuilValide() {
        assertEquals(Integer.valueOf(0), ValidationMedicament.parserSeuil(""));
        assertEquals(Integer.valueOf(0), ValidationMedicament.parserSeuil(null));
        assertEquals(Integer.valueOf(0), ValidationMedicament.parserSeuil("0"));
        assertEquals(Integer.valueOf(5), ValidationMedicament.parserSeuil("5"));
    }

    @Test
    public void seuilInvalide() {
        assertNull(ValidationMedicament.parserSeuil("-1"));
        assertNull(ValidationMedicament.parserSeuil("x"));
    }

    @Test
    public void codeBarresValide() {
        assertTrue(ValidationMedicament.codeBarresValide(""));
        assertTrue(ValidationMedicament.codeBarresValide(null));
        assertTrue(ValidationMedicament.codeBarresValide("3400930001234"));
        assertTrue(ValidationMedicament.codeBarresValide("12345678"));
    }

    @Test
    public void codeBarresInvalide() {
        assertFalse(ValidationMedicament.codeBarresValide("ABC123"));
        assertFalse(ValidationMedicament.codeBarresValide("123"));
        assertFalse(ValidationMedicament.codeBarresValide("123456789012345"));
    }

    @Test
    public void dateCompleteValide() {
        Calendar ref = reference13Decembre2026();
        assertTrue(ValidationMedicament.datePeremptionValide("25/12/2026", ref));
        assertTrue(ValidationMedicament.datePeremptionValide("13/12/2026", ref));
    }

    @Test
    public void dateCompletePassee() {
        Calendar ref = reference13Decembre2026();
        assertFalse(ValidationMedicament.datePeremptionValide("01/12/2026", ref));
        assertFalse(ValidationMedicament.datePeremptionValide("31/12/2025", ref));
    }

    @Test
    public void dateMoisAnneeValide() {
        Calendar ref = reference13Decembre2026();
        assertTrue(ValidationMedicament.datePeremptionValide("12/2026", ref));
        assertTrue(ValidationMedicament.datePeremptionValide("08/2027", ref));
    }

    @Test
    public void dateMoisAnneePasseeOuInvalide() {
        Calendar ref = reference13Decembre2026();
        assertFalse(ValidationMedicament.datePeremptionValide("11/2026", ref));
        assertFalse(ValidationMedicament.datePeremptionValide("2027-08-01", ref));
        assertFalse(ValidationMedicament.datePeremptionValide("32/01/2027", ref));
        assertFalse(ValidationMedicament.datePeremptionValide("", ref));
        assertFalse(ValidationMedicament.datePeremptionValide(null, ref));
    }
}
