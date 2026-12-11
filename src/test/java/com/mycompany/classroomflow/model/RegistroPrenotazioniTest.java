/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
import com.mycompany.classroomflow.model.eccezioni.SovrapposizioneException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unità della classe RegistroPrenotazioni.
 */
public class RegistroPrenotazioniTest {

    private static final LocalDate GIORNO = LocalDate.of(2026, 12, 14);
    private static final LocalTime ORE_9 = LocalTime.of(9, 0);
    private static final LocalTime ORE_10 = LocalTime.of(10, 0);
    private static final LocalTime ORE_11 = LocalTime.of(11, 0);
    private static final LocalTime ORE_12 = LocalTime.of(12, 0);
    private static final LocalTime ORE_13 = LocalTime.of(13, 0);

    private RegistroPrenotazioni registro;
    private Aula aulaA1;
    private Aula aulaB2;
    private Docente rossi;
    private Docente bianchi;

    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        registro = new RegistroPrenotazioni();
        aulaA1 = new Aula("A1", "Aula Magna", "Edificio E", 0, 100);
        aulaB2 = new Aula("B2", "Laboratorio", "Edificio F", 1, 30);
        rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("l.bianchi@unisa.it", "Luca", "Bianchi");
    }

    /**
     * Crea una prenotazione singola con le risorse e l'orario indicati.
     */
    private Prenotazione crea(Aula aula, Docente docente, LocalDate data,
            LocalTime inizio, LocalTime fine) throws DatiNonValidiException {
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi 1",
                data, inizio, fine, null);
    }

    // ---------------------------------------------------------------
    // inserisci
    // ---------------------------------------------------------------

    /**
     * Un registro appena creato è vuoto.
     */
    @Test
    public void testRegistroVuoto() {
        assertTrue(registro.tutteOrdinate().isEmpty());
    }

    /**
     * Una prenotazione senza conflitti viene inserita.
     */
    @Test
    public void testInserisci() throws Exception {
        Prenotazione p = crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12);
        registro.inserisci(p);

        assertEquals(1, registro.tutteOrdinate().size());
        assertSame(p, registro.tutteOrdinate().get(0));
    }

    /**
     * Conflitto per aula (FI3.7): stessa aula, docente diverso, orario sovrapposto.
     * Il registro non viene modificato.
     */
    @Test
    public void testInserisciConflittoStessaAula() throws Exception {
        Prenotazione esistente = crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12);
        registro.inserisci(esistente);
        Prenotazione nuova = crea(aulaA1, bianchi, GIORNO, ORE_11, ORE_13);

        SovrapposizioneException e = assertThrows(SovrapposizioneException.class,
                () -> registro.inserisci(nuova));

        assertEquals(1, e.getConflitti().size());
        assertSame(esistente, e.getConflitti().get(0));
        assertEquals(1, registro.tutteOrdinate().size());
    }

    /**
     * Conflitto per docente (FI3.8): stesso docente, aula diversa, orario sovrapposto.
     */
    @Test
    public void testInserisciConflittoStessoDocente() throws Exception {
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12));
        Prenotazione nuova = crea(aulaB2, rossi, GIORNO, ORE_11, ORE_13);

        assertThrows(SovrapposizioneException.class, () -> registro.inserisci(nuova));
        assertEquals(1, registro.tutteOrdinate().size());
    }

    /**
     * Stesso orario ma aula e docente diversi: nessun conflitto.
     */
    @Test
    public void testInserisciRisorseDiverseStessoOrario() throws Exception {
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12));
        registro.inserisci(crea(aulaB2, bianchi, GIORNO, ORE_10, ORE_12));

        assertEquals(2, registro.tutteOrdinate().size());
    }

    /**
     * Valore limite: prenotazioni consecutive nella stessa aula non sono in conflitto.
     */
    @Test
    public void testInserisciConsecutive() throws Exception {
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12));
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_12, ORE_13));

        assertEquals(2, registro.tutteOrdinate().size());
    }

    /**
     * Una nuova prenotazione in conflitto con più prenotazioni le riporta tutte,
     * in ordine cronologico.
     */
    @Test
    public void testInserisciPiuConflitti() throws Exception {
        Prenotazione seconda = crea(aulaA1, rossi, GIORNO, ORE_11, ORE_12);
        Prenotazione prima = crea(aulaB2, bianchi, GIORNO, ORE_9, ORE_10.plusMinutes(30));
        registro.inserisci(seconda);
        registro.inserisci(prima);
        // In aula A1 (conflitto con "seconda") e con il prof. Bianchi (conflitto con "prima").
        Prenotazione nuova = crea(aulaA1, bianchi, GIORNO, ORE_10, ORE_12);

        SovrapposizioneException e = assertThrows(SovrapposizioneException.class,
                () -> registro.inserisci(nuova));

        assertEquals(2, e.getConflitti().size());
        assertSame(prima, e.getConflitti().get(0));
        assertSame(seconda, e.getConflitti().get(1));
    }

    // ---------------------------------------------------------------
    // Contatore delle serie
    // ---------------------------------------------------------------

    /**
     * Gli identificativi partono da 0 e non si ripetono.
     */
    @Test
    public void testNuovoIdSerie() {
        assertEquals(0, registro.nuovoIdSerie());
        assertEquals(1, registro.nuovoIdSerie());
        assertEquals(2, registro.nuovoIdSerie());
    }

    /**
     * getProssimoIdSerie restituisce il valore che sarà assegnato, senza consumarlo.
     */
    @Test
    public void testGetProssimoIdSerie() {
        registro.nuovoIdSerie();
        assertEquals(1, registro.getProssimoIdSerie());
        assertEquals(1, registro.getProssimoIdSerie());
        assertEquals(1, registro.nuovoIdSerie());
    }

    /**
     * Dopo il caricamento dell'archivio il contatore riparte dal valore salvato.
     */
    @Test
    public void testSetProssimoIdSerie() {
        registro.setProssimoIdSerie(10);
        assertEquals(10, registro.getProssimoIdSerie());
        assertEquals(10, registro.nuovoIdSerie());
        assertEquals(11, registro.getProssimoIdSerie());
    }

    // ---------------------------------------------------------------
    // rimuovi
    // ---------------------------------------------------------------

    /**
     * Una prenotazione rimossa non fa più parte del registro.
     */
    @Test
    public void testRimuovi() throws Exception {
        Prenotazione p = crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12);
        Prenotazione altra = crea(aulaB2, bianchi, GIORNO, ORE_10, ORE_12);
        registro.inserisci(p);
        registro.inserisci(altra);

        registro.rimuovi(p);

        assertEquals(1, registro.tutteOrdinate().size());
        assertFalse(registro.tutteOrdinate().contains(p));
    }

    /**
     * Dopo la rimozione l'orario torna libero e si può prenotare di nuovo.
     */
    @Test
    public void testRimuoviLiberaOrario() throws Exception {
        Prenotazione p = crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12);
        registro.inserisci(p);
        registro.rimuovi(p);

        registro.inserisci(crea(aulaA1, bianchi, GIORNO, ORE_10, ORE_12));
        assertEquals(1, registro.tutteOrdinate().size());
    }

    /**
     * Rimuovere una sola occorrenza di una serie lascia le altre (FI3.15).
     */
    @Test
    public void testRimuoviUnaOccorrenza() throws Exception {
        Serie serie = new Serie(registro.nuovoIdSerie(), GIORNO.plusWeeks(2));
        Prenotazione prima = new Prenotazione(aulaA1, rossi, TipoAttivita.LEZIONE,
                "Analisi 1", GIORNO, ORE_10, ORE_12, serie);
        Prenotazione seconda = new Prenotazione(aulaA1, rossi, TipoAttivita.LEZIONE,
                "Analisi 1", GIORNO.plusWeeks(1), ORE_10, ORE_12, serie);
        registro.inserisci(prima);
        registro.inserisci(seconda);

        registro.rimuovi(prima);

        assertEquals(1, registro.tutteOrdinate().size());
        assertSame(seconda, registro.tutteOrdinate().get(0));
    }

    // ---------------------------------------------------------------
    // tutteOrdinate
    // ---------------------------------------------------------------

    /**
     * Le prenotazioni sono ordinate per data, ora di inizio e codice dell'aula (FI3.11),
     * indipendentemente dall'ordine di inserimento.
     */
    @Test
    public void testTutteOrdinate() throws Exception {
        Prenotazione domani = crea(aulaA1, rossi, GIORNO.plusDays(1), ORE_9, ORE_10);
        Prenotazione oggiB2 = crea(aulaB2, bianchi, GIORNO, ORE_10, ORE_11);
        Prenotazione oggiA1 = crea(aulaA1, rossi, GIORNO, ORE_10, ORE_11);
        Prenotazione oggiPresto = crea(aulaB2, rossi, GIORNO, ORE_9, ORE_10);
        registro.inserisci(domani);
        registro.inserisci(oggiB2);
        registro.inserisci(oggiA1);
        registro.inserisci(oggiPresto);

        List<Prenotazione> elenco = registro.tutteOrdinate();

        assertSame(oggiPresto, elenco.get(0));
        assertSame(oggiA1, elenco.get(1));
        assertSame(oggiB2, elenco.get(2));
        assertSame(domani, elenco.get(3));
    }

    /**
     * L'elenco restituito non è modificabile: il registro non si può alterare dall'esterno.
     */
    @Test
    public void testTutteOrdinateNonModificabile() throws Exception {
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12));
        List<Prenotazione> elenco = registro.tutteOrdinate();

        assertThrows(UnsupportedOperationException.class, () -> elenco.clear());
        assertEquals(1, registro.tutteOrdinate().size());
    }

    // ---------------------------------------------------------------
    // filtra
    // ---------------------------------------------------------------

    /**
     * Inserisce tre prenotazioni: A1-Rossi, B2-Rossi, B2-Bianchi.
     */
    private void inserisciTre() throws Exception {
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_9, ORE_10));
        registro.inserisci(crea(aulaB2, rossi, GIORNO, ORE_10, ORE_11));
        registro.inserisci(crea(aulaB2, bianchi, GIORNO, ORE_11, ORE_12));
    }

    /**
     * Filtro per aula (FI3.12).
     */
    @Test
    public void testFiltraPerAula() throws Exception {
        inserisciTre();
        List<Prenotazione> risultato = registro.filtra("B2", null);

        assertEquals(2, risultato.size());
        for (Prenotazione p : risultato) {
            assertEquals(aulaB2, p.getAula());
        }
    }

    /**
     * Filtro per docente (FI3.13).
     */
    @Test
    public void testFiltraPerDocente() throws Exception {
        inserisciTre();
        List<Prenotazione> risultato = registro.filtra(null, "m.rossi@unisa.it");

        assertEquals(2, risultato.size());
        for (Prenotazione p : risultato) {
            assertEquals(rossi, p.getDocente());
        }
    }

    /**
     * Filtro per aula e docente insieme (FI3.14).
     */
    @Test
    public void testFiltraPerAulaEDocente() throws Exception {
        inserisciTre();
        List<Prenotazione> risultato = registro.filtra("B2", "m.rossi@unisa.it");

        assertEquals(1, risultato.size());
        assertEquals(aulaB2, risultato.get(0).getAula());
        assertEquals(rossi, risultato.get(0).getDocente());
    }

    /**
     * Caso speciale: con entrambi i filtri null si ottengono tutte, nello stesso ordine.
     */
    @Test
    public void testFiltraSenzaFiltri() throws Exception {
        inserisciTre();
        assertEquals(registro.tutteOrdinate(), registro.filtra(null, null));
    }

    /**
     * Caso speciale: codice ed email sono confrontati senza distinguere maiuscole e minuscole.
     */
    @Test
    public void testFiltraMaiuscoleMinuscole() throws Exception {
        inserisciTre();
        assertEquals(2, registro.filtra("b2", null).size());
        assertEquals(2, registro.filtra(null, "M.ROSSI@UNISA.IT").size());
    }

    /**
     * Un filtro senza corrispondenze restituisce una lista vuota.
     */
    @Test
    public void testFiltraNessunRisultato() throws Exception {
        inserisciTre();
        assertTrue(registro.filtra("Z9", null).isEmpty());
    }

    // ---------------------------------------------------------------
    // contaFuturePerAula / contaFuturePerDocente
    // ---------------------------------------------------------------

    /**
     * Sono contate solo le prenotazioni future dell'aula indicata (FI1.6).
     */
    @Test
    public void testContaFuturePerAula() throws Exception {
        registro.inserisci(crea(aulaA1, rossi, GIORNO.minusDays(1), ORE_10, ORE_12)); // passata
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12));             // futura
        registro.inserisci(crea(aulaA1, bianchi, GIORNO.plusDays(1), ORE_10, ORE_12)); // futura
        registro.inserisci(crea(aulaB2, rossi, GIORNO.plusDays(2), ORE_10, ORE_12));  // altra aula

        LocalDateTime adesso = LocalDateTime.of(GIORNO, ORE_9);
        assertEquals(2, registro.contaFuturePerAula("A1", adesso));
        assertEquals(1, registro.contaFuturePerAula("b2", adesso));
    }

    /**
     * Valore limite: una prenotazione che inizia esattamente adesso non è futura.
     */
    @Test
    public void testContaFutureMomentoInizio() throws Exception {
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12));

        assertEquals(0, registro.contaFuturePerAula("A1", LocalDateTime.of(GIORNO, ORE_10)));
        assertEquals(0, registro.contaFuturePerDocente("m.rossi@unisa.it",
                LocalDateTime.of(GIORNO, ORE_10)));
    }

    /**
     * Sono contate solo le prenotazioni future del docente indicato (FI2.6).
     */
    @Test
    public void testContaFuturePerDocente() throws Exception {
        registro.inserisci(crea(aulaA1, rossi, GIORNO.minusDays(1), ORE_10, ORE_12)); // passata
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12));             // futura
        registro.inserisci(crea(aulaB2, rossi, GIORNO.plusDays(1), ORE_10, ORE_12));  // futura
        registro.inserisci(crea(aulaB2, bianchi, GIORNO.plusDays(2), ORE_10, ORE_12)); // altro docente

        LocalDateTime adesso = LocalDateTime.of(GIORNO, ORE_9);
        assertEquals(2, registro.contaFuturePerDocente("m.rossi@unisa.it", adesso));
        assertEquals(1, registro.contaFuturePerDocente("L.Bianchi@unisa.it", adesso));
    }

    /**
     * Caso speciale: aula o docente senza prenotazioni.
     */
    @Test
    public void testContaFutureNessuna() {
        LocalDateTime adesso = LocalDateTime.of(GIORNO, ORE_9);
        assertEquals(0, registro.contaFuturePerAula("A1", adesso));
        assertEquals(0, registro.contaFuturePerDocente("m.rossi@unisa.it", adesso));
    }
}