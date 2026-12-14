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
 *
 * Casi di test UTC19.1–UTC19.43, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Dario Zinno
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

    /**
     * @brief UTC19.1 Test Dipartimento – carica con archivio vuoto.
     *
     * Con un archivio vuoto il dipartimento e' vuoto e non salva.
     *
     * @par Test items
     * class Dipartimento, carica, getAule, getDocentiOrdinati, getPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * @par Oracle
     * nessuna aula, docente o prenotazione; nessun salvataggio
     */
    @Test
    public void testCaricaArchivioVuoto() {
        assertTrue(dipartimento.getAule().isEmpty());
        assertTrue(dipartimento.getDocentiOrdinati().isEmpty());
        assertTrue(dipartimento.getPrenotazioni().isEmpty());
        assertEquals(0, archivio.getNumeroSalvataggi());
    }

    /**
     * @brief UTC19.2 Test Dipartimento – carica con dati salvati.
     *
     * Un nuovo Dipartimento ritrova i dati salvati dal precedente.
     *
     * @par Test items
     * class Dipartimento, carica, prenotaRicorrente, getAule, getDocentiOrdinati, getPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - serie "Analisi" di 2 settimane dal 10/12/2026; nuovo Dipartimento.carica sullo stesso archivio; poi nuova serie "Fisica"
     * @par Oracle
     * il dipartimento ricaricato ha 2 aule, 2 docenti, 2 prenotazioni; la nuova serie ha un identificativo diverso
     */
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

    /**
     * @brief UTC19.3 Test Dipartimento – carica con aule duplicate.
     *
     * Un archivio con due aule con lo stesso codice e' danneggiato.
     *
     * @par Test items
     * class Dipartimento, carica; class ArchivioInMemoria (test stub)
     * @par Input
     * archivio con le aule "A1" e "a1"; Dipartimento.carica(archivio, orologio)
     * @par Oracle
     * viene sollevata ArchivioException
     */
    @Test
    public void testCaricaArchivioConAuleDuplicate() throws Exception {
        DatiArchivio dati = new DatiArchivio();
        dati.aule.add(new Aula("A1", "Aula Magna", "Edificio E", 0, 50));
        dati.aule.add(new Aula("a1", "Copia", "Edificio E", 0, 50));
        archivio.setDatiSalvati(dati);

        assertThrows(ArchivioException.class, () -> Dipartimento.carica(archivio, orologio));
    }

    /**
     * @brief UTC19.4 Test Dipartimento – carica con archivio illeggibile.
     *
     * Se l'archivio non si puo' leggere, carica solleva l'eccezione.
     *
     * @par Test items
     * class Dipartimento, carica; class ArchivioInMemoria (test stub)
     * @par Input
     * archivio impostato per far fallire la lettura; Dipartimento.carica(archivio, orologio)
     * @par Oracle
     * viene sollevata ArchivioException
     */
    @Test
    public void testCaricaArchivioIlleggibile() {
        archivio.setLetturaFallisce(true);

        assertThrows(ArchivioException.class, () -> Dipartimento.carica(archivio, orologio));
    }

    // ------------------------------------------------------------------
    // Aule (UC1 - UC5)
    // ------------------------------------------------------------------

    /**
     * @brief UTC19.5 Test Dipartimento – aggiungiAula.
     *
     * L'aula aggiunta fa parte dell'elenco e l'archivio e' salvato.
     *
     * @par Test items
     * class Dipartimento, aggiungiAula, getAule; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50)
     * @par Oracle
     * 1 aula con codice "A1"; 1 salvataggio che contiene 1 aula
     */
    @Test
    public void testAggiungiAula() throws Exception {
        dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);

        assertEquals(1, dipartimento.getAule().size());
        assertEquals("A1", dipartimento.getAule().get(0).getCodice());
        assertEquals(1, archivio.getNumeroSalvataggi());
        assertEquals(1, archivio.getDatiSalvati().aule.size());
    }

    /**
     * @brief UTC19.6 Test Dipartimento – aggiungiAula con codice già presente.
     *
     * Codice gia' presente, anche con maiuscole diverse (UC1, 5b).
     *
     * @par Test items
     * class Dipartimento, aggiungiAula, getAule; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aggiungiAula("A1", ...), poi aggiungiAula("a1", "Altra", "Edificio F", 1, 30)
     * @par Oracle
     * ElementoDuplicatoException; resta 1 aula e 1 solo salvataggio
     */
    @Test
    public void testAggiungiAulaCodiceDuplicato() throws Exception {
        dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);

        assertThrows(ElementoDuplicatoException.class,
                () -> dipartimento.aggiungiAula("a1", "Altra", "Edificio F", 1, 30));
        assertEquals(1, dipartimento.getAule().size());
        assertEquals(1, archivio.getNumeroSalvataggi());
    }

    /**
     * @brief UTC19.7 Test Dipartimento – aggiungiAula con dati non validi.
     *
     * Dati non validi, l'aula non viene aggiunta.
     *
     * @par Test items
     * class Dipartimento, aggiungiAula, getAule; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 0)
     * @par Oracle
     * DatiNonValidiException; nessuna aula e nessun salvataggio
     */
    @Test
    public void testAggiungiAulaDatiNonValidi() {
        assertThrows(DatiNonValidiException.class,
                () -> dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 0));
        assertTrue(dipartimento.getAule().isEmpty());
        assertEquals(0, archivio.getNumeroSalvataggi());
    }

    /**
     * @brief UTC19.8 Test Dipartimento – aggiungiAula con salvataggio non riuscito.
     *
     * Se il salvataggio fallisce l'aggiunta viene annullata (NF4.2).
     *
     * @par Test items
     * class Dipartimento, aggiungiAula, getAule; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - l'archivio è impostato per far fallire il salvataggio
     * - aggiungiAula("A1", ...)
     * @par Oracle
     * ArchivioException; nessuna aula in memoria
     */
    @Test
    public void testAggiungiAulaSalvataggioFallito() {
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class,
                () -> dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50));
        assertTrue(dipartimento.getAule().isEmpty());
    }

    /**
     * @brief UTC19.9 Test Dipartimento – modificaAula.
     *
     * La modifica cambia i dati ma non il codice.
     *
     * @par Test items
     * class Dipartimento, aggiungiAula, modificaAula, getAule; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aula A1; modificaAula("a1", "Aula Nuova", "Edificio F", 2, 80)
     * @par Oracle
     * codice "A1", nome "Aula Nuova", edificio "Edificio F", piano 2, capienza 80; 2 salvataggi
     */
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

    /**
     * @brief UTC19.10 Test Dipartimento – modificaAula con aula inesistente.
     *
     * Modifica di un'aula che non esiste.
     *
     * @par Test items
     * class Dipartimento, modificaAula; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - modificaAula("Z9", "Aula", "Edificio", 0, 10)
     * @par Oracle
     * viene sollevata ElementoNonTrovatoException
     */
    @Test
    public void testModificaAulaNonTrovata() {
        assertThrows(ElementoNonTrovatoException.class,
                () -> dipartimento.modificaAula("Z9", "Aula", "Edificio", 0, 10));
    }

    /**
     * @brief UTC19.11 Test Dipartimento – modificaAula con salvataggio non riuscito.
     *
     * Se il salvataggio fallisce l'aula torna ai dati precedenti.
     *
     * @par Test items
     * class Dipartimento, modificaAula, getAule; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aula A1 "Aula Magna" da 50 posti
     * - l'archivio è impostato per far fallire il salvataggio
     * - modificaAula("A1", "Aula Nuova", "Edificio F", 2, 80)
     * @par Oracle
     * ArchivioException; l'aula ha ancora nome "Aula Magna" e capienza 50
     */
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

    /**
     * @brief UTC19.12 Test Dipartimento – eliminaAula.
     *
     * Eliminazione di un'aula senza prenotazioni.
     *
     * @par Test items
     * class Dipartimento, aggiungiAula, eliminaAula, getAule; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aula A1; eliminaAula("A1")
     * @par Oracle
     * nessuna aula; 2 salvataggi
     */
    @Test
    public void testEliminaAula() throws Exception {
        dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);

        dipartimento.eliminaAula("A1");

        assertTrue(dipartimento.getAule().isEmpty());
        assertEquals(2, archivio.getNumeroSalvataggi());
    }

    /**
     * @brief UTC19.13 Test Dipartimento – eliminaAula con prenotazioni future.
     *
     * Un'aula con prenotazioni future non si elimina (FI1.6).
     *
     * @par Test items
     * class Dipartimento, prenotaSingola, eliminaAula, cercaAulePerCodice; class OperazioneNonConsentitaException; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - prenotazione in A1 il 10/12/2026 9-11; eliminaAula("A1")
     * @par Oracle
     * OperazioneNonConsentitaException con 1 prenotazione; l'aula A1 esiste ancora
     */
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

    /**
     * @brief UTC19.14 Test Dipartimento – eliminaAula con sole prenotazioni passate.
     *
     * Con sole prenotazioni passate l'aula si elimina e le
     * prenotazioni restano (FI1.7).
     *
     * @par Test items
     * class Dipartimento, prenotaSingola, eliminaAula, cercaAulePerCodice, getPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - prenotazione in A1 il 20/11/2026 9-11; eliminaAula("A1")
     * @par Oracle
     * l'aula A1 non esiste più; resta 1 prenotazione, ancora riferita ad A1
     */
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

    /**
     * @brief UTC19.15 Test Dipartimento – eliminaAula con salvataggio non riuscito.
     *
     * Se il salvataggio fallisce l'aula eliminata torna nell'elenco.
     *
     * @par Test items
     * class Dipartimento, eliminaAula, getAule; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aula A1
     * - l'archivio è impostato per far fallire il salvataggio
     * - eliminaAula("A1")
     * @par Oracle
     * ArchivioException; l'aula è ancora nell'elenco
     */
    @Test
    public void testEliminaAulaSalvataggioFallito() throws Exception {
        dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class, () -> dipartimento.eliminaAula("A1"));
        assertEquals(1, dipartimento.getAule().size());
    }

    /**
     * @brief UTC19.16 Test Dipartimento – ricerca delle aule.
     *
     * Ricerca delle aule per nome, codice e capienza (UC5).
     *
     * @par Test items
     * class Dipartimento, cercaAulePerNome, cercaAulePerCodice, cercaAulePerCapienza; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - cercaAulePerNome("magna"); cercaAulePerCodice("b2") e ("Z9"); cercaAulePerCapienza(100), (50) e (0)
     * @par Oracle
     * 1 aula; B2 trovata, Z9 no; 1 aula, 2 aule, DatiNonValidiException
     */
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

    /**
     * @brief UTC19.17 Test Dipartimento – aggiungiDocente.
     *
     * I docenti aggiunti sono ordinati per cognome (FI2.8).
     *
     * @par Test items
     * class Dipartimento, aggiungiDocente, getDocentiOrdinati; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aggiungiDocente Mario Rossi, poi Anna Bianchi
     * @par Oracle
     * ordine: Bianchi, Rossi; 2 salvataggi
     */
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

    /**
     * @brief UTC19.18 Test Dipartimento – aggiungiDocente con email già presente.
     *
     * Email gia' presente, anche con maiuscole diverse.
     *
     * @par Test items
     * class Dipartimento, aggiungiDocente, getDocentiOrdinati; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - docente rossi\@unisa.it; aggiungiDocente("ROSSI\@unisa.it", "Luca", "Rossi")
     * @par Oracle
     * ElementoDuplicatoException; resta 1 docente
     */
    @Test
    public void testAggiungiDocenteEmailDuplicata() throws Exception {
        dipartimento.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi");

        assertThrows(ElementoDuplicatoException.class,
                () -> dipartimento.aggiungiDocente("ROSSI@unisa.it", "Luca", "Rossi"));
        assertEquals(1, dipartimento.getDocentiOrdinati().size());
    }

    /**
     * @brief UTC19.19 Test Dipartimento – aggiungiDocente con email non valida.
     *
     * Email non valida, il docente non viene aggiunto.
     *
     * @par Test items
     * class Dipartimento, aggiungiDocente, getDocentiOrdinati; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aggiungiDocente("rossi.unisa.it", "Mario", "Rossi")
     * @par Oracle
     * DatiNonValidiException; nessun docente
     */
    @Test
    public void testAggiungiDocenteEmailNonValida() {
        assertThrows(DatiNonValidiException.class,
                () -> dipartimento.aggiungiDocente("rossi.unisa.it", "Mario", "Rossi"));
        assertTrue(dipartimento.getDocentiOrdinati().isEmpty());
    }

    /**
     * @brief UTC19.20 Test Dipartimento – aggiungiDocente con salvataggio non riuscito.
     *
     * Se il salvataggio fallisce l'aggiunta viene annullata.
     *
     * @par Test items
     * class Dipartimento, aggiungiDocente, getDocentiOrdinati; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - l'archivio è impostato per far fallire il salvataggio
     * - aggiungiDocente("rossi\@unisa.it", "Mario", "Rossi")
     * @par Oracle
     * ArchivioException; nessun docente in memoria
     */
    @Test
    public void testAggiungiDocenteSalvataggioFallito() {
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class,
                () -> dipartimento.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi"));
        assertTrue(dipartimento.getDocentiOrdinati().isEmpty());
    }

    /**
     * @brief UTC19.21 Test Dipartimento – modificaDocente.
     *
     * La modifica cambia nome e cognome ma non l'email.
     *
     * @par Test items
     * class Dipartimento, aggiungiDocente, modificaDocente, getDocentiOrdinati; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - docente Mario Rossi; modificaDocente("rossi\@unisa.it", "Marco", "Russo")
     * @par Oracle
     * email "rossi\@unisa.it", nome "Marco", cognome "Russo"
     */
    @Test
    public void testModificaDocente() throws Exception {
        dipartimento.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi");

        dipartimento.modificaDocente("rossi@unisa.it", "Marco", "Russo");

        Docente docente = dipartimento.getDocentiOrdinati().get(0);
        assertEquals("rossi@unisa.it", docente.getEmail());
        assertEquals("Marco", docente.getNome());
        assertEquals("Russo", docente.getCognome());
    }

    /**
     * @brief UTC19.22 Test Dipartimento – modificaDocente con salvataggio non riuscito.
     *
     * Se il salvataggio fallisce il docente torna ai dati precedenti.
     *
     * @par Test items
     * class Dipartimento, modificaDocente, getDocentiOrdinati; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - docente Mario Rossi
     * - l'archivio è impostato per far fallire il salvataggio
     * - modificaDocente("rossi\@unisa.it", "Marco", "Russo")
     * @par Oracle
     * ArchivioException; il docente è ancora Mario Rossi
     */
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

    /**
     * @brief UTC19.23 Test Dipartimento – eliminaDocente con prenotazioni future.
     *
     * Un docente con prenotazioni future non si elimina (FI2.6).
     *
     * @par Test items
     * class Dipartimento, prenotaSingola, eliminaDocente, cercaDocentiPerEmail; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - prenotazione di Rossi il 10/12/2026 9-11; eliminaDocente("rossi\@unisa.it")
     * @par Oracle
     * OperazioneNonConsentitaException; il docente esiste ancora
     */
    @Test
    public void testEliminaDocenteConPrenotazioniFuture() throws Exception {
        preparaAuleEDocenti();
        dipartimento.prenotaSingola("A1", "rossi@unisa.it", TipoAttivita.LEZIONE,
                "Analisi", FUTURO, ORE_9, ORE_11);

        assertThrows(OperazioneNonConsentitaException.class,
                () -> dipartimento.eliminaDocente("rossi@unisa.it"));
        assertTrue(dipartimento.cercaDocentiPerEmail("rossi@unisa.it").isPresent());
    }

    /**
     * @brief UTC19.24 Test Dipartimento – eliminaDocente.
     *
     * Eliminazione di un docente senza prenotazioni future.
     *
     * @par Test items
     * class Dipartimento, aggiungiDocente, eliminaDocente, getDocentiOrdinati; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - docente rossi\@unisa.it; eliminaDocente("rossi\@unisa.it")
     * @par Oracle
     * nessun docente
     */
    @Test
    public void testEliminaDocente() throws Exception {
        dipartimento.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi");

        dipartimento.eliminaDocente("rossi@unisa.it");

        assertTrue(dipartimento.getDocentiOrdinati().isEmpty());
    }

    /**
     * @brief UTC19.25 Test Dipartimento – eliminaDocente con salvataggio non riuscito.
     *
     * Se il salvataggio fallisce il docente eliminato torna.
     *
     * @par Test items
     * class Dipartimento, eliminaDocente, getDocentiOrdinati; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - docente rossi\@unisa.it
     * - l'archivio è impostato per far fallire il salvataggio
     * - eliminaDocente("rossi\@unisa.it")
     * @par Oracle
     * ArchivioException; resta 1 docente
     */
    @Test
    public void testEliminaDocenteSalvataggioFallito() throws Exception {
        dipartimento.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi");
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class,
                () -> dipartimento.eliminaDocente("rossi@unisa.it"));
        assertEquals(1, dipartimento.getDocentiOrdinati().size());
    }

    /**
     * @brief UTC19.26 Test Dipartimento – ricerca dei docenti.
     *
     * Ricerca dei docenti per cognome ed email (UC10).
     *
     * @par Test items
     * class Dipartimento, cercaDocentiPerCognome, cercaDocentiPerEmail; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - cercaDocentiPerCognome("rossi") e ("Verdi"); cercaDocentiPerEmail("BIANCHI\@unisa.it") e ("verdi\@unisa.it")
     * @par Oracle
     * 1 docente; nessuno; Bianchi trovata; nessuno
     */
    @Test
    public void testCercaDocenti() throws Exception {
        preparaAuleEDocenti();

        assertEquals(1, dipartimento.cercaDocentiPerCognome("rossi").size());
        assertTrue(dipartimento.cercaDocentiPerCognome("Verdi").isEmpty());
        assertTrue(dipartimento.cercaDocentiPerEmail("BIANCHI@unisa.it").isPresent());
        assertFalse(dipartimento.cercaDocentiPerEmail("verdi@unisa.it").isPresent());
    }

    /**
     * @brief UTC19.27 Test Dipartimento – conteggio delle prenotazioni future.
     *
     * Conteggio delle prenotazioni future di aula e docente.
     *
     * @par Test items
     * class Dipartimento, prenotaSingola, contaPrenotazioniFuturePerAula, contaPrenotazioniFuturePerDocente; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - prenotazioni di Rossi in A1 il 20/11/2026 (passata) e il 10/12/2026 (futura)
     * @par Oracle
     * aula A1: 1; docente rossi\@unisa.it: 1; aula B2: 0
     */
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

    /**
     * @brief UTC19.28 Test Dipartimento – prenotaSingola.
     *
     * Prenotazione singola inserita e salvata (UC12).
     *
     * @par Test items
     * class Dipartimento, prenotaSingola, getPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - prenotaSingola("A1", "rossi\@unisa.it", LEZIONE, "Analisi", 10/12/2026, 9:00, 11:00)
     * @par Oracle
     * 1 prenotazione, quella restituita, senza serie; l'archivio salvato contiene 1 prenotazione
     */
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

    /**
     * @brief UTC19.29 Test Dipartimento – prenotaSingola con aula inesistente.
     *
     * Aula inesistente.
     *
     * @par Test items
     * class Dipartimento, prenotaSingola, getPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - prenotaSingola("Z9", ...)
     * @par Oracle
     * ElementoNonTrovatoException; nessuna prenotazione
     */
    @Test
    public void testPrenotaSingolaAulaNonTrovata() throws Exception {
        preparaAuleEDocenti();

        assertThrows(ElementoNonTrovatoException.class,
                () -> dipartimento.prenotaSingola("Z9", "rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11));
        assertTrue(dipartimento.getPrenotazioni().isEmpty());
    }

    /**
     * @brief UTC19.30 Test Dipartimento – prenotaSingola con conflitto.
     *
     * Stessa aula con orari sovrapposti (UC18).
     *
     * @par Test items
     * class Dipartimento, prenotaSingola, getPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - A1 Rossi il 10/12/2026 9-11; poi A1 Bianchi il 10/12/2026 10-12
     * @par Oracle
     * SovrapposizioneException; resta 1 prenotazione
     */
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

    /**
     * @brief UTC19.31 Test Dipartimento – prenotaSingola con salvataggio non riuscito.
     *
     * Se il salvataggio fallisce la prenotazione non resta.
     *
     * @par Test items
     * class Dipartimento, prenotaSingola, getPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - l'archivio è impostato per far fallire il salvataggio
     * - prenotaSingola("A1", ...)
     * @par Oracle
     * ArchivioException; nessuna prenotazione in memoria
     */
    @Test
    public void testPrenotaSingolaSalvataggioFallito() throws Exception {
        preparaAuleEDocenti();
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class,
                () -> dipartimento.prenotaSingola("A1", "rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11));
        assertTrue(dipartimento.getPrenotazioni().isEmpty());
    }

    /**
     * @brief UTC19.32 Test Dipartimento – prenotaRicorrente.
     *
     * Ricorrente di 4 settimane, tutte della stessa serie (UC13).
     *
     * @par Test items
     * class Dipartimento, prenotaRicorrente, getPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - prenotaRicorrente("A1", "rossi\@unisa.it", LEZIONE, "Analisi", 10/12/2026, 9:00, 11:00, 31/12/2026)
     * @par Oracle
     * 4 occorrenze settimanali dal 10/12, tutte della stessa serie; 5 salvataggi (4 per aule e docenti, 1 per la serie)
     */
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

    /**
     * @brief UTC19.33 Test Dipartimento – prenotaRicorrente con un conflitto.
     *
     * Se un'occorrenza e' in conflitto non se ne inserisce
     * nessuna (FI3.9).
     *
     * @par Test items
     * class Dipartimento, prenotaSingola, prenotaRicorrente, getPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - esame in A1 il 24/12/2026 10-12; serie in A1 dal 10/12 al 31/12, 9-11
     * @par Oracle
     * SovrapposizioneException; resta solo l'esame
     */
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

    /**
     * @brief UTC19.34 Test Dipartimento – prenotaRicorrente con termine precedente all'inizio.
     *
     * Data di termine precedente alla data iniziale.
     *
     * @par Test items
     * class Dipartimento, prenotaRicorrente, getPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - serie dal 10/12/2026 con termine 09/12/2026
     * @par Oracle
     * DatiNonValidiException; nessuna prenotazione
     */
    @Test
    public void testPrenotaRicorrenteDataTermineNonValida() throws Exception {
        preparaAuleEDocenti();

        assertThrows(DatiNonValidiException.class,
                () -> dipartimento.prenotaRicorrente("A1", "rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11,
                        FUTURO.minusDays(1)));
        assertTrue(dipartimento.getPrenotazioni().isEmpty());
    }

    /**
     * @brief UTC19.35 Test Dipartimento – prenotaRicorrente con salvataggio non riuscito.
     *
     * Se il salvataggio fallisce nessuna occorrenza resta.
     *
     * @par Test items
     * class Dipartimento, prenotaRicorrente, getPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - l'archivio è impostato per far fallire il salvataggio
     * - serie dal 10/12 al 31/12/2026
     * @par Oracle
     * ArchivioException; nessuna prenotazione in memoria
     */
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

    /**
     * @brief UTC19.36 Test Dipartimento – prenotaRicorrente non riuscita non consuma l'identificativo.
     *
     * Se l'inserimento di una serie fallisce, per conflitto o per
     * salvataggio non riuscito, il numero della serie non viene consumato
     * e la serie successiva riceve il numero atteso (NF4.2).
     *
     * @par Test items
     * class Dipartimento, prenotaRicorrente, prenotaSingola; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - atteso = prossimo identificativo salvato
     * - una serie rifiutata per conflitto, una per salvataggio non riuscito, poi una serie valida in B2
     * @par Oracle
     * la serie valida ha identificativo atteso; il prossimo identificativo salvato è atteso + 1
     */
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

    /**
     * @brief UTC19.37 Test Dipartimento – auleLibere.
     *
     * Aule libere per fascia oraria e capienza (UC11).
     *
     * @par Test items
     * class Dipartimento, prenotaSingola, auleLibere; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - A1 occupata il 10/12/2026 9-11
     * - auleLibere(10/12, 10-12, 10), (10/12, 11-12, 10), (10/12, 11-12, 100)
     * @par Oracle
     * solo B2; A1 e B2; solo B2
     */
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

    /**
     * @brief UTC19.38 Test Dipartimento – auleLibere con fascia oraria non valida.
     *
     * Fascia oraria non valida.
     *
     * @par Test items
     * class Dipartimento, auleLibere; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - auleLibere(10/12/2026, 11:00, 9:00, 10)
     * @par Oracle
     * viene sollevata DatiNonValidiException
     */
    @Test
    public void testAuleLibereOrarioNonValido() throws Exception {
        preparaAuleEDocenti();

        assertThrows(DatiNonValidiException.class,
                () -> dipartimento.auleLibere(FUTURO, ORE_11, ORE_9, 10));
    }

    /**
     * @brief UTC19.39 Test Dipartimento – filtraPrenotazioni.
     *
     * Filtro per aula, per docente e senza filtri (UC15).
     *
     * @par Test items
     * class Dipartimento, prenotaSingola, filtraPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - A1 Rossi e B2 Bianchi il 10/12/2026 9-11
     * - filtra per ("A1", null), (null, "bianchi\@unisa.it"), ("A1", "bianchi\@unisa.it"), (null, null)
     * @par Oracle
     * 1, 1, 0 e 2 prenotazioni
     */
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

    /**
     * @brief UTC19.40 Test Dipartimento – cancellaPrenotazione su un'occorrenza.
     *
     * Cancellare un'occorrenza lascia le altre (UC16, FI3.15).
     *
     * @par Test items
     * class Dipartimento, prenotaRicorrente, cancellaPrenotazione, getPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - serie di 4 occorrenze dal 10/12/2026; cancellaPrenotazione(2a occorrenza)
     * @par Oracle
     * restano 3 prenotazioni, senza la 2a occorrenza
     */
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

    /**
     * @brief UTC19.41 Test Dipartimento – cancellaPrenotazione con salvataggio non riuscito.
     *
     * Se il salvataggio fallisce la prenotazione cancellata torna.
     *
     * @par Test items
     * class Dipartimento, prenotaSingola, cancellaPrenotazione, getPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - una prenotazione
     * - l'archivio è impostato per far fallire il salvataggio
     * - cancellaPrenotazione(p)
     * @par Oracle
     * ArchivioException; la prenotazione c'è ancora
     */
    @Test
    public void testCancellaPrenotazioneSalvataggioFallito() throws Exception {
        preparaAuleEDocenti();
        Prenotazione p = dipartimento.prenotaSingola("A1", "rossi@unisa.it",
                TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11);
        archivio.setSalvataggioFallisce(true);

        assertThrows(ArchivioException.class, () -> dipartimento.cancellaPrenotazione(p));
        assertEquals(1, dipartimento.getPrenotazioni().size());
    }

    /**
     * @brief UTC19.42 Test Dipartimento – cancellaOccorrenzeDa.
     *
     * Cancellazione dalla terza occorrenza in poi (UC17).
     *
     * @par Test items
     * class Dipartimento, prenotaRicorrente, contaOccorrenzeDa, cancellaOccorrenzeDa, getPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - serie di 4 occorrenze dal 10/12/2026; conta e cancella dalla 3a occorrenza
     * @par Oracle
     * contaOccorrenzeDa == 2 e cancellaOccorrenzeDa == 2; restano la 1a e la 2a
     */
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

    /**
     * @brief UTC19.43 Test Dipartimento – cancellaOccorrenzeDa con salvataggio non riuscito.
     *
     * Se il salvataggio fallisce tutte le occorrenze tornano.
     *
     * @par Test items
     * class Dipartimento, cancellaOccorrenzeDa, getPrenotazioni; class ArchivioInMemoria (test stub)
     * @par Input
     * - dipartimento vuoto con ArchivioInMemoria e orologio fermo al 01/12/2026 10:00 (setUp)
     * - aule A1 (50 posti) e B2 (120 posti), docenti rossi\@unisa.it e bianchi\@unisa.it (preparaAuleEDocenti)
     * - serie di 4 occorrenze
     * - l'archivio è impostato per far fallire il salvataggio
     * - cancellaOccorrenzeDa(2a occorrenza)
     * @par Oracle
     * ArchivioException; restano tutte e 4
     */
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