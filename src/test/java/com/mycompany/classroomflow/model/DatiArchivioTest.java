package com.mycompany.classroomflow.model;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unita' della classe DatiArchivio.
 */
public class DatiArchivioTest {

    /** UTC6.1: un DatiArchivio appena creato rappresenta un archivio vuoto
     *  (invariante: gli elenchi non sono null). */
    @Test
    public void testCostruttore() {
        DatiArchivio dati = new DatiArchivio();

        assertNotNull(dati.aule);
        assertNotNull(dati.docenti);
        assertNotNull(dati.prenotazioni);
        assertTrue(dati.aule.isEmpty());
        assertTrue(dati.docenti.isEmpty());
        assertTrue(dati.prenotazioni.isEmpty());
    }

    /** UTC6.2: DatiArchivio si puo' serializzare e rileggere senza perdere
     *  il contatore delle serie (ED4). */
    @Test
    public void testSerializzazione() throws Exception {
        DatiArchivio dati = new DatiArchivio();
        dati.prossimoIdSerie = 7;

        ByteArrayOutputStream memoria = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(memoria)) {
            out.writeObject(dati);
        }
        DatiArchivio letti;
        try (ObjectInputStream in = new ObjectInputStream(
                new ByteArrayInputStream(memoria.toByteArray()))) {
            letti = (DatiArchivio) in.readObject();
        }

        assertEquals(7, letti.prossimoIdSerie);
        assertTrue(letti.aule.isEmpty());
        assertTrue(letti.docenti.isEmpty());
        assertTrue(letti.prenotazioni.isEmpty());
    }
}