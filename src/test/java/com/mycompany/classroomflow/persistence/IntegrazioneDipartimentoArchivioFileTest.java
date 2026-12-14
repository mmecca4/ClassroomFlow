package com.mycompany.classroomflow.persistence;

import com.mycompany.classroomflow.model.Dipartimento;
import com.mycompany.classroomflow.model.Prenotazione;
import com.mycompany.classroomflow.model.TipoAttivita;
import com.mycompany.classroomflow.model.eccezioni.ArchivioException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di integrazione tra Dipartimento e ArchivioFile.
 *
 * A differenza di DipartimentoTest, qui Dipartimento salva su un file vero
 * (in una cartella temporanea): si verifica che le due classi, insieme,
 * conservino i dati tra un avvio e l'altro dell'applicazione (FI4, NF4, NF5).
 *
 * Casi di test ITC1.1–ITC1.6, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Dario Zinno
 */
public class IntegrazioneDipartimentoArchivioFileTest {

    private static final LocalDate FUTURO = LocalDate.of(2026, 12, 10);
    private static final LocalDate PASSATO = LocalDate.of(2026, 11, 20);
    private static final LocalTime ORE_9 = LocalTime.of(9, 0);
    private static final LocalTime ORE_11 = LocalTime.of(11, 0);

    private Path cartella;
    private Path file;
    private Clock orologio;

    /**
     * @brief Fixture: cartella temporanea vuota e orologio fisso all'1
     *        dicembre 2026 alle 10:00.
     */
    @BeforeEach
    public void setUp() throws IOException {
        cartella = Files.createTempDirectory("classroomflow-integrazione");
        file = cartella.resolve("classroomflow.dat");
        orologio = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC);
    }

    /**
     * @brief Cancella la cartella temporanea e i file che contiene.
     */
    @AfterEach
    public void tearDown() {
        cancella(cartella.toFile());
    }

    /**
     * @brief Cancella un file o una cartella con tutto il suo contenuto.
     * @param[in] f il file o la cartella da cancellare
     */
    private void cancella(File f) {
        File[] contenuto = f.listFiles();
        if (contenuto != null) {
            for (File figlio : contenuto) {
                cancella(figlio);
            }
        }
        f.delete();
    }

    /**
     * @brief Simula un avvio dell'applicazione, come fa App.start.
     * @return il dipartimento caricato dal file
     */
    private Dipartimento avvia() throws ArchivioException {
        return Dipartimento.carica(new ArchivioFile(file), orologio);
    }

    /**
     * @brief ITC1.1 Test Dipartimento e ArchivioFile – primo avvio senza file.
     *
     * Primo avvio senza file: dipartimento vuoto e nessun file
     * creato finche' non si modifica qualcosa (FI4.2).
     *
     * @par Test items
     * class Dipartimento, carica; class ArchivioFile, carica, salva; Dipartimento, getAule, aggiungiAula
     * @par Input
     * - orologio fermo al 01/12/2026 10:00; ogni avvia() crea un Dipartimento da classroomflow.dat in una cartella temporanea
     * - avvia(); poi aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50)
     * @par Oracle
     * dopo l'avvio nessuna aula e nessun file; dopo l'aggiunta il file esiste
     */
    @Test
    public void testPrimoAvvio() throws Exception {
        Dipartimento dipartimento = avvia();

        assertTrue(dipartimento.getAule().isEmpty());
        assertFalse(Files.exists(file));

        dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);
        assertTrue(Files.exists(file));
    }

    /**
     * @brief ITC1.2 Test Dipartimento e ArchivioFile – dati conservati al riavvio.
     *
     * I dati inseriti si ritrovano al riavvio (FI4.1, FI4.3).
     *
     * @par Test items
     * class Dipartimento, carica; class ArchivioFile, carica, salva; Dipartimento, aggiungiAula, aggiungiDocente, prenotaRicorrente
     * @par Input
     * - orologio fermo al 01/12/2026 10:00; ogni avvia() crea un Dipartimento da classroomflow.dat in una cartella temporanea
     * - primo avvio: aula A1, docente rossi\@unisa.it, serie "Analisi" dal 10/12/2026 per 3 settimane
     * - secondo avvio
     * @par Oracle
     * 1 aula "Aula Magna", 1 docente, 3 prenotazioni della stessa serie, con lo stesso identificativo di prima
     */
    @Test
    public void testDatiConservatiAlRiavvio() throws Exception {
        Dipartimento primo = avvia();
        primo.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);
        primo.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi");
        List<Prenotazione> serie = primo.prenotaRicorrente("A1", "rossi@unisa.it",
                TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11, FUTURO.plusWeeks(2));

        Dipartimento secondo = avvia();

        assertEquals(1, secondo.getAule().size());
        assertEquals("Aula Magna", secondo.getAule().get(0).getNome());
        assertEquals(1, secondo.getDocentiOrdinati().size());
        assertEquals(3, secondo.getPrenotazioni().size());
        // Le occorrenze ricaricate appartengono ancora alla stessa serie.
        List<Prenotazione> ricaricate = secondo.getPrenotazioni();
        assertSame(ricaricate.get(0).getSerie(), ricaricate.get(2).getSerie());
        assertEquals(serie.get(0).getSerie().getId(), ricaricate.get(0).getSerie().getId());
    }

    /**
     * @brief ITC1.3 Test Dipartimento e ArchivioFile – contatore delle serie conservato al riavvio.
     *
     * Dopo il riavvio una nuova serie non riusa l'identificativo
     * di una serie gia' salvata.
     *
     * @par Test items
     * class Dipartimento, carica; class ArchivioFile, carica, salva; Dipartimento, prenotaRicorrente
     * @par Input
     * - orologio fermo al 01/12/2026 10:00; ogni avvia() crea un Dipartimento da classroomflow.dat in una cartella temporanea
     * - primo avvio: serie "Analisi" del 10/12/2026
     * - secondo avvio: serie "Fisica" dell'11/12/2026
     * @par Oracle
     * le due serie hanno identificativi diversi
     */
    @Test
    public void testContatoreSerieConservatoAlRiavvio() throws Exception {
        Dipartimento primo = avvia();
        primo.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);
        primo.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi");
        List<Prenotazione> prima = primo.prenotaRicorrente("A1", "rossi@unisa.it",
                TipoAttivita.LEZIONE, "Analisi", FUTURO, ORE_9, ORE_11, FUTURO);

        Dipartimento secondo = avvia();
        List<Prenotazione> dopo = secondo.prenotaRicorrente("A1", "rossi@unisa.it",
                TipoAttivita.ESAME, "Fisica", FUTURO.plusDays(1), ORE_9, ORE_11,
                FUTURO.plusDays(1));

        assertNotEquals(prima.get(0).getSerie().getId(), dopo.get(0).getSerie().getId());
    }

    /**
     * @brief ITC1.4 Test Dipartimento e ArchivioFile – eliminazioni conservate al riavvio.
     *
     * Le eliminazioni e le cancellazioni restano anche al riavvio;
     * le prenotazioni passate di un'aula eliminata restano (FI1.7).
     *
     * @par Test items
     * class Dipartimento, carica; class ArchivioFile, carica, salva; Dipartimento, prenotaSingola, eliminaAula
     * @par Input
     * - orologio fermo al 01/12/2026 10:00; ogni avvia() crea un Dipartimento da classroomflow.dat in una cartella temporanea
     * - primo avvio: aula A1, prenotazione passata del 20/11/2026, poi eliminaAula("A1")
     * - secondo avvio
     * @par Oracle
     * nessuna aula; resta 1 prenotazione, ancora riferita all'aula A1
     */
    @Test
    public void testEliminazioniConservateAlRiavvio() throws Exception {
        Dipartimento primo = avvia();
        primo.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);
        primo.aggiungiDocente("rossi@unisa.it", "Mario", "Rossi");
        primo.prenotaSingola("A1", "rossi@unisa.it", TipoAttivita.LEZIONE,
                "Analisi", PASSATO, ORE_9, ORE_11);
        primo.eliminaAula("A1");

        Dipartimento secondo = avvia();

        assertTrue(secondo.getAule().isEmpty());
        assertEquals(1, secondo.getPrenotazioni().size());
        assertEquals("A1", secondo.getPrenotazioni().get(0).getAula().getCodice());
    }

    /**
     * @brief ITC1.5 Test Dipartimento e ArchivioFile – avvio con archivio danneggiato.
     *
     * Archivio danneggiato all'avvio: carica fallisce e il file non
     * viene modificato (UC0, NF5).
     *
     * @par Test items
     * class Dipartimento, carica; class ArchivioFile, carica
     * @par Input
     * - orologio fermo al 01/12/2026 10:00; ogni avvia() crea un Dipartimento da classroomflow.dat in una cartella temporanea
     * - il file contiene il testo "archivio rovinato"; avvia()
     * @par Oracle
     * viene sollevata ArchivioException e il file non è modificato
     */
    @Test
    public void testAvvioConArchivioDanneggiato() throws IOException {
        byte[] contenuto = "archivio rovinato".getBytes();
        Files.write(file, contenuto);

        assertThrows(ArchivioException.class, () -> avvia());
        assertTrue(Arrays.equals(contenuto, Files.readAllBytes(file)));
    }

    /**
     * @brief ITC1.6 Test Dipartimento e ArchivioFile – salvataggio non riuscito sul file.
     *
     * Se il salvataggio sul file fallisce, la modifica viene
     * annullata in memoria e il file resta quello precedente (NF4.2).
     *
     * @par Test items
     * class Dipartimento, carica; class ArchivioFile, salva; Dipartimento, aggiungiAula, getAule
     * @par Input
     * - orologio fermo al 01/12/2026 10:00; ogni avvia() crea un Dipartimento da classroomflow.dat in una cartella temporanea
     * - aggiungiAula("A1", ...); una cartella classroomflow.dat.tmp impedisce di salvare; aggiungiAula("B2", ...)
     * @par Oracle
     * la seconda aggiunta solleva ArchivioException; il dipartimento e il file riavviato hanno 1 sola aula
     */
    @Test
    public void testSalvataggioFallitoSulFile() throws Exception {
        Dipartimento dipartimento = avvia();
        dipartimento.aggiungiAula("A1", "Aula Magna", "Edificio E", 0, 50);
        // Una cartella con il nome del file temporaneo impedisce di salvare.
        Files.createDirectory(cartella.resolve("classroomflow.dat.tmp"));

        assertThrows(ArchivioException.class,
                () -> dipartimento.aggiungiAula("B2", "Laboratorio", "Edificio F", 1, 120));
        assertEquals(1, dipartimento.getAule().size());
        assertEquals(1, avvia().getAule().size());
    }
}