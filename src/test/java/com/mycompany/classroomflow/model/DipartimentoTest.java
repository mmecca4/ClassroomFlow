package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.ArchivioException;
import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
import com.mycompany.classroomflow.model.eccezioni.ElementoDuplicatoException;
import com.mycompany.classroomflow.model.eccezioni.ElementoNonTrovatoException;
import com.mycompany.classroomflow.model.eccezioni.OperazioneNonConsentitaException;
import com.mycompany.classroomflow.model.eccezioni.SovrapposizioneException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unita' della classe Dipartimento.
 *
 * Al posto del file usa ArchivioInMemoria (test stub) e un orologio fisso
 * all'1 dicembre 2026 alle 10:00, cosi' i risultati non dipendono dal
 * giorno in cui si eseguono i test.
 */
public class DipartimentoTest {

    private static final LocalDate PASSATO = LocalDate.of(2026, 11, 20);
    private static final LocalDate FUTURO = LocalDate.of(2026, 12, 10);
    private static final LocalTime ORE_9 = LocalTime.of(9, 0);
    private static final LocalTime ORE_11 = LocalTime.of(11, 0);
    private static final LocalTime ORE_10 = LocalTime.of(10, 0);
    private static final LocalTime ORE_12 = LocalTime.of(12, 0);

    private Clock orologio;
    private ArchivioInMemoria archivio;
    private Dipartimento dipartimento;

    /**
     * @brief Fixture: dipartimento vuoto con archivio in memoria e orologio
     *        fisso.
     */
    @BeforeEach
    public void setUp() throws ArchivioException {
        orologio = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC);
        archivio = new ArchivioInMemoria();
        dipartimento = Dipartimento.carica(archivio, orologio);
    }

    /**
     * @brief Aggiunge le aule A1 (50 posti) e B2 (120 posti) e due docenti.
     */
    private void preparaAuleEDocenti() throws Exception {
        dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);
        dipartimento.aggiungiAula("B2", "Laboratorio", "Edificio F", 1, 120);
        dipartimento.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi");
        dipartimento.aggiungiDocente("bianchi@unisa.it", "Anna", "Bianchi");
    }

    // ------------------------------------------------------------------
    // carica (UC0)
    // ------------------------------------------------------------------

    /** UTC1.1: con un archivio vuoto il dipartimento e' vuoto e non salva. */
    @Test
    public void testCaricaArchivioVuoto() {
        assertTrue(dipartimento.getAule().isEmpty());
        assertTrue(dipartimento.getDocentiOrdinati().isEmpty());
        assertTrue(dipartimento.getPrenotazioni().isEmpty());
        assertEquals(0, archivio.getNumeroSalvataggi());
    }

    /** UTC1.2: un nuovo Dipartimento ritrova i dati salvati dal precedente. */
    @Test
    public void testCaricaDatiSalvati() throws Exception {
        preparaAuleEDocenti();
        List<Prenotazione> prima = dipartimento.prenotaRicorrente("A1", "rossi@unisa.it",
                TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11, FUTURO.plusWeeks(1));

        Dipartimento ricaricato = Dipartimento.carica(archivio, orologio);

        assertEquals(2, ricaricato.getAule().size());
        assertEquals(2, ricaricato.getDocentiOrdinati().size());
        assertEquals(2, ricaricato.getPrenotazioni().size());
        // Il contatore delle serie e' stato salvato: la nuova serie ha un
        // identificativo diverso da quella gia' presente.
        List<Prenotazione> dopo = ricaricato.prenotaRicorrente("B2", "bianchi@unisa.it",
                TipoAttivita.ESAME, "Fisica", FUTURO, ORE_9, ORE_11, FUTURO);
        assertNotEquals(prima.get(0).getSerie().getId(), dopo.get(0).getSerie().getId());
    }

    /** UTC1.3: un archivio con due aule con lo stesso codice e' danneggiato. */
    @Test
    public void testCaricaArchivioConAuleDuplicate() throws Exception {
        DatiArchivio dati = new DatiArchivio();
        dati.aule.add(new Aula("A1", "Aula Magna", "Edificio E", 0, 50));
        dati.aule.add(new Aula("a1", "Copia", "Edificio E", 0, 50));
        archivio.setDatiSalvati(dati);

        assertThrows(ArchivioException.class, () -> Dipartimento.carica(archivio, orologio));
    }

    /** UTC1.4: se l'archivio non si puo' leggere, carica solleva l'eccezione. */
    @Test
    public void testCaricaArchivioIlleggibile() {
        archivio.setLetturaFallisce(true);

        assertThrows(ArchivioException.class, () -> Dipartimento.carica(archivio, orologio));
    }

    // ------------------------------------------------------------------
    // Aule (UC1 - UC5)
    // ------------------------------------------------------------------

    /** UTC2.1: l'aula aggiunta fa parte dell'elenco e l'archivio e' salvato. */
    @Test
    public void testAggiungiAula() throws Exception {
        dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);

        assertEquals(1, dipartimento.getAule().size());
        assertEquals("A1", dipartimento.getAule().get(0).getCodice());
        assertEquals(1, archivio.getNumeroSalvataggi());
        assertEquals(1, archivio.getDatiSalvati().aule.size());
    }

    /** UTC2.2: codice gia' presente, anche con maiuscole diverse (UC1, 5b). */
    @Test
    public void testAggiungiAulaCodiceDuplicato() throws Exception {
        dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);

        assertThrows(ElementoDuplicatoException.class,
                () -> dipartimento.aggiungiAula("a1", "Altra", "Edificio F", 1, 30));
        assertEquals(1, dipartimento.getAule().size());
        assertEquals(1, archivio.getNumeroSalvataggi());
    }

    /** UTC2.3: dati non validi, l'aula non viene aggiunta. */
    @Test
    public void testAggiungiAulaDatiNonValidi() {
        assertThrows(DatiNonValidiException.class,
                () -> dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 0));
        assertTrue(dipartimento.getAule().isEmpty());
        assertEquals(0, archivio.getNumeroSalvataggi());
    }

    /** UTC2.4: se il salvataggio fallisce l'aggiunta viene annullata (NF4.2). */
    @Test
    public void testAggiungiAulaSalvataggioFallito() {
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class,
                () -> dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50));
        assertTrue(dipartimento.getAule().isEmpty());
    }

    /** UTC2.5: la modifica cambia i dati ma non il codice. */
    @Test
    public void testModificaAula() throws Exception {
        dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);

        dipartimento.modificaAula("a1", "Aula Nuova", "Edificio F", 2, 80);

        Aula aula = dipartimento.getAule().get(0);
        assertEquals("A1", aula.getCodice());
        assertEquals("Aula Nuova", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals(2, aula.getPiano());
        assertEquals(80, aula.getCapienza());
        assertEquals(2, archivio.getNumeroSalvataggi());
    }

    /** UTC2.6: modifica di un'aula che non esiste. */
    @Test
    public void testModificaAulaNonTrovata() {
        assertThrows(ElementoNonTrovatoException.class,
                () -> dipartimento.modificaAula("Z9", "Aula", "Edificio", 0, 10));
    }

    /** UTC2.7: se il salvataggio fallisce l'aula torna ai dati precedenti. */
    @Test
    public void testModificaAulaSalvataggioFallito() throws Exception {
        dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class,
                () -> dipartimento.modificaAula("A1", "Aula Nuova", "Edificio F", 2, 80));
        Aula aula = dipartimento.getAule().get(0);
        assertEquals("Aula Magna", aula.getNome());
        assertEquals(50, aula.getCapienza());
    }

    /** UTC2.8: eliminazione di un'aula senza prenotazioni. */
    @Test
    public void testEliminaAula() throws Exception {
        dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);

        dipartimento.eliminaAula("A1");

        assertTrue(dipartimento.getAule().isEmpty());
        assertEquals(2, archivio.getNumeroSalvataggi());
    }

    /** UTC2.9: un'aula con prenotazioni future non si elimina (FI1.6). */
    @Test
    public void testEliminaAulaConPrenotazioniFuture() throws Exception {
        preparaAuleEDocenti();
        dipartimento.prenotaSingola("A1", "rossi@unisa.it", TipoAttivita.LEZIONE,
                "Analisi", FUTURO, ORE_9, ORE_11);

        OperazioneNonConsentitaException e = assertThrows(
                OperazioneNonConsentitaException.class,
                () -> dipartimento.eliminaAula("A1"));
        assertEquals(1, e.getNumeroPrenotazioni());
        assertTrue(dipartimento.cercaAulePerCodice("A1").isPresent());
    }

    /** UTC2.10: con sole prenotazioni passate l'aula si elimina e le
     *  prenotazioni restano (FI1.7). */
    @Test
    public void testEliminaAulaConSolePrenotazioniPassate() throws Exception {
        preparaAuleEDocenti();
        dipartimento.prenotaSingola("A1", "rossi@unisa.it", TipoAttivita.LEZIONE,
                "Analisi", PASSATO, ORE_9, ORE_11);

        dipartimento.eliminaAula("A1");

        assertFalse(dipartimento.cercaAulePerCodice("A1").isPresent());
        assertEquals(1, dipartimento.getPrenotazioni().size());
        assertEquals("A1", dipartimento.getPrenotazioni().get(0).getAula().getCodice());
    }

    /** UTC2.11: se il salvataggio fallisce l'aula eliminata torna nell'elenco. */
    @Test
    public void testEliminaAulaSalvataggioFallito() throws Exception {
        dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class, () -> dipartimento.eliminaAula("A1"));
        assertEquals(1, dipartimento.getAule().size());
    }

    /** UTC2.12: ricerca delle aule per nome, codice e capienza (UC5). */
    @Test
    public void testCercaAule() throws Exception {
        preparaAuleEDocenti();

        assertEquals(1, dipartimento.cercaAulePerNome("magna").size());
        assertTrue(dipartimento.cercaAulePerCodice("b2").isPresent());
        assertFalse(dipartimento.cercaAulePerCodice("Z9").isPresent());
        assertEquals(1, dipartimento.cercaAulePerCapienza(100).size());
        assertEquals(2, dipartimento.cercaAulePerCapienza(50).size());
        assertThrows(DatiNonValidiException.class, () -> dipartimento.cercaAulePerCapienza(0));
    }

    // ------------------------------------------------------------------
    // Docenti (UC6 - UC10)
    // ------------------------------------------------------------------

    /** UTC3.1: i docenti aggiunti sono ordinati per cognome (FI2.8). */
    @Test
    public void testAggiungiDocente() throws Exception {
        dipartimento.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi");
        dipartimento.aggiungiDocente("bianchi@unisa.it", "Anna", "Bianchi");

        List<Docente> docenti = dipartimento.getDocentiOrdinati();
        assertEquals(2, docenti.size());
        assertEquals("Bianchi", docenti.get(0).getCognome());
        assertEquals("Rossi", docenti.get(1).getCognome());
        assertEquals(2, archivio.getNumeroSalvataggi());
    }

    /** UTC3.2: email gia' presente, anche con maiuscole diverse. */
    @Test
    public void testAggiungiDocenteEmailDuplicata() throws Exception {
        dipartimento.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi");

        assertThrows(ElementoDuplicatoException.class,
                () -> dipartimento.aggiungiDocente("ROSSI@unisa.it", "Luca", "Rossi"));
        assertEquals(1, dipartimento.getDocentiOrdinati().size());
    }

    /** UTC3.3: email non valida, il docente non viene aggiunto. */
    @Test
    public void testAggiungiDocenteEmailNonValida() {
        assertThrows(DatiNonValidiException.class,
                () -> dipartimento.aggiungiDocente("rossi.unisa.it", "Mario", "Rossi"));
        assertTrue(dipartimento.getDocentiOrdinati().isEmpty());
    }

    /** UTC3.4: se il salvataggio fallisce l'aggiunta viene annullata. */
    @Test
    public void testAggiungiDocenteSalvataggioFallito() {
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class,
                () -> dipartimento.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi"));
        assertTrue(dipartimento.getDocentiOrdinati().isEmpty());
    }

    /** UTC3.5: la modifica cambia nome e cognome ma non l'email. */
    @Test
    public void testModificaDocente() throws Exception {
        dipartimento.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi");

        dipartimento.modificaDocente("rossi@unisa.it", "Marco", "Russo");

        Docente docente = dipartimento.getDocentiOrdinati().get(0);
        assertEquals("rossi@unisa.it", docente.getEmail());
        assertEquals("Marco", docente.getNome());
        assertEquals("Russo", docente.getCognome());
    }

    /** UTC3.6: se il salvataggio fallisce il docente torna ai dati precedenti. */
    @Test
    public void testModificaDocenteSalvataggioFallito() throws Exception {
        dipartimento.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi");
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class,
                () -> dipartimento.modificaDocente("rossi@unisa.it", "Marco", "Russo"));
        Docente docente = dipartimento.getDocentiOrdinati().get(0);
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
    }

    /** UTC3.7: un docente con prenotazioni future non si elimina (FI2.6). */
    @Test
    public void testEliminaDocenteConPrenotazioniFuture() throws Exception {
        preparaAuleEDocenti();
        dipartimento.prenotaSingola("A1", "rossi@unisa.it", TipoAttivita.LEZIONE,
                "Analisi", FUTURO, ORE_9, ORE_11);

        assertThrows(OperazioneNonConsentitaException.class,
                () -> dipartimento.eliminaDocente("rossi@unisa.it"));
        assertTrue(dipartimento.cercaDocentiPerEmail("rossi@unisa.it").isPresent());
    }

    /** UTC3.8: eliminazione di un docente senza prenotazioni future. */
    @Test
    public void testEliminaDocente() throws Exception {
        dipartimento.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi");

        dipartimento.eliminaDocente("rossi@unisa.it");

        assertTrue(dipartimento.getDocentiOrdinati().isEmpty());
    }

    /** UTC3.9: se il salvataggio fallisce il docente eliminato torna. */
    @Test
    public void testEliminaDocenteSalvataggioFallito() throws Exception {
        dipartimento.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi");
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class,
                () -> dipartimento.eliminaDocente("rossi@unisa.it"));
        assertEquals(1, dipartimento.getDocentiOrdinati().size());
    }

    /** UTC3.10: ricerca dei docenti per cognome ed email (UC10). */
    @Test
    public void testCercaDocenti() throws Exception {
        preparaAuleEDocenti();

        assertEquals(1, dipartimento.cercaDocentiPerCognome("rossi").size());
        assertTrue(dipartimento.cercaDocentiPerCognome("Verdi").isEmpty());
        assertTrue(dipartimento.cercaDocentiPerEmail("BIANCHI@unisa.it").isPresent());
        assertFalse(dipartimento.cercaDocentiPerEmail("verdi@unisa.it").isPresent());
    }

    /** UTC3.11: conteggio delle prenotazioni future di aula e docente. */
    @Test
    public void testContaPrenotazioniFuture() throws Exception {
        preparaAuleEDocenti();
        dipartimento.prenotaSingola("A1", "rossi@unisa.it", TipoAttivita.LEZIONE,
                "Analisi", PASSATO, ORE_9, ORE_11);
        dipartimento.prenotaSingola("A1", "rossi@unisa.it", TipoAttivita.LEZIONE,
                "Analisi", FUTURO, ORE_9, ORE_11);

        assertEquals(1, dipartimento.contaPrenotazioniFuturePerAula("A1"));
        assertEquals(1, dipartimento.contaPrenotazioniFuturePerDocente("rossi@unisa.it"));
        assertEquals(0, dipartimento.contaPrenotazioniFuturePerAula("B2"));
    }

    // ------------------------------------------------------------------
    // Prenotazioni (UC11 - UC18)
    // ------------------------------------------------------------------

    /** UTC4.1: prenotazione singola inserita e salvata (UC12). */
    @Test
    public void testPrenotaSingola() throws Exception {
        preparaAuleEDocenti();

        Prenotazione p = dipartimento.prenotaSingola("A1", "rossi@unisa.it",
                TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11);

        assertEquals(1, dipartimento.getPrenotazioni().size());
        assertSame(p, dipartimento.getPrenotazioni().get(0));
        assertNull(p.getSerie());
        assertEquals(1, archivio.getDatiSalvati().prenotazioni.size());
    }

    /** UTC4.2: aula inesistente. */
    @Test
    public void testPrenotaSingolaAulaNonTrovata() throws Exception {
        preparaAuleEDocenti();

        assertThrows(ElementoNonTrovatoException.class,
                () -> dipartimento.prenotaSingola("Z9", "rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11));
        assertTrue(dipartimento.getPrenotazioni().isEmpty());
    }

    /** UTC4.3: stessa aula con orari sovrapposti (UC18). */
    @Test
    public void testPrenotaSingolaSovrapposta() throws Exception {
        preparaAuleEDocenti();
        dipartimento.prenotaSingola("A1", "rossi@unisa.it", TipoAttivita.LEZIONE,
                "Analisi", FUTURO, ORE_9, ORE_11);

        assertThrows(SovrapposizioneException.class,
                () -> dipartimento.prenotaSingola("A1", "bianchi@unisa.it",
                        TipoAttivita.ESAME, "Fisica", FUTURO, ORE_10, ORE_12));
        assertEquals(1, dipartimento.getPrenotazioni().size());
    }

    /** UTC4.4: se il salvataggio fallisce la prenotazione non resta. */
    @Test
    public void testPrenotaSingolaSalvataggioFallito() throws Exception {
        preparaAuleEDocenti();
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class,
                () -> dipartimento.prenotaSingola("A1", "rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11));
        assertTrue(dipartimento.getPrenotazioni().isEmpty());
    }

    /** UTC4.5: ricorrente di 4 settimane, tutte della stessa serie (UC13). */
    @Test
    public void testPrenotaRicorrente() throws Exception {
        preparaAuleEDocenti();

        List<Prenotazione> occorrenze = dipartimento.prenotaRicorrente("A1",
                "rossi@unisa.it", TipoAttivita.LEZIONE, "Analisi",
                FUTURO, ORE_9, ORE_11, FUTURO.plusWeeks(3));

        assertEquals(4, occorrenze.size());
        assertEquals(4, dipartimento.getPrenotazioni().size());
        for (int i = 0; i < occorrenze.size(); i++) {
            assertEquals(FUTURO.plusWeeks(i), occorrenze.get(i).getData());
            assertSame(occorrenze.get(0).getSerie(), occorrenze.get(i).getSerie());
        }
        // 4 salvataggi per aule e docenti, 1 solo per tutta la serie.
        assertEquals(5, archivio.getNumeroSalvataggi());
    }

    /** UTC4.6: se un'occorrenza e' in conflitto non se ne inserisce
     *  nessuna (FI3.9). */
    @Test
    public void testPrenotaRicorrenteConConflitto() throws Exception {
        preparaAuleEDocenti();
        dipartimento.prenotaSingola("A1", "bianchi@unisa.it", TipoAttivita.ESAME,
                "Fisica", FUTURO.plusWeeks(2), ORE_10, ORE_12);

        assertThrows(SovrapposizioneException.class,
                () -> dipartimento.prenotaRicorrente("A1", "rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11,
                        FUTURO.plusWeeks(3)));
        assertEquals(1, dipartimento.getPrenotazioni().size());
    }

    /** UTC4.7: data di termine precedente alla data iniziale. */
    @Test
    public void testPrenotaRicorrenteDataTermineNonValida() throws Exception {
        preparaAuleEDocenti();

        assertThrows(DatiNonValidiException.class,
                () -> dipartimento.prenotaRicorrente("A1", "rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11,
                        FUTURO.minusDays(1)));
        assertTrue(dipartimento.getPrenotazioni().isEmpty());
    }

    /** UTC4.8: se il salvataggio fallisce nessuna occorrenza resta. */
    @Test
    public void testPrenotaRicorrenteSalvataggioFallito() throws Exception {
        preparaAuleEDocenti();
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class,
                () -> dipartimento.prenotaRicorrente("A1", "rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11,
                        FUTURO.plusWeeks(3)));
        assertTrue(dipartimento.getPrenotazioni().isEmpty());
    }

    /** UTC4.8: se l'inserimento di una serie fallisce, per conflitto o per
     *  salvataggio non riuscito, il numero della serie non viene consumato
     *  e la serie successiva riceve il numero atteso (NF4.2). */
    @Test
    public void testPrenotaRicorrenteFallitaNonConsumaIdSerie() throws Exception {
        preparaAuleEDocenti();
        int atteso = archivio.getDatiSalvati().prossimoIdSerie;
        dipartimento.prenotaSingola("A1", "bianchi@unisa.it", TipoAttivita.ESAME,
                "Fisica", FUTURO.plusWeeks(2), ORE_10, ORE_12);

        assertThrows(SovrapposizioneException.class,
                () -> dipartimento.prenotaRicorrente("A1", "rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11,
                        FUTURO.plusWeeks(3)));
        archivio.setSalvataggioFallisce(true);
        assertThrows(ArchivioException.class,
                () -> dipartimento.prenotaRicorrente("B2", "rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11,
                        FUTURO.plusWeeks(3)));
        archivio.setSalvataggioFallisce(false);

        List<Prenotazione> occorrenze = dipartimento.prenotaRicorrente("B2",
                "rossi@unisa.it", TipoAttivita.LEZIONE, "Analisi",
                FUTURO, ORE_9, ORE_11, FUTURO.plusWeeks(3));
        assertEquals(atteso, occorrenze.get(0).getSerie().getId());
        assertEquals(atteso + 1, archivio.getDatiSalvati().prossimoIdSerie);
    }

    /** UTC4.9: aule libere per fascia oraria e capienza (UC11). */
    @Test
    public void testAuleLibere() throws Exception {
        preparaAuleEDocenti();
        dipartimento.prenotaSingola("A1", "rossi@unisa.it", TipoAttivita.LEZIONE,
                "Analisi", FUTURO, ORE_9, ORE_11);

        List<Aula> libere = dipartimento.auleLibere(FUTURO, ORE_10, ORE_12, 10);
        assertEquals(1, libere.size());
        assertEquals("B2", libere.get(0).getCodice());

        // Fascia consecutiva: A1 e' libera dalle 11 alle 12.
        assertEquals(2, dipartimento.auleLibere(FUTURO, ORE_11, ORE_12, 10).size());
        // Capienza minima: solo B2 ha almeno 100 posti.
        assertEquals(1, dipartimento.auleLibere(FUTURO, ORE_11, ORE_12, 100).size());
    }

    /** UTC4.10: fascia oraria non valida. */
    @Test
    public void testAuleLibereOrarioNonValido() throws Exception {
        preparaAuleEDocenti();

        assertThrows(DatiNonValidiException.class,
                () -> dipartimento.auleLibere(FUTURO, ORE_11, ORE_9, 10));
    }

    /** UTC4.11: filtro per aula, per docente e senza filtri (UC15). */
    @Test
    public void testFiltraPrenotazioni() throws Exception {
        preparaAuleEDocenti();
        dipartimento.prenotaSingola("A1", "rossi@unisa.it", TipoAttivita.LEZIONE,
                "Analisi", FUTURO, ORE_9, ORE_11);
        dipartimento.prenotaSingola("B2", "bianchi@unisa.it", TipoAttivita.ESAME,
                "Fisica", FUTURO, ORE_9, ORE_11);

        assertEquals(1, dipartimento.filtraPrenotazioni("A1", null).size());
        assertEquals(1, dipartimento.filtraPrenotazioni(null, "bianchi@unisa.it").size());
        assertEquals(0, dipartimento.filtraPrenotazioni("A1", "bianchi@unisa.it").size());
        assertEquals(2, dipartimento.filtraPrenotazioni(null, null).size());
    }

    /** UTC4.12: cancellare un'occorrenza lascia le altre (UC16, FI3.15). */
    @Test
    public void testCancellaPrenotazione() throws Exception {
        preparaAuleEDocenti();
        List<Prenotazione> occorrenze = dipartimento.prenotaRicorrente("A1",
                "rossi@unisa.it", TipoAttivita.LEZIONE, "Analisi",
                FUTURO, ORE_9, ORE_11, FUTURO.plusWeeks(3));

        dipartimento.cancellaPrenotazione(occorrenze.get(1));

        assertEquals(3, dipartimento.getPrenotazioni().size());
        assertFalse(dipartimento.getPrenotazioni().contains(occorrenze.get(1)));
    }

    /** UTC4.13: se il salvataggio fallisce la prenotazione cancellata torna. */
    @Test
    public void testCancellaPrenotazioneSalvataggioFallito() throws Exception {
        preparaAuleEDocenti();
        Prenotazione p = dipartimento.prenotaSingola("A1", "rossi@unisa.it",
                TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11);
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class, () -> dipartimento.cancellaPrenotazione(p));
        assertEquals(1, dipartimento.getPrenotazioni().size());
    }

    /** UTC4.14: cancellazione dalla terza occorrenza in poi (UC17). */
    @Test
    public void testCancellaOccorrenzeDa() throws Exception {
        preparaAuleEDocenti();
        List<Prenotazione> occorrenze = dipartimento.prenotaRicorrente("A1",
                "rossi@unisa.it", TipoAttivita.LEZIONE, "Analisi",
                FUTURO, ORE_9, ORE_11, FUTURO.plusWeeks(3));

        assertEquals(2, dipartimento.contaOccorrenzeDa(occorrenze.get(2)));
        assertEquals(2, dipartimento.cancellaOccorrenzeDa(occorrenze.get(2)));

        List<Prenotazione> rimaste = dipartimento.getPrenotazioni();
        assertEquals(2, rimaste.size());
        assertTrue(rimaste.contains(occorrenze.get(0)));
        assertTrue(rimaste.contains(occorrenze.get(1)));
    }

    /** UTC4.15: se il salvataggio fallisce tutte le occorrenze tornano. */
    @Test
    public void testCancellaOccorrenzeDaSalvataggioFallito() throws Exception {
        preparaAuleEDocenti();
        List<Prenotazione> occorrenze = dipartimento.prenotaRicorrente("A1",
                "rossi@unisa.it", TipoAttivita.LEZIONE, "Analisi",
                FUTURO, ORE_9, ORE_11, FUTURO.plusWeeks(3));
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class,
                () -> dipartimento.cancellaOccorrenzeDa(occorrenze.get(1)));
        assertEquals(4, dipartimento.getPrenotazioni().size());
    }
}