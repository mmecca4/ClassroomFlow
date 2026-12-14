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
import java.util.ArrayList;
import java.util.Arrays;

/**
 * @brief Test di unità della classe RegistroPrenotazioni.
 *
 * Casi di test UTC16.1–UTC16.42, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Maria Mecca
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
     * @brief UTC16.1 Test RegistroPrenotazioni – costruttore.
     *
     * Un registro appena creato è vuoto.
     *
     * @par Test items
     * class RegistroPrenotazioni, costruttore, tutteOrdinate
     * @par Input
     * new RegistroPrenotazioni()
     * @par Oracle
     * tutteOrdinate() è vuota
     */
    @Test
    public void testRegistroVuoto() {
        assertTrue(registro.tutteOrdinate().isEmpty());
    }

    /**
     * @brief UTC16.2 Test RegistroPrenotazioni – inserisci senza conflitti.
     *
     * Una prenotazione senza conflitti viene inserita.
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisci, tutteOrdinate
     * @par Input
     * - registro vuoto (setUp); le prenotazioni sono "Analisi 1" del 14/12/2026, salvo diversa indicazione
     * - inserisci(aula A1, Rossi, 10-12)
     * @par Oracle
     * tutteOrdinate() contiene solo quella prenotazione
     */
    @Test
    public void testInserisci() throws Exception {
        Prenotazione p = crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12);
        registro.inserisci(p);

        assertEquals(1, registro.tutteOrdinate().size());
        assertSame(p, registro.tutteOrdinate().get(0));
    }

    /**
     * @brief UTC16.3 Test RegistroPrenotazioni – inserisci con conflitto di aula.
     *
     * Conflitto per aula (FI3.7): stessa aula, docente diverso, orario sovrapposto.
     * Il registro non viene modificato.
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisci, tutteOrdinate; class SovrapposizioneException, getConflitti
     * @par Input
     * - registro vuoto (setUp); le prenotazioni sono "Analisi 1" del 14/12/2026, salvo diversa indicazione
     * - esistente: aula A1, Rossi, 10-12
     * - nuova: aula A1, Bianchi, 11-13
     * @par Oracle
     * SovrapposizioneException con conflitti [esistente]; il registro ha ancora 1 prenotazione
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
     * @brief UTC16.4 Test RegistroPrenotazioni – inserisci con conflitto di docente.
     *
     * Conflitto per docente (FI3.8): stesso docente, aula diversa, orario sovrapposto.
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisci, tutteOrdinate
     * @par Input
     * - registro vuoto (setUp); le prenotazioni sono "Analisi 1" del 14/12/2026, salvo diversa indicazione
     * - esistente: aula A1, Rossi, 10-12
     * - nuova: aula B2, Rossi, 11-13
     * @par Oracle
     * SovrapposizioneException; il registro ha ancora 1 prenotazione
     */
    @Test
    public void testInserisciConflittoStessoDocente() throws Exception {
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12));
        Prenotazione nuova = crea(aulaB2, rossi, GIORNO, ORE_11, ORE_13);

        assertThrows(SovrapposizioneException.class, () -> registro.inserisci(nuova));
        assertEquals(1, registro.tutteOrdinate().size());
    }

    /**
     * @brief UTC16.5 Test RegistroPrenotazioni – inserisci con risorse diverse nello stesso orario.
     *
     * Stesso orario ma aula e docente diversi: nessun conflitto.
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisci, tutteOrdinate
     * @par Input
     * - registro vuoto (setUp); le prenotazioni sono "Analisi 1" del 14/12/2026, salvo diversa indicazione
     * - aula A1 Rossi 10-12, poi aula B2 Bianchi 10-12
     * @par Oracle
     * il registro ha 2 prenotazioni
     */
    @Test
    public void testInserisciRisorseDiverseStessoOrario() throws Exception {
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12));
        registro.inserisci(crea(aulaB2, bianchi, GIORNO, ORE_10, ORE_12));

        assertEquals(2, registro.tutteOrdinate().size());
    }

    /**
     * @brief UTC16.6 Test RegistroPrenotazioni – inserisci prenotazioni consecutive (valore limite).
     *
     * Valore limite: prenotazioni consecutive nella stessa aula non sono in conflitto.
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisci, tutteOrdinate
     * @par Input
     * - registro vuoto (setUp); le prenotazioni sono "Analisi 1" del 14/12/2026, salvo diversa indicazione
     * - aula A1 Rossi 10-12, poi aula A1 Rossi 12-13
     * @par Oracle
     * il registro ha 2 prenotazioni
     */
    @Test
    public void testInserisciConsecutive() throws Exception {
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12));
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_12, ORE_13));

        assertEquals(2, registro.tutteOrdinate().size());
    }

    /**
     * @brief UTC16.7 Test RegistroPrenotazioni – inserisci con più conflitti.
     *
     * Una nuova prenotazione in conflitto con più prenotazioni le riporta tutte,
     * in ordine cronologico.
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisci; class SovrapposizioneException, getConflitti
     * @par Input
     * - registro vuoto (setUp); le prenotazioni sono "Analisi 1" del 14/12/2026, salvo diversa indicazione
     * - seconda: aula A1, Rossi, 11-12; prima: aula B2, Bianchi, 9-10:30
     * - nuova: aula A1, Bianchi, 10-12
     * @par Oracle
     * SovrapposizioneException con conflitti [prima, seconda], in ordine cronologico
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
     * @brief UTC16.8 Test RegistroPrenotazioni – nuovoIdSerie.
     *
     * Gli identificativi partono da 0 e non si ripetono.
     *
     * @par Test items
     * class RegistroPrenotazioni, nuovoIdSerie
     * @par Input
     * tre chiamate a nuovoIdSerie() su un registro nuovo
     * @par Oracle
     * restituiscono 0, 1 e 2
     */
    @Test
    public void testNuovoIdSerie() {
        assertEquals(0, registro.nuovoIdSerie());
        assertEquals(1, registro.nuovoIdSerie());
        assertEquals(2, registro.nuovoIdSerie());
    }

    /**
     * @brief UTC16.9 Test RegistroPrenotazioni – getProssimoIdSerie.
     *
     * GetProssimoIdSerie restituisce il valore che sarà assegnato, senza consumarlo.
     *
     * @par Test items
     * class RegistroPrenotazioni, nuovoIdSerie, getProssimoIdSerie
     * @par Input
     * nuovoIdSerie(); poi due volte getProssimoIdSerie(); poi nuovoIdSerie()
     * @par Oracle
     * getProssimoIdSerie() restituisce 1 entrambe le volte; il nuovoIdSerie() successivo restituisce 1
     */
    @Test
    public void testGetProssimoIdSerie() {
        registro.nuovoIdSerie();
        assertEquals(1, registro.getProssimoIdSerie());
        assertEquals(1, registro.getProssimoIdSerie());
        assertEquals(1, registro.nuovoIdSerie());
    }

    /**
     * @brief UTC16.10 Test RegistroPrenotazioni – setProssimoIdSerie.
     *
     * Dopo il caricamento dell'archivio il contatore riparte dal valore salvato.
     *
     * @par Test items
     * class RegistroPrenotazioni, setProssimoIdSerie, getProssimoIdSerie, nuovoIdSerie
     * @par Input
     * setProssimoIdSerie(10); getProssimoIdSerie(); nuovoIdSerie(); getProssimoIdSerie()
     * @par Oracle
     * 10, 10, 11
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
     * @brief UTC16.11 Test RegistroPrenotazioni – rimuovi.
     *
     * Una prenotazione rimossa non fa più parte del registro.
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisci, rimuovi, tutteOrdinate
     * @par Input
     * - registro vuoto (setUp); le prenotazioni sono "Analisi 1" del 14/12/2026, salvo diversa indicazione
     * - p: aula A1 Rossi 10-12; altra: aula B2 Bianchi 10-12; rimuovi(p)
     * @par Oracle
     * il registro ha 1 prenotazione e non contiene p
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
     * @brief UTC16.12 Test RegistroPrenotazioni – rimuovi libera l'orario.
     *
     * Dopo la rimozione l'orario torna libero e si può prenotare di nuovo.
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisci, rimuovi
     * @par Input
     * - registro vuoto (setUp); le prenotazioni sono "Analisi 1" del 14/12/2026, salvo diversa indicazione
     * - inserisci e rimuovi aula A1 Rossi 10-12; poi inserisci aula A1 Bianchi 10-12
     * @par Oracle
     * nessuna eccezione; il registro ha 1 prenotazione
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
     * @brief UTC16.13 Test RegistroPrenotazioni – rimuovi una sola occorrenza di una serie.
     *
     * Rimuovere una sola occorrenza di una serie lascia le altre (FI3.15).
     *
     * @par Test items
     * class RegistroPrenotazioni, nuovoIdSerie, inserisci, rimuovi; class Serie
     * @par Input
     * - registro vuoto (setUp); le prenotazioni sono "Analisi 1" del 14/12/2026, salvo diversa indicazione
     * - due occorrenze della stessa serie (14/12 e 21/12, aula A1, Rossi); rimuovi(prima)
     * @par Oracle
     * resta solo l'occorrenza del 21/12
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
     * @brief UTC16.14 Test RegistroPrenotazioni – tutteOrdinate.
     *
     * Le prenotazioni sono ordinate per data, ora di inizio e codice dell'aula (FI3.11),
     * indipendentemente dall'ordine di inserimento.
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisci, tutteOrdinate
     * @par Input
     * - registro vuoto (setUp); le prenotazioni sono "Analisi 1" del 14/12/2026, salvo diversa indicazione
     * - inserite in ordine: 15/12 A1 9-10, 14/12 B2 10-11, 14/12 A1 10-11, 14/12 B2 9-10
     * @par Oracle
     * ordine: 14/12 B2 9-10, 14/12 A1 10-11, 14/12 B2 10-11, 15/12 A1 9-10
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
     * @brief UTC16.15 Test RegistroPrenotazioni – tutteOrdinate restituisce una lista non modificabile.
     *
     * L'elenco restituito non è modificabile: il registro non si può alterare dall'esterno.
     *
     * @par Test items
     * class RegistroPrenotazioni, tutteOrdinate
     * @par Input
     * - registro vuoto (setUp); le prenotazioni sono "Analisi 1" del 14/12/2026, salvo diversa indicazione
     * - una prenotazione inserita; tutteOrdinate().clear()
     * @par Oracle
     * UnsupportedOperationException; il registro ha ancora 1 prenotazione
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
     * @brief UTC16.16 Test RegistroPrenotazioni – filtra per aula.
     *
     * Filtro per aula (FI3.12).
     *
     * @par Test items
     * class RegistroPrenotazioni, filtra
     * @par Input
     * - tre prenotazioni del 14/12/2026: A1-Rossi 9-10, B2-Rossi 10-11, B2-Bianchi 11-12
     * - filtra("B2", null)
     * @par Oracle
     * 2 prenotazioni, tutte in aula B2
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
     * @brief UTC16.17 Test RegistroPrenotazioni – filtra per docente.
     *
     * Filtro per docente (FI3.13).
     *
     * @par Test items
     * class RegistroPrenotazioni, filtra
     * @par Input
     * - tre prenotazioni del 14/12/2026: A1-Rossi 9-10, B2-Rossi 10-11, B2-Bianchi 11-12
     * - filtra(null, "m.rossi\@unisa.it")
     * @par Oracle
     * 2 prenotazioni, tutte di Rossi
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
     * @brief UTC16.18 Test RegistroPrenotazioni – filtra per aula e docente.
     *
     * Filtro per aula e docente insieme (FI3.14).
     *
     * @par Test items
     * class RegistroPrenotazioni, filtra
     * @par Input
     * - tre prenotazioni del 14/12/2026: A1-Rossi 9-10, B2-Rossi 10-11, B2-Bianchi 11-12
     * - filtra("B2", "m.rossi\@unisa.it")
     * @par Oracle
     * 1 prenotazione: aula B2, Rossi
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
     * @brief UTC16.19 Test RegistroPrenotazioni – filtra senza filtri.
     *
     * Caso speciale: con entrambi i filtri null si ottengono tutte, nello stesso ordine.
     *
     * @par Test items
     * class RegistroPrenotazioni, filtra, tutteOrdinate
     * @par Input
     * - tre prenotazioni del 14/12/2026: A1-Rossi 9-10, B2-Rossi 10-11, B2-Bianchi 11-12
     * - filtra(null, null)
     * @par Oracle
     * lo stesso risultato di tutteOrdinate()
     */
    @Test
    public void testFiltraSenzaFiltri() throws Exception {
        inserisciTre();
        assertEquals(registro.tutteOrdinate(), registro.filtra(null, null));
    }

    /**
     * @brief UTC16.20 Test RegistroPrenotazioni – filtra senza distinguere maiuscole e minuscole.
     *
     * Caso speciale: codice ed email sono confrontati senza distinguere maiuscole e minuscole.
     *
     * @par Test items
     * class RegistroPrenotazioni, filtra
     * @par Input
     * - tre prenotazioni del 14/12/2026: A1-Rossi 9-10, B2-Rossi 10-11, B2-Bianchi 11-12
     * - filtra("b2", null) e filtra(null, "M.ROSSI\@UNISA.IT")
     * @par Oracle
     * entrambe restituiscono 2 prenotazioni
     */
    @Test
    public void testFiltraMaiuscoleMinuscole() throws Exception {
        inserisciTre();
        assertEquals(2, registro.filtra("b2", null).size());
        assertEquals(2, registro.filtra(null, "M.ROSSI@UNISA.IT").size());
    }

    /**
     * @brief UTC16.21 Test RegistroPrenotazioni – filtra senza risultati.
     *
     * Un filtro senza corrispondenze restituisce una lista vuota.
     *
     * @par Test items
     * class RegistroPrenotazioni, filtra
     * @par Input
     * - tre prenotazioni del 14/12/2026: A1-Rossi 9-10, B2-Rossi 10-11, B2-Bianchi 11-12
     * - filtra("Z9", null)
     * @par Oracle
     * lista vuota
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
     * @brief UTC16.22 Test RegistroPrenotazioni – contaFuturePerAula.
     *
     * Sono contate solo le prenotazioni future dell'aula indicata (FI1.6).
     *
     * @par Test items
     * class RegistroPrenotazioni, contaFuturePerAula
     * @par Input
     * - aula A1: 13/12 (passata), 14/12 e 15/12 (future); aula B2: 16/12
     * - adesso: 14/12/2026 9:00
     * @par Oracle
     * contaFuturePerAula("A1") == 2 e contaFuturePerAula("b2") == 1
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
     * @brief UTC16.23 Test RegistroPrenotazioni – conteggio all'ora di inizio (valore limite).
     *
     * Valore limite: una prenotazione che inizia esattamente adesso non è futura.
     *
     * @par Test items
     * class RegistroPrenotazioni, contaFuturePerAula, contaFuturePerDocente
     * @par Input
     * - aula A1, Rossi, 14/12/2026 10-12
     * - adesso: 14/12/2026 10:00
     * @par Oracle
     * entrambi i conteggi valgono 0
     */
    @Test
    public void testContaFutureMomentoInizio() throws Exception {
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12));

        assertEquals(0, registro.contaFuturePerAula("A1", LocalDateTime.of(GIORNO, ORE_10)));
        assertEquals(0, registro.contaFuturePerDocente("m.rossi@unisa.it",
                LocalDateTime.of(GIORNO, ORE_10)));
    }

    /**
     * @brief UTC16.24 Test RegistroPrenotazioni – contaFuturePerDocente.
     *
     * Sono contate solo le prenotazioni future del docente indicato (FI2.6).
     *
     * @par Test items
     * class RegistroPrenotazioni, contaFuturePerDocente
     * @par Input
     * - Rossi: 13/12 (passata), 14/12 e 15/12 (future); Bianchi: 16/12
     * - adesso: 14/12/2026 9:00
     * @par Oracle
     * contaFuturePerDocente("m.rossi\@unisa.it") == 2 e ("L.Bianchi\@unisa.it") == 1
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
     * @brief UTC16.25 Test RegistroPrenotazioni – conteggio senza prenotazioni.
     *
     * Caso speciale: aula o docente senza prenotazioni.
     *
     * @par Test items
     * class RegistroPrenotazioni, contaFuturePerAula, contaFuturePerDocente
     * @par Input
     * registro vuoto; adesso: 14/12/2026 9:00
     * @par Oracle
     * entrambi i conteggi valgono 0
     */
    @Test
    public void testContaFutureNessuna() {
        LocalDateTime adesso = LocalDateTime.of(GIORNO, ORE_9);
        assertEquals(0, registro.contaFuturePerAula("A1", adesso));
        assertEquals(0, registro.contaFuturePerDocente("m.rossi@unisa.it", adesso));
    }
    
    // ---------------------------------------------------------------
    // Serie: inserisciSerie, contaOccorrenzeDa, rimuoviOccorrenzeDa, ripristina
    // ---------------------------------------------------------------

    /**
     * Crea le occorrenze settimanali di una serie in aula A1 con il prof. Rossi,
     * dalle 10 alle 12, a partire da GIORNO.
     */
    private List<Prenotazione> creaSerie(int settimane) throws DatiNonValidiException {
        Serie serie = new Serie(registro.nuovoIdSerie(), GIORNO.plusWeeks(settimane - 1));
        List<Prenotazione> occorrenze = new ArrayList<>();
        for (int i = 0; i < settimane; i++) {
            occorrenze.add(new Prenotazione(aulaA1, rossi, TipoAttivita.LEZIONE,
                    "Analisi 1", GIORNO.plusWeeks(i), ORE_10, ORE_12, serie));
        }
        return occorrenze;
    }

    /**
     * @brief UTC16.26 Test RegistroPrenotazioni – inserisciSerie senza conflitti.
     *
     * Una serie senza conflitti viene inserita per intero.
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisciSerie, tutteOrdinate
     * @par Input
     * serie di 4 occorrenze settimanali in aula A1 con Rossi, 10-12, dal 14/12/2026
     * @par Oracle
     * il registro contiene tutte e 4 le occorrenze
     */
    @Test
    public void testInserisciSerie() throws Exception {
        List<Prenotazione> occorrenze = creaSerie(4);
        registro.inserisciSerie(occorrenze);

        assertEquals(4, registro.tutteOrdinate().size());
        assertTrue(registro.tutteOrdinate().containsAll(occorrenze));
    }

    /**
     * @brief UTC16.27 Test RegistroPrenotazioni – inserisciSerie con una sola occorrenza (valore limite).
     *
     * Valore limite: una serie con una sola occorrenza.
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisciSerie, tutteOrdinate
     * @par Input
     * serie di 1 occorrenze settimanali in aula A1 con Rossi, 10-12, dal 14/12/2026
     * @par Oracle
     * il registro ha 1 prenotazione
     */
    @Test
    public void testInserisciSerieUnaOccorrenza() throws Exception {
        registro.inserisciSerie(creaSerie(1));
        assertEquals(1, registro.tutteOrdinate().size());
    }

    /**
     * @brief UTC16.28 Test RegistroPrenotazioni – inserisciSerie con un conflitto.
     *
     * Tutto o niente: basta un'occorrenza in conflitto e non viene inserita nessuna.
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisci, inserisciSerie; class SovrapposizioneException, getConflitti
     * @par Input
     * - esistente: aula A1, Bianchi, 28/12/2026 11-12
     * - serie di 4 occorrenze settimanali in aula A1 con Rossi, 10-12, dal 14/12/2026
     * @par Oracle
     * SovrapposizioneException con la sola occorrenza del 28/12; il registro contiene solo esistente
     */
    @Test
    public void testInserisciSerieConflittoNessunaInserita() throws Exception {
        Prenotazione esistente = crea(aulaA1, bianchi, GIORNO.plusWeeks(2), ORE_11, ORE_12);
        registro.inserisci(esistente);
        List<Prenotazione> occorrenze = creaSerie(4);

        SovrapposizioneException e = assertThrows(SovrapposizioneException.class,
                () -> registro.inserisciSerie(occorrenze));

        assertEquals(1, e.getConflitti().size());
        assertSame(occorrenze.get(2), e.getConflitti().get(0));
        assertEquals(1, registro.tutteOrdinate().size());
        assertSame(esistente, registro.tutteOrdinate().get(0));
    }

    /**
     * @brief UTC16.29 Test RegistroPrenotazioni – inserisciSerie con più conflitti.
     *
     * Più occorrenze in conflitto sono riportate tutte, in ordine cronologico (FI3.10),
     * e le loro date compaiono nel messaggio (IU5.2).
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisciSerie; class SovrapposizioneException, getConflitti, getMessage
     * @par Input
     * - esistenti: aula B2, Rossi, 04/01/2027 9-11; aula A1, Bianchi, 14/12/2026 11-12
     * - serie di 4 occorrenze settimanali in aula A1 con Rossi, 10-12, dal 14/12/2026
     * @par Oracle
     * i conflitti sono le occorrenze del 14/12/2026 e del 04/01/2027, in quest'ordine, ed entrambe le date sono nel messaggio
     */
    @Test
    public void testInserisciSerieConflittiInOrdine() throws Exception {
        registro.inserisci(crea(aulaB2, rossi, GIORNO.plusWeeks(3), ORE_9, ORE_11));
        registro.inserisci(crea(aulaA1, bianchi, GIORNO, ORE_11, ORE_12));
        List<Prenotazione> occorrenze = creaSerie(4);

        SovrapposizioneException e = assertThrows(SovrapposizioneException.class,
                () -> registro.inserisciSerie(occorrenze));

        assertEquals(Arrays.asList(occorrenze.get(0), occorrenze.get(3)), e.getConflitti());
        assertTrue(e.getMessage().contains("14/12/2026"));
        assertTrue(e.getMessage().contains("04/01/2027"));
    }

    /**
     * @brief UTC16.30 Test RegistroPrenotazioni – contaOccorrenzeDa.
     *
     * ContaOccorrenzeDa conta l'occorrenza indicata e le successive della stessa serie.
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisciSerie, contaOccorrenzeDa, tutteOrdinate
     * @par Input
     * - serie di 4 occorrenze settimanali in aula A1 con Rossi, 10-12, dal 14/12/2026
     * - contaOccorrenzeDa dalla 1a, dalla 3a e dalla 4a occorrenza
     * @par Oracle
     * 4, 2 e 1; il registro ha ancora 4 prenotazioni
     */
    @Test
    public void testContaOccorrenzeDa() throws Exception {
        List<Prenotazione> occorrenze = creaSerie(4);
        registro.inserisciSerie(occorrenze);

        assertEquals(4, registro.contaOccorrenzeDa(occorrenze.get(0)));
        assertEquals(2, registro.contaOccorrenzeDa(occorrenze.get(2)));
        // Valore limite: dall'ultima occorrenza si conta solo quella.
        assertEquals(1, registro.contaOccorrenzeDa(occorrenze.get(3)));
        // Il conteggio non modifica il registro.
        assertEquals(4, registro.tutteOrdinate().size());
    }

    /**
     * @brief UTC16.31 Test RegistroPrenotazioni – contaOccorrenzeDa per una prenotazione singola.
     *
     * Caso speciale: per una prenotazione singola il conteggio è 1.
     *
     * @par Test items
     * class RegistroPrenotazioni, contaOccorrenzeDa
     * @par Input
     * singola: aula A1, Rossi, 14/12/2026 10-12
     * @par Oracle
     * contaOccorrenzeDa(singola) == 1
     */
    @Test
    public void testContaOccorrenzeDaSingola() throws Exception {
        Prenotazione singola = crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12);
        registro.inserisci(singola);
        assertEquals(1, registro.contaOccorrenzeDa(singola));
    }

    /**
     * @brief UTC16.32 Test RegistroPrenotazioni – contaOccorrenzeDa con due serie.
     *
     * Le occorrenze di un'altra serie non sono contate.
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisciSerie, inserisci, contaOccorrenzeDa
     * @par Input
     * - serie di 3 occorrenze settimanali in aula A1 con Rossi, 10-12, dal 14/12/2026
     * - altra serie di 3 occorrenze "Fisica" in aula B2 con Bianchi
     * @par Oracle
     * contaOccorrenzeDa dalla 1a occorrenza della prima serie == 3
     */
    @Test
    public void testContaOccorrenzeDaAltraSerie() throws Exception {
        List<Prenotazione> prima = creaSerie(3);
        registro.inserisciSerie(prima);
        Serie altra = new Serie(registro.nuovoIdSerie(), GIORNO.plusWeeks(2));
        for (int i = 0; i < 3; i++) {
            registro.inserisci(new Prenotazione(aulaB2, bianchi, TipoAttivita.ESAME,
                    "Fisica", GIORNO.plusWeeks(i), ORE_10, ORE_12, altra));
        }

        assertEquals(3, registro.contaOccorrenzeDa(prima.get(0)));
    }

    /**
     * @brief UTC16.33 Test RegistroPrenotazioni – rimuoviOccorrenzeDa.
     *
     * Rimuove l'occorrenza indicata e le successive; le precedenti restano (FI3.16, FI3.17).
     *
     * @par Test items
     * class RegistroPrenotazioni, inserisciSerie, rimuoviOccorrenzeDa, tutteOrdinate
     * @par Input
     * - serie di 4 occorrenze settimanali in aula A1 con Rossi, 10-12, dal 14/12/2026
     * - rimuoviOccorrenzeDa(3a occorrenza)
     * @par Oracle
     * rimosse la 3a e la 4a; restano la 1a e la 2a
     */
    @Test
    public void testRimuoviOccorrenzeDa() throws Exception {
        List<Prenotazione> occorrenze = creaSerie(4);
        registro.inserisciSerie(occorrenze);

        List<Prenotazione> rimosse = registro.rimuoviOccorrenzeDa(occorrenze.get(2));

        assertEquals(Arrays.asList(occorrenze.get(2), occorrenze.get(3)), rimosse);
        assertEquals(Arrays.asList(occorrenze.get(0), occorrenze.get(1)),
                registro.tutteOrdinate());
    }

    /**
     * @brief UTC16.34 Test RegistroPrenotazioni – rimuoviOccorrenzeDa dalla prima occorrenza (valore limite).
     *
     * Valore limite: partendo dalla prima occorrenza si rimuove l'intera serie.
     *
     * @par Test items
     * class RegistroPrenotazioni, rimuoviOccorrenzeDa, tutteOrdinate
     * @par Input
     * - serie di 3 occorrenze settimanali in aula A1 con Rossi, 10-12, dal 14/12/2026
     * - rimuoviOccorrenzeDa(1a occorrenza)
     * @par Oracle
     * 3 occorrenze rimosse; il registro è vuoto
     */
    @Test
    public void testRimuoviOccorrenzeDaPrima() throws Exception {
        List<Prenotazione> occorrenze = creaSerie(3);
        registro.inserisciSerie(occorrenze);

        assertEquals(3, registro.rimuoviOccorrenzeDa(occorrenze.get(0)).size());
        assertTrue(registro.tutteOrdinate().isEmpty());
    }

    /**
     * @brief UTC16.35 Test RegistroPrenotazioni – rimuoviOccorrenzeDa per una prenotazione singola.
     *
     * Caso speciale: per una prenotazione singola si rimuove solo quella.
     *
     * @par Test items
     * class RegistroPrenotazioni, rimuoviOccorrenzeDa, tutteOrdinate
     * @par Input
     * - singola: aula A1 Rossi 10-12; altra: aula B2 Bianchi 10-12
     * - rimuoviOccorrenzeDa(singola)
     * @par Oracle
     * rimossa solo singola; resta solo altra
     */
    @Test
    public void testRimuoviOccorrenzeDaSingola() throws Exception {
        Prenotazione singola = crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12);
        Prenotazione altra = crea(aulaB2, bianchi, GIORNO, ORE_10, ORE_12);
        registro.inserisci(singola);
        registro.inserisci(altra);

        assertEquals(Arrays.asList(singola), registro.rimuoviOccorrenzeDa(singola));
        assertEquals(Arrays.asList(altra), registro.tutteOrdinate());
    }

    /**
     * @brief UTC16.36 Test RegistroPrenotazioni – ripristina dopo una cancellazione.
     *
     * Ripristina annulla una cancellazione: il registro torna com'era (NF4.2).
     *
     * @par Test items
     * class RegistroPrenotazioni, rimuoviOccorrenzeDa, ripristina, tutteOrdinate
     * @par Input
     * - serie di 4 occorrenze settimanali in aula A1 con Rossi, 10-12, dal 14/12/2026
     * - rimuoviOccorrenzeDa(2a occorrenza), poi ripristina(rimosse)
     * @par Oracle
     * tutteOrdinate() è uguale a prima della cancellazione
     */
    @Test
    public void testRipristina() throws Exception {
        List<Prenotazione> occorrenze = creaSerie(4);
        registro.inserisciSerie(occorrenze);
        List<Prenotazione> prima = registro.tutteOrdinate();

        List<Prenotazione> rimosse = registro.rimuoviOccorrenzeDa(occorrenze.get(1));
        registro.ripristina(rimosse);

        assertEquals(prima, registro.tutteOrdinate());
    }

    /**
     * @brief UTC16.37 Test RegistroPrenotazioni – ripristina su un registro vuoto.
     *
     * Ripristina usato al caricamento dell'archivio: registro vuoto, poi tutte le prenotazioni.
     *
     * @par Test items
     * class RegistroPrenotazioni, ripristina, tutteOrdinate
     * @par Input
     * ripristina([aula A1 Rossi 10-12, aula B2 Bianchi 10-12])
     * @par Oracle
     * il registro ha 2 prenotazioni
     */
    @Test
    public void testRipristinaRegistroVuoto() throws Exception {
        List<Prenotazione> salvate = Arrays.asList(
                crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12),
                crea(aulaB2, bianchi, GIORNO, ORE_10, ORE_12));

        registro.ripristina(salvate);

        assertEquals(2, registro.tutteOrdinate().size());
    }

    /**
     * @brief UTC16.38 Test RegistroPrenotazioni – ripristina con una lista vuota.
     *
     * Caso speciale: ripristinare una lista vuota non cambia niente.
     *
     * @par Test items
     * class RegistroPrenotazioni, ripristina, tutteOrdinate
     * @par Input
     * ripristina(lista vuota) su un registro vuoto
     * @par Oracle
     * il registro resta vuoto
     */
    @Test
    public void testRipristinaListaVuota() {
        registro.ripristina(new ArrayList<>());
        assertTrue(registro.tutteOrdinate().isEmpty());
    }

    // ---------------------------------------------------------------
    // aulaLibera
    // ---------------------------------------------------------------

    /**
     * @brief UTC16.39 Test RegistroPrenotazioni – aulaLibera senza prenotazioni.
     *
     * Un'aula senza prenotazioni è libera.
     *
     * @par Test items
     * class RegistroPrenotazioni, aulaLibera
     * @par Input
     * registro vuoto; aulaLibera(A1, 14/12/2026, 10:00, 12:00)
     * @par Oracle
     * true
     */
    @Test
    public void testAulaLiberaSenzaPrenotazioni() {
        assertTrue(registro.aulaLibera(aulaA1, GIORNO, ORE_10, ORE_12));
    }

    /**
     * @brief UTC16.40 Test RegistroPrenotazioni – aulaLibera con aula occupata.
     *
     * Un'aula prenotata in un orario sovrapposto non è libera.
     *
     * @par Test items
     * class RegistroPrenotazioni, aulaLibera
     * @par Input
     * - aula A1, Rossi, 14/12/2026 10-12
     * - aulaLibera(A1, 14/12/2026, 11:00, 13:00)
     * @par Oracle
     * false
     */
    @Test
    public void testAulaOccupata() throws Exception {
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12));
        assertFalse(registro.aulaLibera(aulaA1, GIORNO, ORE_11, ORE_13));
    }

    /**
     * @brief UTC16.41 Test RegistroPrenotazioni – aulaLibera nelle fasce consecutive (valore limite).
     *
     * Valore limite: la fascia subito dopo (o subito prima) di una prenotazione è libera.
     *
     * @par Test items
     * class RegistroPrenotazioni, aulaLibera
     * @par Input
     * - aula A1, Rossi, 14/12/2026 10-12
     * - aulaLibera(A1, 14/12, 12:00, 13:00) e aulaLibera(A1, 14/12, 9:00, 10:00)
     * @par Oracle
     * entrambe true
     */
    @Test
    public void testAulaLiberaFasceConsecutive() throws Exception {
        registro.inserisci(crea(aulaA1, rossi, GIORNO, ORE_10, ORE_12));
        assertTrue(registro.aulaLibera(aulaA1, GIORNO, ORE_12, ORE_13));
        assertTrue(registro.aulaLibera(aulaA1, GIORNO, ORE_9, ORE_10));
    }

    /**
     * @brief UTC16.42 Test RegistroPrenotazioni – aulaLibera con altre aule o altri giorni.
     *
     * Le prenotazioni di altre aule o di altri giorni non contano.
     *
     * @par Test items
     * class RegistroPrenotazioni, aulaLibera
     * @par Input
     * - aula B2 il 14/12 10-12; aula A1 il 15/12 10-12
     * - aulaLibera(A1, 14/12/2026, 10:00, 12:00)
     * @par Oracle
     * true
     */
    @Test
    public void testAulaLiberaAltraAulaOAltroGiorno() throws Exception {
        registro.inserisci(crea(aulaB2, rossi, GIORNO, ORE_10, ORE_12));
        registro.inserisci(crea(aulaA1, bianchi, GIORNO.plusDays(1), ORE_10, ORE_12));
        assertTrue(registro.aulaLibera(aulaA1, GIORNO, ORE_10, ORE_12));
    }
}
