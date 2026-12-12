/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unità della classe Aula.
 *
 * Verifica validazione dei dati, modifica, equals/hashCode, toString e
 * serializzazione, con attenzione ai casi limite di ED2.
 */
public class AulaTest {

    private Aula aula;

    /**
     * Crea l'aula usata dai test.
     */
    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        aula = new Aula("F1", "Aula Magna", "Edificio F", 0, 100);
    }

    /**
     * Il costruttore memorizza tutti i dati e i getter li restituiscono.
     */
    @Test
    public void testCostruttore() {
        assertEquals("F1", aula.getCodice());
        assertEquals("Aula Magna", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals(0, aula.getPiano());
        assertEquals(100, aula.getCapienza());
    }

    /**
     * Un piano interrato e una capienza pari a 1 sono valori ammessi.
     */
    @Test
    public void testValoriLimiteAmmessi() throws DatiNonValidiException {
        Aula interrata = new Aula("S1", "Archivio", "Edificio A", -2, 1);
        assertEquals(-2, interrata.getPiano());
        assertEquals(1, interrata.getCapienza());
    }

    /**
     * Il costruttore elimina gli spazi iniziali e finali dei campi testuali.
     */
    @Test
    public void testCostruttoreRimuoveSpaziEsterni() throws DatiNonValidiException {
        Aula a = new Aula("  F2 ", " Aula 2 ", " Edificio F ", 1, 30);
        assertEquals("F2", a.getCodice());
        assertEquals("Aula 2", a.getNome());
        assertEquals("Edificio F", a.getEdificio());
    }

    /**
     * Una capienza uguale a 0 o negativa viene rifiutata (ED2.5).
     */
    @Test
    public void testCapienzaNonValida() {
        DatiNonValidiException e0 = assertThrows(DatiNonValidiException.class,
                () -> new Aula("F3", "Aula 3", "Edificio F", 0, 0));
        assertTrue(e0.getMessage().contains("capienza"));
        assertThrows(DatiNonValidiException.class,
                () -> new Aula("F3", "Aula 3", "Edificio F", 0, -5));
    }

    /**
     * Codice, nome ed edificio null, vuoti o composti solo da spazi vengono
     * rifiutati con un messaggio che indica il campo errato.
     */
    @Test
    public void testCampiVuotiONulli() {
        DatiNonValidiException eCodiceVuoto = assertThrows(DatiNonValidiException.class,
                () -> new Aula("", "Aula", "Edificio", 0, 10));
        assertTrue(eCodiceVuoto.getMessage().contains("codice"));
        DatiNonValidiException eCodiceNull = assertThrows(DatiNonValidiException.class,
                () -> new Aula(null, "Aula", "Edificio", 0, 10));
        assertTrue(eCodiceNull.getMessage().contains("codice"));
        DatiNonValidiException eCodiceSpazi = assertThrows(DatiNonValidiException.class,
                () -> new Aula("   ", "Aula", "Edificio", 0, 10));
        assertTrue(eCodiceSpazi.getMessage().contains("codice"));

        DatiNonValidiException eNomeVuoto = assertThrows(DatiNonValidiException.class,
                () -> new Aula("F4", "   ", "Edificio", 0, 10));
        assertTrue(eNomeVuoto.getMessage().contains("nome"));
        DatiNonValidiException eNomeNull = assertThrows(DatiNonValidiException.class,
                () -> new Aula("F4", null, "Edificio", 0, 10));
        assertTrue(eNomeNull.getMessage().contains("nome"));

        DatiNonValidiException eEdificioNullo = assertThrows(DatiNonValidiException.class,
                () -> new Aula("F4", "Aula", null, 0, 10));
        assertTrue(eEdificioNullo.getMessage().contains("edificio"));
    }

    /**
     * La modifica aggiorna i dati e lascia invariato il codice (FI1.4).
     */
    @Test
    public void testModifica() throws DatiNonValidiException {
        aula.modifica("Aula Nuova", "Edificio G", -1, 60);
        assertEquals("Aula Nuova", aula.getNome());
        assertEquals("Edificio G", aula.getEdificio());
        assertEquals(-1, aula.getPiano());
        assertEquals(60, aula.getCapienza());
        assertEquals("F1", aula.getCodice());      // il codice non cambia (FI1.4)
    }

    /**
     * La modifica elimina gli spazi iniziali e finali dei campi testuali.
     */
    @Test
    public void testModificaRimuoveSpaziEsterni() throws DatiNonValidiException {
        aula.modifica("  Aula Nuova  ", "  Edificio G  ", -1, 60);
        assertEquals("Aula Nuova", aula.getNome());
        assertEquals("Edificio G", aula.getEdificio());
        assertEquals("F1", aula.getCodice());
    }

    /**
     * Una modifica non valida non altera alcun dato dell'aula.
     */
    @Test
    public void testModificaNonValidaNonCambiaNulla() {
        assertThrows(DatiNonValidiException.class,
                () -> aula.modifica("Nome", "Edificio X", 3, 0));
        assertThrows(DatiNonValidiException.class,
                () -> aula.modifica("", "Edificio X", 3, 10));
        assertThrows(DatiNonValidiException.class,
                () -> aula.modifica("   ", "Edificio X", 3, 10));
        assertThrows(DatiNonValidiException.class,
                () -> aula.modifica(null, "Edificio X", 3, 10));
        assertThrows(DatiNonValidiException.class,
                () -> aula.modifica("Nome", null, 3, 10));
        assertEquals("Aula Magna", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals(0, aula.getPiano());
        assertEquals(100, aula.getCapienza());
        assertEquals("F1", aula.getCodice());
    }

    /**
     * equals confronta il codice senza distinguere maiuscole e minuscole e
     * hashCode resta coerente.
     */
    @Test
    public void testEqualsIgnoraMaiuscoleMinuscole() throws DatiNonValidiException {
        Aula stessoCodice = new Aula("f1", "Altro nome", "Altro edificio", 5, 10);
        assertEquals(aula, stessoCodice);
        assertEquals(aula.hashCode(), stessoCodice.hashCode());
    }

    /**
     * equals restituisce false per codice diverso, null o tipo diverso.
     */
    @Test
    public void testEqualsCasiNegativi() throws DatiNonValidiException {
        Aula altroCodice = new Aula("F2", "Aula Magna", "Edificio F", 0, 100);
        assertNotEquals(aula, altroCodice);
        assertNotEquals(aula, null);
        assertNotEquals(aula, "F1");
        assertEquals(aula, aula);
    }

    /**
     * toString contiene codice, nome ed edificio.
     */
    @Test
    public void testToString() {
        String s = aula.toString();
        assertTrue(s.contains("F1"));
        assertTrue(s.contains("Aula Magna"));
        assertTrue(s.contains("Edificio F"));
    }

    /**
     * Il round-trip di serializzazione conserva i dati dell'aula.
     */
    @Test
    public void testSerializzazione() throws IOException, ClassNotFoundException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(out)) {
            oos.writeObject(aula);
        }
        try (ObjectInputStream ois =
                new ObjectInputStream(new ByteArrayInputStream(out.toByteArray()))) {
            Aula letta = (Aula) ois.readObject();
            assertEquals(aula, letta);
            assertEquals(aula.getNome(), letta.getNome());
            assertEquals(aula.getCapienza(), letta.getCapienza());
        }
    }
}