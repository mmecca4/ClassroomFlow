package com.mycompany.classroomflow.persistence;

import com.mycompany.classroomflow.model.Aula;
import com.mycompany.classroomflow.model.DatiArchivio;
import com.mycompany.classroomflow.model.Docente;
import com.mycompany.classroomflow.model.Prenotazione;
import com.mycompany.classroomflow.model.TipoAttivita;
import com.mycompany.classroomflow.model.eccezioni.ArchivioException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unita' della classe ArchivioFile.
 *
 * Ogni test lavora in una cartella temporanea creata prima del test e
 * cancellata dopo, cosi' non tocca l'archivio vero dell'applicazione.
 *
 * Casi di test UTC18.1–UTC18.8, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Dario Zinno
 */
public class ArchivioFileTest {

    private Path cartella;
    private Path file;
    private ArchivioFile archivio;

    /**
     * @brief Fixture: cartella temporanea vuota e archivio associato al
     *        file classroomflow.dat al suo interno.
     */
    @BeforeEach
    public void setUp() throws IOException {
        cartella = Files.createTempDirectory("classroomflow-test");
        file = cartella.resolve("classroomflow.dat");
        archivio = new ArchivioFile(file);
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
     * @brief Crea un archivio con un'aula, un docente e una prenotazione.
     * @return i dati creati
     */
    private DatiArchivio creaDati() throws Exception {
        DatiArchivio dati = new DatiArchivio();
        Aula aula = new Aula("A1", "Aula Magna", "Edificio E", 0, 50);
        Docente docente = new Docente("rossi@unisa.it", "Mario", "Rossi");
        dati.aule.add(aula);
        dati.docenti.add(docente);
        dati.prenotazioni.add(new Prenotazione(aula, docente, TipoAttivita.LEZIONE,
                "Analisi", LocalDate.of(2026, 12, 10), LocalTime.of(9, 0),
                LocalTime.of(11, 0), null));
        dati.prossimoIdSerie = 5;
        return dati;
    }

    /**
     * @brief UTC18.1 Test ArchivioFile – carica senza file.
     *
     * Se il file non esiste carica restituisce un archivio vuoto
     * e non crea il file (FI4.2).
     *
     * @par Test items
     * class ArchivioFile, carica
     * @par Input
     * - archivio su classroomflow.dat in una cartella temporanea vuota (setUp)
     * - archivio.carica()
     * @par Oracle
     * aule, docenti e prenotazioni vuoti; il file non viene creato
     */
    @Test
    public void testCaricaFileInesistente() throws ArchivioException {
        DatiArchivio dati = archivio.carica();

        assertNotNull(dati);
        assertTrue(dati.aule.isEmpty());
        assertTrue(dati.docenti.isEmpty());
        assertTrue(dati.prenotazioni.isEmpty());
        assertFalse(Files.exists(file));
    }

    /**
     * @brief UTC18.2 Test ArchivioFile – salva e carica.
     *
     * I dati salvati si rileggono uguali.
     *
     * @par Test items
     * class ArchivioFile, salva, carica
     * @par Input
     * - archivio su classroomflow.dat in una cartella temporanea vuota (setUp)
     * - archivio.salva(dati: aula A1, docente rossi\@unisa.it, prenotazione "Analisi" del 10/12/2026 9-11, prossimoIdSerie = 5)
     * - new ArchivioFile(file).carica()
     * @par Oracle
     * - 1 aula A1, docente rossi\@unisa.it, 1 prenotazione "Analisi", prossimoIdSerie == 5
     * - la prenotazione letta fa riferimento alla stessa aula dell'elenco aule
     */
    @Test
    public void testSalvaECarica() throws Exception {
        archivio.salva(creaDati());

        assertTrue(Files.exists(file));
        DatiArchivio letti = new ArchivioFile(file).carica();
        assertEquals(1, letti.aule.size());
        assertEquals("A1", letti.aule.get(0).getCodice());
        assertEquals("rossi@unisa.it", letti.docenti.get(0).getEmail());
        assertEquals(1, letti.prenotazioni.size());
        assertEquals("Analisi", letti.prenotazioni.get(0).getDenominazione());
        assertEquals(5, letti.prossimoIdSerie);
        // La prenotazione fa riferimento alla stessa aula dell'elenco.
        assertSame(letti.aule.get(0), letti.prenotazioni.get(0).getAula());
    }

    /**
     * @brief UTC18.3 Test ArchivioFile – salva sovrascrive il salvataggio precedente.
     *
     * Un nuovo salvataggio sostituisce il precedente.
     *
     * @par Test items
     * class ArchivioFile, salva, carica
     * @par Input
     * - archivio su classroomflow.dat in una cartella temporanea vuota (setUp)
     * - salva(dati con un'aula), poi salva(new DatiArchivio()), poi carica()
     * @par Oracle
     * aule e prenotazioni lette sono vuote
     */
    @Test
    public void testSalvaSovrascrive() throws Exception {
        archivio.salva(creaDati());

        DatiArchivio vuoto = new DatiArchivio();
        archivio.salva(vuoto);

        DatiArchivio letti = archivio.carica();
        assertTrue(letti.aule.isEmpty());
        assertTrue(letti.prenotazioni.isEmpty());
    }

    /**
     * @brief UTC18.4 Test ArchivioFile – salva non lascia il file temporaneo.
     *
     * Dopo il salvataggio non resta il file temporaneo.
     *
     * @par Test items
     * class ArchivioFile, salva
     * @par Input
     * - archivio su classroomflow.dat in una cartella temporanea vuota (setUp)
     * - archivio.salva(dati: aula A1, docente rossi\@unisa.it, prenotazione "Analisi" del 10/12/2026 9-11, prossimoIdSerie = 5)
     * @par Oracle
     * il file classroomflow.dat.tmp non esiste
     */
    @Test
    public void testSalvaNonLasciaFileTemporaneo() throws Exception {
        archivio.salva(creaDati());

        assertFalse(Files.exists(cartella.resolve("classroomflow.dat.tmp")));
    }

    /**
     * @brief UTC18.5 Test ArchivioFile – carica con file danneggiato.
     *
     * File danneggiato, carica solleva l'eccezione e non modifica
     * il file (NF5).
     *
     * @par Test items
     * class ArchivioFile, carica
     * @par Input
     * - archivio su classroomflow.dat in una cartella temporanea vuota (setUp)
     * - il file contiene il testo "questo non e' un archivio"; archivio.carica()
     * @par Oracle
     * viene sollevata ArchivioException e il file non è modificato
     */
    @Test
    public void testCaricaFileDanneggiato() throws IOException {
        byte[] contenuto = "questo non e' un archivio".getBytes();
        Files.write(file, contenuto);

        assertThrows(ArchivioException.class, () -> archivio.carica());
        assertTrue(Arrays.equals(contenuto, Files.readAllBytes(file)));
    }

    /**
     * @brief UTC18.6 Test ArchivioFile – carica con file che contiene un altro oggetto.
     *
     * Un file che contiene un altro oggetto non e' un archivio.
     *
     * @par Test items
     * class ArchivioFile, carica
     * @par Input
     * - archivio su classroomflow.dat in una cartella temporanea vuota (setUp)
     * - il file contiene una String serializzata; archivio.carica()
     * @par Oracle
     * viene sollevata ArchivioException
     */
    @Test
    public void testCaricaFileConAltroOggetto() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(file.toFile()))) {
            out.writeObject("una stringa");
        }

        assertThrows(ArchivioException.class, () -> archivio.carica());
    }

    /**
     * @brief UTC18.7 Test ArchivioFile – salva non riuscito.
     *
     * Se il salvataggio fallisce il file resta quello precedente
     * (NF4.2).
     *
     * @par Test items
     * class ArchivioFile, salva, carica
     * @par Input
     * - archivio su classroomflow.dat in una cartella temporanea vuota (setUp)
     * - salva(dati); una cartella classroomflow.dat.tmp impedisce la scrittura; salva(new DatiArchivio())
     * @par Oracle
     * il secondo salva solleva ArchivioException; carica() restituisce ancora 1 aula e prossimoIdSerie == 5
     */
    @Test
    public void testSalvaFallitoNonModificaArchivio() throws Exception {
        archivio.salva(creaDati());
        // Una cartella con il nome del file temporaneo impedisce di scriverlo.
        Files.createDirectory(cartella.resolve("classroomflow.dat.tmp"));

        assertThrows(ArchivioException.class, () -> archivio.salva(new DatiArchivio()));
        DatiArchivio letti = archivio.carica();
        assertEquals(1, letti.aule.size());
        assertEquals(5, letti.prossimoIdSerie);
    }

    /**
     * @brief UTC18.8 Test ArchivioFile – salva in una cartella inesistente.
     *
     * Salvataggio in una cartella che non esiste.
     *
     * @par Test items
     * class ArchivioFile, costruttore, salva
     * @par Input
     * new ArchivioFile(cartella/non-esiste/archivio.dat).salva(new DatiArchivio())
     * @par Oracle
     * viene sollevata ArchivioException
     */
    @Test
    public void testSalvaInCartellaInesistente() {
        ArchivioFile inCartellaInesistente =
                new ArchivioFile(cartella.resolve("non-esiste").resolve("archivio.dat"));

        assertThrows(ArchivioException.class,
                () -> inCartellaInesistente.salva(new DatiArchivio()));
    }
}