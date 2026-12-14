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
 *
 * Casi di test UTC20.1–UTC20.5, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Giuseppe La Verghetta
 */
public class CampoDataTest {

    private static final LocalDate NOVE_FEBBRAIO = LocalDate.of(2026, 2, 9);

    /**
     * @brief UTC20.1 Test CampoData – interpreta con le barre.
     *
     * Giorno e mese con una o due cifre, anno con due o quattro.
     *
     * @par Test items
     * class CampoData, interpreta
     * @par Input
     * interpreta("9/2/26"), ("09/02/26"), ("9/2/2026"), ("09/02/2026")
     * @par Oracle
     * ogni chiamata restituisce 09/02/2026
     */
    @Test
    public void conBarre() {
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("9/2/26"));
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("09/02/26"));
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("9/2/2026"));
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("09/02/2026"));
    }

    /**
     * @brief UTC20.2 Test CampoData – interpreta con trattini, punti e spazi.
     *
     * Trattini, punti e spazi valgono come le barre.
     *
     * @par Test items
     * class CampoData, interpreta
     * @par Input
     * interpreta("9-2-26"), ("9.2.2026"), ("9 2 26"), ("  9 / 2 / 26  ")
     * @par Oracle
     * ogni chiamata restituisce 09/02/2026
     */
    @Test
    public void conAltriSeparatori() {
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("9-2-26"));
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("9.2.2026"));
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("9 2 26"));
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("  9 / 2 / 26  "));
    }

    /**
     * @brief UTC20.3 Test CampoData – interpreta senza separatori.
     *
     * Solo cifre: ggmmaa e ggmmaaaa.
     *
     * @par Test items
     * class CampoData, interpreta
     * @par Input
     * interpreta("090226"), ("09022026"), ("311226")
     * @par Oracle
     * 09/02/2026, 09/02/2026 e 31/12/2026
     */
    @Test
    public void senzaSeparatori() {
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("090226"));
        assertEquals(NOVE_FEBBRAIO, CampoData.interpreta("09022026"));
        assertEquals(LocalDate.of(2026, 12, 31), CampoData.interpreta("311226"));
    }

    /**
     * @brief UTC20.4 Test CampoData – interpreta il 29 febbraio.
     *
     * Casi limite: 29 febbraio solo negli anni bisestili.
     *
     * @par Test items
     * class CampoData, interpreta
     * @par Input
     * interpreta("29/2/28") e interpreta("29/2/26")
     * @par Oracle
     * 29/02/2028 per l'anno bisestile; null per il 2026
     */
    @Test
    public void annoBisestile() {
        assertEquals(LocalDate.of(2028, 2, 29), CampoData.interpreta("29/2/28"));
        assertNull(CampoData.interpreta("29/2/26"));
    }

    /**
     * @brief UTC20.5 Test CampoData – interpreta con testi non validi.
     *
     * Date inesistenti o testi non validi sono rifiutati.
     *
     * @par Test items
     * class CampoData, interpreta
     * @par Input
     * interpreta con "", "   ", null, "ciao", "31/2/26", "9/13/26", "0/2/26", "9/2", "9/2/202", "1122026", "9226", "123/2/26"
     * @par Oracle
     * ogni chiamata restituisce null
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