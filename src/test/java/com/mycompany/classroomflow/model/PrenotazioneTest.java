/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unità della classe Prenotazione.
 *
 * Casi di test UTC11.1–UTC11.29, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Maria Mecca
 */
public class PrenotazioneTest {

    private static final LocalDate GIORNO = LocalDate.of(2026, 12, 14);
    private static final LocalTime ORE_9 = LocalTime.of(9, 0);
    private static final LocalTime ORE_10 = LocalTime.of(10, 0);
    private static final LocalTime ORE_11 = LocalTime.of(11, 0);
    private static final LocalTime ORE_12 = LocalTime.of(12, 0);
    private static final String CORSO = "Ingegneria del Software";

    private Aula aulaA1;
    private Aula aulaB2;
    private Docente rossi;
    private Docente bianchi;

    /** Prenotazione di riferimento: aula A1, prof. Rossi, 14/12 dalle 10 alle 12. */
    private Prenotazione base;

    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        aulaA1 = new Aula("A1", "Aula Magna", "Edificio E", 0, 100);
        aulaB2 = new Aula("B2", "Laboratorio", "Edificio F", 1, 30);
        rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("l.bianchi@unisa.it", "Luca", "Bianchi");
        base = new Prenotazione(aulaA1, rossi, TipoAttivita.LEZIONE, CORSO,
                GIORNO, ORE_10, ORE_12, null);
    }

    /**
     * Crea una prenotazione singola con le risorse e l'orario indicati.
     */
    private Prenotazione crea(Aula aula, Docente docente, LocalDate data,
            LocalTime inizio, LocalTime fine) throws DatiNonValidiException {
        return new Prenotazione(aula, docente, TipoAttivita.ESAME, "Analisi 1",
                data, inizio, fine, null);
    }

    // ---------------------------------------------------------------
    // Costruttore e getter
    // ---------------------------------------------------------------

    /**
     * @brief UTC11.1 Test Prenotazione – costruttore e getter.
     *
     * Il costruttore memorizza tutti i valori indicati.
     *
     * @par Test items
     * class Prenotazione, costruttore, getAula, getDocente, getTipo, getDenominazione, getData, getOraInizio, getOraFine, getSerie
     * @par Input
     * - Serie serie = new Serie(1, 11/01/2027);
     * - new Prenotazione(aula B2, Luca Bianchi, SEMINARIO, "Seminario sul cloud", 14/12/2026, 9:00, 11:00, serie)
     * @par Oracle
     * ogni getter restituisce il valore dato; getSerie() è lo stesso oggetto serie
     */
    @Test
    public void testCostruttoreEGetter() throws DatiNonValidiException {
        Serie serie = new Serie(1, GIORNO.plusWeeks(4));
        Prenotazione p = new Prenotazione(aulaB2, bianchi, TipoAttivita.SEMINARIO,
                "Seminario sul cloud", GIORNO, ORE_9, ORE_11, serie);

        assertSame(aulaB2, p.getAula());
        assertSame(bianchi, p.getDocente());
        assertEquals(TipoAttivita.SEMINARIO, p.getTipo());
        assertEquals("Seminario sul cloud", p.getDenominazione());
        assertEquals(GIORNO, p.getData());
        assertEquals(ORE_9, p.getOraInizio());
        assertEquals(ORE_11, p.getOraFine());
        assertSame(serie, p.getSerie());
    }

    /**
     * @brief UTC11.2 Test Prenotazione – costruttore con denominazione vuota.
     *
     * Denominazione vuota: la prenotazione non viene creata.
     *
     * @par Test items
     * class Prenotazione, costruttore
     * @par Input
     * new Prenotazione(aula A1, Rossi, LEZIONE, "", 14/12/2026, 10:00, 12:00, null)
     * @par Oracle
     * viene sollevata DatiNonValidiException
     */
    @Test
    public void testDenominazioneVuota() {
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(aulaA1, rossi,
                TipoAttivita.LEZIONE, "", GIORNO, ORE_10, ORE_12, null));
    }

    /**
     * @brief UTC11.3 Test Prenotazione – costruttore con denominazione di soli spazi.
     *
     * Caso speciale: una denominazione fatta solo di spazi è considerata vuota.
     *
     * @par Test items
     * class Prenotazione, costruttore
     * @par Input
     * come il caso precedente, con denominazione "   "
     * @par Oracle
     * viene sollevata DatiNonValidiException
     */
    @Test
    public void testDenominazioneSoloSpazi() {
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(aulaA1, rossi,
                TipoAttivita.LEZIONE, "   ", GIORNO, ORE_10, ORE_12, null));
    }

    /**
     * @brief UTC11.4 Test Prenotazione – costruttore con fine uguale all'inizio (valore limite).
     *
     * Valore limite: ora di fine uguale all'ora di inizio (durata nulla).
     *
     * @par Test items
     * class Prenotazione, costruttore
     * @par Input
     * prenotazione il 14/12/2026 dalle 10:00 alle 10:00
     * @par Oracle
     * viene sollevata DatiNonValidiException
     */
    @Test
    public void testFineUgualeInizio() {
        assertThrows(DatiNonValidiException.class, () -> crea(aulaA1, rossi, GIORNO, ORE_10, ORE_10));
    }

    /**
     * @brief UTC11.5 Test Prenotazione – costruttore con fine prima dell'inizio.
     *
     * Ora di fine precedente all'ora di inizio.
     *
     * @par Test items
     * class Prenotazione, costruttore
     * @par Input
     * prenotazione il 14/12/2026 dalle 12:00 alle 10:00
     * @par Oracle
     * viene sollevata DatiNonValidiException
     */
    @Test
    public void testFinePrimaDellInizio() {
        assertThrows(DatiNonValidiException.class, () -> crea(aulaA1, rossi, GIORNO, ORE_12, ORE_10));
    }

    /**
     * @brief UTC11.6 Test Prenotazione – costruttore con durata di un minuto (valore limite).
     *
     * Valore limite: la durata minima ammessa è di un minuto.
     *
     * @par Test items
     * class Prenotazione, costruttore, getOraFine
     * @par Input
     * prenotazione il 14/12/2026 dalle 10:00 alle 10:01
     * @par Oracle
     * nessuna eccezione; getOraFine() == 10:01
     */
    @Test
    public void testDurataUnMinuto() throws DatiNonValidiException {
        Prenotazione p = crea(aulaA1, rossi, GIORNO, ORE_10, ORE_10.plusMinutes(1));
        assertEquals(ORE_10.plusMinutes(1), p.getOraFine());
    }

    /**
     * @brief UTC11.7 Test Prenotazione – costruttore con data passata.
     *
     * Sono ammesse prenotazioni nel passato (FI3.6).
     *
     * @par Test items
     * class Prenotazione, costruttore, getData
     * @par Input
     * prenotazione il 01/01/2020 dalle 10:00 alle 12:00
     * @par Oracle
     * nessuna eccezione; getData() == 01/01/2020
     */
    @Test
    public void testPrenotazioneNelPassato() throws DatiNonValidiException {
        LocalDate passato = LocalDate.of(2020, 1, 1);
        Prenotazione p = crea(aulaA1, rossi, passato, ORE_10, ORE_12);
        assertEquals(passato, p.getData());
    }

    // ---------------------------------------------------------------
    // siSovrapponeTemporalmente
    // ---------------------------------------------------------------

    /**
     * @brief UTC11.8 Test Prenotazione – siSovrapponeTemporalmente, sovrapposizione parziale.
     *
     * Intervalli parzialmente sovrapposti (11-13 inizia prima che 10-12 finisca).
     *
     * @par Test items
     * class Prenotazione, siSovrapponeTemporalmente
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - altra: aula B2, Bianchi, 14/12/2026 11:00-13:00
     * @par Oracle
     * base.siSovrapponeTemporalmente(altra) è true
     */
    @Test
    public void testSovrapposizioneParziale() throws DatiNonValidiException {
        Prenotazione altra = crea(aulaB2, bianchi, GIORNO, ORE_11, ORE_12.plusHours(1));
        assertTrue(base.siSovrapponeTemporalmente(altra));
    }

    /**
     * @brief UTC11.9 Test Prenotazione – siSovrapponeTemporalmente, intervallo contenuto.
     *
     * Un intervallo contenuto nell'altro si sovrappone.
     *
     * @par Test items
     * class Prenotazione, siSovrapponeTemporalmente
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - altra: aula B2, Bianchi, 14/12/2026 10:30-11:00
     * @par Oracle
     * base.siSovrapponeTemporalmente(altra) è true
     */
    @Test
    public void testSovrapposizioneContenuta() throws DatiNonValidiException {
        Prenotazione altra = crea(aulaB2, bianchi, GIORNO, ORE_10.plusMinutes(30), ORE_11);
        assertTrue(base.siSovrapponeTemporalmente(altra));
    }

    /**
     * @brief UTC11.10 Test Prenotazione – siSovrapponeTemporalmente, stesso intervallo.
     *
     * Stesso identico intervallo.
     *
     * @par Test items
     * class Prenotazione, siSovrapponeTemporalmente
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - altra: aula B2, Bianchi, 14/12/2026 10:00-12:00
     * @par Oracle
     * base.siSovrapponeTemporalmente(altra) è true
     */
    @Test
    public void testSovrapposizioneStessoIntervallo() throws DatiNonValidiException {
        Prenotazione altra = crea(aulaB2, bianchi, GIORNO, ORE_10, ORE_12);
        assertTrue(base.siSovrapponeTemporalmente(altra));
    }

    /**
     * @brief UTC11.11 Test Prenotazione – siSovrapponeTemporalmente, prenotazione subito dopo (valore limite).
     *
     * Valore limite: prenotazioni consecutive (12-13 dopo 10-12) non si sovrappongono.
     *
     * @par Test items
     * class Prenotazione, siSovrapponeTemporalmente
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - dopo: aula A1, Rossi, 14/12/2026 12:00-13:00
     * @par Oracle
     * base.siSovrapponeTemporalmente(dopo) è false
     */
    @Test
    public void testConsecutiveDopo() throws DatiNonValidiException {
        Prenotazione dopo = crea(aulaA1, rossi, GIORNO, ORE_12, ORE_12.plusHours(1));
        assertFalse(base.siSovrapponeTemporalmente(dopo));
    }

    /**
     * @brief UTC11.12 Test Prenotazione – siSovrapponeTemporalmente, prenotazione subito prima (valore limite).
     *
     * Valore limite: prenotazioni consecutive (9-10 prima di 10-12) non si sovrappongono.
     *
     * @par Test items
     * class Prenotazione, siSovrapponeTemporalmente
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - prima: aula A1, Rossi, 14/12/2026 9:00-10:00
     * @par Oracle
     * base.siSovrapponeTemporalmente(prima) è false
     */
    @Test
    public void testConsecutivePrima() throws DatiNonValidiException {
        Prenotazione prima = crea(aulaA1, rossi, GIORNO, ORE_9, ORE_10);
        assertFalse(base.siSovrapponeTemporalmente(prima));
    }

    /**
     * @brief UTC11.13 Test Prenotazione – siSovrapponeTemporalmente, altra data.
     *
     * Stesso orario in un'altra data: nessuna sovrapposizione.
     *
     * @par Test items
     * class Prenotazione, siSovrapponeTemporalmente
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - altra: aula A1, Rossi, 15/12/2026 10:00-12:00
     * @par Oracle
     * base.siSovrapponeTemporalmente(altra) è false
     */
    @Test
    public void testStessoOrarioAltraData() throws DatiNonValidiException {
        Prenotazione altra = crea(aulaA1, rossi, GIORNO.plusDays(1), ORE_10, ORE_12);
        assertFalse(base.siSovrapponeTemporalmente(altra));
    }

    /**
     * @brief UTC11.14 Test Prenotazione – siSovrapponeTemporalmente è simmetrico.
     *
     * La sovrapposizione è simmetrica (postcondizione del metodo).
     *
     * @par Test items
     * class Prenotazione, siSovrapponeTemporalmente
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - sovrapposta: 14/12/2026 11:00-13:00; consecutiva: 14/12/2026 12:00-13:00
     * @par Oracle
     * per entrambe, il risultato è lo stesso scambiando le due prenotazioni
     */
    @Test
    public void testSovrapposizioneSimmetrica() throws DatiNonValidiException {
        Prenotazione sovrapposta = crea(aulaB2, bianchi, GIORNO, ORE_11, ORE_12.plusHours(1));
        Prenotazione consecutiva = crea(aulaB2, bianchi, GIORNO, ORE_12, ORE_12.plusHours(1));

        assertEquals(base.siSovrapponeTemporalmente(sovrapposta),
                sovrapposta.siSovrapponeTemporalmente(base));
        assertEquals(base.siSovrapponeTemporalmente(consecutiva),
                consecutiva.siSovrapponeTemporalmente(base));
    }

    // ---------------------------------------------------------------
    // usaStesseRisorse
    // ---------------------------------------------------------------

    /**
     * @brief UTC11.15 Test Prenotazione – usaStesseRisorse, stessa aula.
     *
     * Stessa aula, docente diverso.
     *
     * @par Test items
     * class Prenotazione, usaStesseRisorse
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - altra: aula A1, Bianchi, stesso orario
     * @par Oracle
     * base.usaStesseRisorse(altra) è true
     */
    @Test
    public void testStessaAula() throws DatiNonValidiException {
        Prenotazione altra = crea(aulaA1, bianchi, GIORNO, ORE_10, ORE_12);
        assertTrue(base.usaStesseRisorse(altra));
    }

    /**
     * @brief UTC11.16 Test Prenotazione – usaStesseRisorse, stesso docente.
     *
     * Stesso docente, aula diversa.
     *
     * @par Test items
     * class Prenotazione, usaStesseRisorse
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - altra: aula B2, Rossi, stesso orario
     * @par Oracle
     * base.usaStesseRisorse(altra) è true
     */
    @Test
    public void testStessoDocente() throws DatiNonValidiException {
        Prenotazione altra = crea(aulaB2, rossi, GIORNO, ORE_10, ORE_12);
        assertTrue(base.usaStesseRisorse(altra));
    }

    /**
     * @brief UTC11.17 Test Prenotazione – usaStesseRisorse, risorse diverse.
     *
     * Aula e docente diversi: nessuna risorsa in comune.
     *
     * @par Test items
     * class Prenotazione, usaStesseRisorse
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - altra: aula B2, Bianchi, stesso orario
     * @par Oracle
     * base.usaStesseRisorse(altra) è false
     */
    @Test
    public void testRisorseDiverse() throws DatiNonValidiException {
        Prenotazione altra = crea(aulaB2, bianchi, GIORNO, ORE_10, ORE_12);
        assertFalse(base.usaStesseRisorse(altra));
    }

    /**
     * @brief UTC11.18 Test Prenotazione – usaStesseRisorse, codice aula in minuscolo.
     *
     * Caso speciale: il confronto avviene sugli identificativi, non sugli oggetti.
     * Un'aula con lo stesso codice scritto in minuscolo è la stessa aula (ED2.1).
     *
     * @par Test items
     * class Prenotazione, usaStesseRisorse; class Aula, equals
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - altra: aula "a1" (altro nome ed edificio), Bianchi, stesso orario
     * @par Oracle
     * base.usaStesseRisorse(altra) è true
     */
    @Test
    public void testStessaAulaCodiceMinuscolo() throws DatiNonValidiException {
        Aula stessaAula = new Aula("a1", "Altro nome", "Altro edificio", 2, 50);
        Prenotazione altra = crea(stessaAula, bianchi, GIORNO, ORE_10, ORE_12);
        assertTrue(base.usaStesseRisorse(altra));
    }

    /**
     * @brief UTC11.19 Test Prenotazione – usaStesseRisorse, email del docente in maiuscolo.
     *
     * Caso speciale: un docente con la stessa email in maiuscolo è lo stesso docente (ED1.1).
     *
     * @par Test items
     * class Prenotazione, usaStesseRisorse; class Docente, equals
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - altra: aula B2, docente "M.ROSSI\@UNISA.IT", stesso orario
     * @par Oracle
     * base.usaStesseRisorse(altra) è true
     */
    @Test
    public void testStessoDocenteEmailMaiuscola() throws DatiNonValidiException {
        Docente stessoDocente = new Docente("M.ROSSI@UNISA.IT", "Mario", "Rossi");
        Prenotazione altra = crea(aulaB2, stessoDocente, GIORNO, ORE_10, ORE_12);
        assertTrue(base.usaStesseRisorse(altra));
    }

    // ---------------------------------------------------------------
    // isFutura, faParteDiSerie, getInizio
    // ---------------------------------------------------------------

    /**
     * @brief UTC11.20 Test Prenotazione – isFutura prima dell'inizio.
     *
     * Un momento precedente all'inizio: la prenotazione è futura.
     *
     * @par Test items
     * class Prenotazione, isFutura
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - adesso: 14/12/2026 9:00
     * @par Oracle
     * base.isFutura(adesso) è true
     */
    @Test
    public void testIsFutura() {
        assertTrue(base.isFutura(LocalDateTime.of(GIORNO, ORE_9)));
    }

    /**
     * @brief UTC11.21 Test Prenotazione – isFutura all'ora di inizio (valore limite).
     *
     * Valore limite: nel momento esatto dell'inizio la prenotazione non è più futura.
     *
     * @par Test items
     * class Prenotazione, isFutura
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - adesso: 14/12/2026 10:00
     * @par Oracle
     * base.isFutura(adesso) è false
     */
    @Test
    public void testIsFuturaMomentoInizio() {
        assertFalse(base.isFutura(LocalDateTime.of(GIORNO, ORE_10)));
    }

    /**
     * @brief UTC11.22 Test Prenotazione – isFutura durante la prenotazione.
     *
     * Prenotazione già iniziata (in corso): non è futura.
     *
     * @par Test items
     * class Prenotazione, isFutura
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - adesso: 14/12/2026 11:00
     * @par Oracle
     * base.isFutura(adesso) è false
     */
    @Test
    public void testIsFuturaInCorso() {
        assertFalse(base.isFutura(LocalDateTime.of(GIORNO, ORE_11)));
    }

    /**
     * @brief UTC11.23 Test Prenotazione – faParteDiSerie per una prenotazione singola.
     *
     * Una prenotazione singola non fa parte di una serie.
     *
     * @par Test items
     * class Prenotazione, faParteDiSerie, getSerie
     * @par Input
     * base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * @par Oracle
     * base.faParteDiSerie() è false e base.getSerie() è null
     */
    @Test
    public void testFaParteDiSerieSingola() {
        assertFalse(base.faParteDiSerie());
        assertNull(base.getSerie());
    }

    /**
     * @brief UTC11.24 Test Prenotazione – faParteDiSerie per un'occorrenza.
     *
     * Un'occorrenza di una serie ne fa parte.
     *
     * @par Test items
     * class Prenotazione, faParteDiSerie
     * @par Input
     * occorrenza: come base, ma con new Serie(3, 28/12/2026)
     * @par Oracle
     * occorrenza.faParteDiSerie() è true
     */
    @Test
    public void testFaParteDiSerieOccorrenza() throws DatiNonValidiException {
        Serie serie = new Serie(3, GIORNO.plusWeeks(2));
        Prenotazione occorrenza = new Prenotazione(aulaA1, rossi, TipoAttivita.LEZIONE,
                CORSO, GIORNO, ORE_10, ORE_12, serie);
        assertTrue(occorrenza.faParteDiSerie());
    }

    /**
     * @brief UTC11.25 Test Prenotazione – getInizio.
     *
     * GetInizio unisce la data e l'ora di inizio.
     *
     * @par Test items
     * class Prenotazione, getInizio
     * @par Input
     * base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * @par Oracle
     * base.getInizio() è 14/12/2026 10:00
     */
    @Test
    public void testGetInizio() {
        assertEquals(LocalDateTime.of(GIORNO, ORE_10), base.getInizio());
    }

    // ---------------------------------------------------------------
    // compareTo (ordine di FI3.11)
    // ---------------------------------------------------------------

    /**
     * @brief UTC11.26 Test Prenotazione – compareTo per data.
     *
     * Primo criterio: la data.
     *
     * @par Test items
     * class Prenotazione, compareTo
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - giornoDopo: aula A1, Rossi, 15/12/2026 9:00-10:00
     * @par Oracle
     * base.compareTo(giornoDopo) minore di 0 e giornoDopo.compareTo(base) maggiore di 0
     */
    @Test
    public void testCompareToData() throws DatiNonValidiException {
        Prenotazione giornoDopo = crea(aulaA1, rossi, GIORNO.plusDays(1), ORE_9, ORE_10);
        assertTrue(base.compareTo(giornoDopo) < 0);
        assertTrue(giornoDopo.compareTo(base) > 0);
    }

    /**
     * @brief UTC11.27 Test Prenotazione – compareTo per ora di inizio.
     *
     * Secondo criterio: a parità di data, l'ora di inizio.
     *
     * @par Test items
     * class Prenotazione, compareTo
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - primaOra: aula B2, Bianchi, 14/12/2026 9:00-10:00
     * @par Oracle
     * primaOra.compareTo(base) minore di 0
     */
    @Test
    public void testCompareToOraInizio() throws DatiNonValidiException {
        Prenotazione primaOra = crea(aulaB2, bianchi, GIORNO, ORE_9, ORE_10);
        assertTrue(primaOra.compareTo(base) < 0);
    }

    /**
     * @brief UTC11.28 Test Prenotazione – compareTo per codice dell'aula.
     *
     * Terzo criterio: a parità di data e ora, il codice dell'aula.
     *
     * @par Test items
     * class Prenotazione, compareTo
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - inB2: aula B2, Bianchi, 14/12/2026 10:00-12:00
     * @par Oracle
     * base.compareTo(inB2) minore di 0 e inB2.compareTo(base) maggiore di 0
     */
    @Test
    public void testCompareToCodiceAula() throws DatiNonValidiException {
        Prenotazione inB2 = crea(aulaB2, bianchi, GIORNO, ORE_10, ORE_12);
        assertTrue(base.compareTo(inB2) < 0);
        assertTrue(inB2.compareTo(base) > 0);
    }

    /**
     * @brief UTC11.29 Test Prenotazione – compareTo con stessa data, ora e aula.
     *
     * Caso speciale: stessa data, ora e codice aula (anche con maiuscole diverse): risultato 0.
     *
     * @par Test items
     * class Prenotazione, compareTo
     * @par Input
     * - base: aula A1, Mario Rossi, lezione, 14/12/2026 10:00-12:00 (setUp)
     * - uguale: aula "a1", Bianchi, 14/12/2026 10:00-11:00
     * @par Oracle
     * base.compareTo(uguale) == 0
     */
    @Test
    public void testCompareToUguali() throws DatiNonValidiException {
        Aula stessaAula = new Aula("a1", "Aula Magna", "Edificio E", 0, 100);
        Prenotazione uguale = crea(stessaAula, bianchi, GIORNO, ORE_10, ORE_11);
        assertEquals(0, base.compareTo(uguale));
    }
}