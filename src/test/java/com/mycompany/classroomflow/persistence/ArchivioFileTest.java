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

    /** UTC5.1: se il file non esiste carica restituisce un archivio vuoto
     *  e non crea il file (FI4.2). */
    @Test
    public void testCaricaFileInesistente() throws ArchivioException {
        DatiArchivio dati = archivio.carica();

        assertNotNull(dati);
        assertTrue(dati.aule.isEmpty());
        assertTrue(dati.docenti.isEmpty());
        assertTrue(dati.prenotazioni.isEmpty());
        assertFalse(Files.exists(file));
    }

    /** UTC5.2: i dati salvati si rileggono uguali. */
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

    /** UTC5.3: un nuovo salvataggio sostituisce il precedente. */
    @Test
    public void testSalvaSovrascrive() throws Exception {
        archivio.salva(creaDati());

        DatiArchivio vuoto = new DatiArchivio();
        archivio.salva(vuoto);

        DatiArchivio letti = archivio.carica();
        assertTrue(letti.aule.isEmpty());
        assertTrue(letti.prenotazioni.isEmpty());
    }

    /** UTC5.4: dopo il salvataggio non resta il file temporaneo. */
    @Test
    public void testSalvaNonLasciaFileTemporaneo() throws Exception {
        archivio.salva(creaDati());

        assertFalse(Files.exists(cartella.resolve("classroomflow.dat.tmp")));
    }

    /** UTC5.5: file danneggiato, carica solleva l'eccezione e non modifica
     *  il file (NF5). */
    @Test
    public void testCaricaFileDanneggiato() throws IOException {
        byte[] contenuto = "questo non e' un archivio".getBytes();
        Files.write(file, contenuto);

        assertThrows(ArchivioException.class, () -> archivio.carica());
        assertTrue(Arrays.equals(contenuto, Files.readAllBytes(file)));
    }

    /** UTC5.6: un file che contiene un altro oggetto non e' un archivio. */
    @Test
    public void testCaricaFileConAltroOggetto() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(file.toFile()))) {
            out.writeObject("una stringa");
        }

        assertThrows(ArchivioException.class, () -> archivio.carica());
    }

    /** UTC5.7: se il salvataggio fallisce il file resta quello precedente
     *  (NF4.2). */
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

    /** UTC5.8: salvataggio in una cartella che non esiste. */
    @Test
    public void testSalvaInCartellaInesistente() {
        ArchivioFile inCartellaInesistente =
                new ArchivioFile(cartella.resolve("non-esiste").resolve("archivio.dat"));

        assertThrows(ArchivioException.class,
                () -> inCartellaInesistente.salva(new DatiArchivio()));
    }
}