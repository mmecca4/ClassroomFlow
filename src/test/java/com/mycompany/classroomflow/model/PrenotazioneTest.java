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
     * Il costruttore memorizza tutti i valori indicati.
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
     * Denominazione vuota: la prenotazione non viene creata.
     */
    @Test
    public void testDenominazioneVuota() {
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(aulaA1, rossi,
                TipoAttivita.LEZIONE, "", GIORNO, ORE_10, ORE_12, null));
    }

    /**
     * Caso speciale: una denominazione fatta solo di spazi è considerata vuota.
     */
    @Test
    public void testDenominazioneSoloSpazi() {
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(aulaA1, rossi,
                TipoAttivita.LEZIONE, "   ", GIORNO, ORE_10, ORE_12, null));
    }

    /**
     * Valore limite: ora di fine uguale all'ora di inizio (durata nulla).
     */
    @Test
    public void testFineUgualeInizio() {
        assertThrows(DatiNonValidiException.class, () -> crea(aulaA1, rossi, GIORNO, ORE_10, ORE_10));
    }

    /**
     * Ora di fine precedente all'ora di inizio.
     */
    @Test
    public void testFinePrimaDellInizio() {
        assertThrows(DatiNonValidiException.class, () -> crea(aulaA1, rossi, GIORNO, ORE_12, ORE_10));
    }

    /**
     * Valore limite: la durata minima ammessa è di un minuto.
     */
    @Test
    public void testDurataUnMinuto() throws DatiNonValidiException {
        Prenotazione p = crea(aulaA1, rossi, GIORNO, ORE_10, ORE_10.plusMinutes(1));
        assertEquals(ORE_10.plusMinutes(1), p.getOraFine());
    }

    /**
     * Sono ammesse prenotazioni nel passato (FI3.6).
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
     * Intervalli parzialmente sovrapposti (11-13 inizia prima che 10-12 finisca).
     */
    @Test
    public void testSovrapposizioneParziale() throws DatiNonValidiException {
        Prenotazione altra = crea(aulaB2, bianchi, GIORNO, ORE_11, ORE_12.plusHours(1));
        assertTrue(base.siSovrapponeTemporalmente(altra));
    }

    /**
     * Un intervallo contenuto nell'altro si sovrappone.
     */
    @Test
    public void testSovrapposizioneContenuta() throws DatiNonValidiException {
        Prenotazione altra = crea(aulaB2, bianchi, GIORNO, ORE_10.plusMinutes(30), ORE_11);
        assertTrue(base.siSovrapponeTemporalmente(altra));
    }

    /**
     * Stesso identico intervallo.
     */
    @Test
    public void testSovrapposizioneStessoIntervallo() throws DatiNonValidiException {
        Prenotazione altra = crea(aulaB2, bianchi, GIORNO, ORE_10, ORE_12);
        assertTrue(base.siSovrapponeTemporalmente(altra));
    }

    /**
     * Valore limite: prenotazioni consecutive (12-13 dopo 10-12) non si sovrappongono.
     */
    @Test
    public void testConsecutiveDopo() throws DatiNonValidiException {
        Prenotazione dopo = crea(aulaA1, rossi, GIORNO, ORE_12, ORE_12.plusHours(1));
        assertFalse(base.siSovrapponeTemporalmente(dopo));
    }

    /**
     * Valore limite: prenotazioni consecutive (9-10 prima di 10-12) non si sovrappongono.
     */
    @Test
    public void testConsecutivePrima() throws DatiNonValidiException {
        Prenotazione prima = crea(aulaA1, rossi, GIORNO, ORE_9, ORE_10);
        assertFalse(base.siSovrapponeTemporalmente(prima));
    }

    /**
     * Stesso orario in un'altra data: nessuna sovrapposizione.
     */
    @Test
    public void testStessoOrarioAltraData() throws DatiNonValidiException {
        Prenotazione altra = crea(aulaA1, rossi, GIORNO.plusDays(1), ORE_10, ORE_12);
        assertFalse(base.siSovrapponeTemporalmente(altra));
    }

    /**
     * La sovrapposizione è simmetrica (postcondizione del metodo).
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
     * Stessa aula, docente diverso.
     */
    @Test
    public void testStessaAula() throws DatiNonValidiException {
        Prenotazione altra = crea(aulaA1, bianchi, GIORNO, ORE_10, ORE_12);
        assertTrue(base.usaStesseRisorse(altra));
    }

    /**
     * Stesso docente, aula diversa.
     */
    @Test
    public void testStessoDocente() throws DatiNonValidiException {
        Prenotazione altra = crea(aulaB2, rossi, GIORNO, ORE_10, ORE_12);
        assertTrue(base.usaStesseRisorse(altra));
    }

    /**
     * Aula e docente diversi: nessuna risorsa in comune.
     */
    @Test
    public void testRisorseDiverse() throws DatiNonValidiException {
        Prenotazione altra = crea(aulaB2, bianchi, GIORNO, ORE_10, ORE_12);
        assertFalse(base.usaStesseRisorse(altra));
    }

    /**
     * Caso speciale: il confronto avviene sugli identificativi, non sugli oggetti.
     * Un'aula con lo stesso codice scritto in minuscolo è la stessa aula (ED2.1).
     */
    @Test
    public void testStessaAulaCodiceMinuscolo() throws DatiNonValidiException {
        Aula stessaAula = new Aula("a1", "Altro nome", "Altro edificio", 2, 50);
        Prenotazione altra = crea(stessaAula, bianchi, GIORNO, ORE_10, ORE_12);
        assertTrue(base.usaStesseRisorse(altra));
    }

    /**
     * Caso speciale: un docente con la stessa email in maiuscolo è lo stesso docente (ED1.1).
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
     * Un momento precedente all'inizio: la prenotazione è futura.
     */
    @Test
    public void testIsFutura() {
        assertTrue(base.isFutura(LocalDateTime.of(GIORNO, ORE_9)));
    }

    /**
     * Valore limite: nel momento esatto dell'inizio la prenotazione non è più futura.
     */
    @Test
    public void testIsFuturaMomentoInizio() {
        assertFalse(base.isFutura(LocalDateTime.of(GIORNO, ORE_10)));
    }

    /**
     * Prenotazione già iniziata (in corso): non è futura.
     */
    @Test
    public void testIsFuturaInCorso() {
        assertFalse(base.isFutura(LocalDateTime.of(GIORNO, ORE_11)));
    }

    /**
     * Una prenotazione singola non fa parte di una serie.
     */
    @Test
    public void testFaParteDiSerieSingola() {
        assertFalse(base.faParteDiSerie());
        assertNull(base.getSerie());
    }

    /**
     * Un'occorrenza di una serie ne fa parte.
     */
    @Test
    public void testFaParteDiSerieOccorrenza() throws DatiNonValidiException {
        Serie serie = new Serie(3, GIORNO.plusWeeks(2));
        Prenotazione occorrenza = new Prenotazione(aulaA1, rossi, TipoAttivita.LEZIONE,
                CORSO, GIORNO, ORE_10, ORE_12, serie);
        assertTrue(occorrenza.faParteDiSerie());
    }

    /**
     * getInizio unisce la data e l'ora di inizio.
     */
    @Test
    public void testGetInizio() {
        assertEquals(LocalDateTime.of(GIORNO, ORE_10), base.getInizio());
    }

    // ---------------------------------------------------------------
    // compareTo (ordine di FI3.11)
    // ---------------------------------------------------------------

    /**
     * Primo criterio: la data.
     */
    @Test
    public void testCompareToData() throws DatiNonValidiException {
        Prenotazione giornoDopo = crea(aulaA1, rossi, GIORNO.plusDays(1), ORE_9, ORE_10);
        assertTrue(base.compareTo(giornoDopo) < 0);
        assertTrue(giornoDopo.compareTo(base) > 0);
    }

    /**
     * Secondo criterio: a parità di data, l'ora di inizio.
     */
    @Test
    public void testCompareToOraInizio() throws DatiNonValidiException {
        Prenotazione primaOra = crea(aulaB2, bianchi, GIORNO, ORE_9, ORE_10);
        assertTrue(primaOra.compareTo(base) < 0);
    }

    /**
     * Terzo criterio: a parità di data e ora, il codice dell'aula.
     */
    @Test
    public void testCompareToCodiceAula() throws DatiNonValidiException {
        Prenotazione inB2 = crea(aulaB2, bianchi, GIORNO, ORE_10, ORE_12);
        assertTrue(base.compareTo(inB2) < 0);
        assertTrue(inB2.compareTo(base) > 0);
    }

    /**
     * Caso speciale: stessa data, ora e codice aula (anche con maiuscole diverse): risultato 0.
     */
    @Test
    public void testCompareToUguali() throws DatiNonValidiException {
        Aula stessaAula = new Aula("a1", "Aula Magna", "Edificio E", 0, 100);
        Prenotazione uguale = crea(stessaAula, bianchi, GIORNO, ORE_10, ORE_11);
        assertEquals(0, base.compareTo(uguale));
    }
}