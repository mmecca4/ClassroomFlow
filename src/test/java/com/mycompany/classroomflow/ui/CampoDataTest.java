package com.mycompany.classroomflow.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * @brief Test di unità della lettura delle date scritte da tastiera.
 *
 * Verifica solo il metodo CampoData.interpreta, che non usa l'interfaccia
 * grafica: i formati accettati e quelli rifiutati (IU4.1, IU4.2, IU5.1).
 */
public class CampoDataTest {

    private static final LocalDate NOVE_FEBBRAIO = LocalDate.of(2026, 2, 9);

    /**
     * @brief Giorno e mese con una o due cifre, anno con due o quattro.
     */
    @Test
    public void conBarre() {
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("9/2/26"));
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("09/02/26"));
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("9/2/2026"));
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("09/02/2026"));
    }

    /**
     * @brief Trattini, punti e spazi valgono come le barre.
     */
    @Test
    public void conAltriSeparatori() {
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("9-2-26"));
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("9.2.2026"));
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("9 2 26"));
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("  9 / 2 / 26  "));
    }

    /**
     * @brief Solo cifre: ggmmaa e ggmmaaaa.
     */
    @Test
    public void senzaSeparatori() {
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("090226"));
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("09022026"));
        assertEquals(LocalDate.of(2026, 12, 31), CampoData.interpreta("311226"));
    }

    /**
     * @brief Casi limite: 29 febbraio solo negli anni bisestili.
     */
    @Test
    public void annoBisestile() {
        assertEquals(LocalDate.of(2028, 2, 29), CampoData.interpreta("29/2/28"));
        assertNull(CampoData.interpreta("29/2/26"));
    }

    /**
     * @brief Date inesistenti o testi non validi sono rifiutati.
     */
    @Test
    public void testiNonValidi() {
        assertNull(CampoData.interpreta(""));
        assertNull(CampoData.interpreta("   "));
        assertNull(CampoData.interpreta(null));
        assertNull(CampoData.interpreta("ciao"));
        assertNull(CampoData.interpreta("31/2/26"));
        assertNull(CampoData.interpreta("9/13/26"));
        assertNull(CampoData.interpreta("0/2/26"));
        assertNull(CampoData.interpreta("9/2"));
        assertNull(CampoData.interpreta("9/2/202"));
        assertNull(CampoData.interpreta("1122026"));
        assertNull(CampoData.interpreta("9226"));
        assertNull(CampoData.interpreta("123/2/26"));
    }
}