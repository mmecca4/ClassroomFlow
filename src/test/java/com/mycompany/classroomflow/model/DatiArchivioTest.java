package com.mycompany.classroomflow.model;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unita' della classe DatiArchivio.
 *
 * Casi di test UTC17.1–UTC17.2, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Dario Zinno
 */
public class DatiArchivioTest {

    /**
     * @brief UTC17.1 Test DatiArchivio – costruttore.
     *
     * Un DatiArchivio appena creato rappresenta un archivio vuoto
     * (invariante: gli elenchi non sono null).
     *
     * @par Test items
     * class DatiArchivio, costruttore, aule, docenti, prenotazioni
     * @par Input
     * DatiArchivio dati = new DatiArchivio();
     * @par Oracle
     * aule, docenti e prenotazioni non sono null e sono vuoti
     */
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

    /**
     * @brief UTC17.2 Test DatiArchivio – serializzazione.
     *
     * DatiArchivio si puo' serializzare e rileggere senza perdere
     * il contatore delle serie (ED4).
     *
     * @par Test items
     * class DatiArchivio (Serializable), prossimoIdSerie
     * @par Input
     * DatiArchivio con prossimoIdSerie = 7, scritto in memoria e poi riletto
     * @par Oracle
     * prossimoIdSerie letto == 7; aule, docenti e prenotazioni vuoti
     */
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