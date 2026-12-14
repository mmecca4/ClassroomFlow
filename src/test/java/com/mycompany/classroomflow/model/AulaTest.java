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
 *
 * Casi di test UTC3.1–UTC3.12, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Michele Manganiello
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
     * @brief UTC3.1 Test Aula – costruttore.
     *
     * Il costruttore memorizza tutti i dati e i getter li restituiscono.
     *
     * @par Test items
     * class Aula, costruttore, getCodice, getNome, getEdificio, getPiano, getCapienza
     * @par Input
     * Aula aula = new Aula("F1", "Aula Magna", "Edificio F", 0, 100);
     * @par Oracle
     * i getter restituiscono "F1", "Aula Magna", "Edificio F", 0 e 100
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
     * @brief UTC3.2 Test Aula – costruttore con piano negativo e capienza 1.
     *
     * Un piano interrato e una capienza pari a 1 sono valori ammessi.
     *
     * @par Test items
     * class Aula, costruttore, getPiano, getCapienza
     * @par Input
     * new Aula("S1", "Archivio", "Edificio A", -2, 1)
     * @par Oracle
     * nessuna eccezione; getPiano() == -2 e getCapienza() == 1
     */
    @Test
    public void testValoriLimiteAmmessi() throws DatiNonValidiException {
        Aula interrata = new Aula("S1", "Archivio", "Edificio A", -2, 1);
        assertEquals(-2, interrata.getPiano());
        assertEquals(1, interrata.getCapienza());
    }

    /**
     * @brief UTC3.3 Test Aula – costruttore con spazi esterni.
     *
     * Il costruttore elimina gli spazi iniziali e finali dei campi testuali.
     *
     * @par Test items
     * class Aula, costruttore, getCodice, getNome, getEdificio
     * @par Input
     * new Aula("  F2 ", " Aula 2 ", " Edificio F ", 1, 30)
     * @par Oracle
     * i getter restituiscono "F2", "Aula 2" e "Edificio F", senza spazi
     */
    @Test
    public void testCostruttoreRimuoveSpaziEsterni() throws DatiNonValidiException {
        Aula a = new Aula("  F2 ", " Aula 2 ", " Edificio F ", 1, 30);
        assertEquals("F2", a.getCodice());
        assertEquals("Aula 2", a.getNome());
        assertEquals("Edificio F", a.getEdificio());
    }

    /**
     * @brief UTC3.4 Test Aula – costruttore con capienza non valida.
     *
     * Una capienza uguale a 0 o negativa viene rifiutata (ED2.5).
     *
     * @par Test items
     * class Aula, costruttore
     * @par Input
     * - capienza 0: new Aula("F3", "Aula 3", "Edificio F", 0, 0)
     * - capienza negativa: new Aula("F3", "Aula 3", "Edificio F", 0, -5)
     * @par Oracle
     * in entrambi i casi DatiNonValidiException; il messaggio del primo contiene "capienza"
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
     * @brief UTC3.5 Test Aula – costruttore con campi vuoti o null.
     *
     * Codice, nome ed edificio null, vuoti o composti solo da spazi vengono
     * rifiutati con un messaggio che indica il campo errato.
     *
     * @par Test items
     * class Aula, costruttore
     * @par Input
     * codice "", null o "   "; nome "   " o null; edificio null (gli altri dati sono validi)
     * @par Oracle
     * in ogni caso DatiNonValidiException con un messaggio che nomina il campo errato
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
     * @brief UTC3.6 Test Aula – modifica.
     *
     * La modifica aggiorna i dati e lascia invariato il codice (FI1.4).
     *
     * @par Test items
     * class Aula, modifica, getNome, getEdificio, getPiano, getCapienza, getCodice
     * @par Input
     * aula F1 creata in setUp; aula.modifica("Aula Nuova", "Edificio G", -1, 60);
     * @par Oracle
     * i getter restituiscono i nuovi dati; getCodice() resta "F1"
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
     * @brief UTC3.7 Test Aula – modifica con spazi esterni.
     *
     * La modifica elimina gli spazi iniziali e finali dei campi testuali.
     *
     * @par Test items
     * class Aula, modifica, getNome, getEdificio, getCodice
     * @par Input
     * aula.modifica("  Aula Nuova  ", "  Edificio G  ", -1, 60);
     * @par Oracle
     * getNome() == "Aula Nuova", getEdificio() == "Edificio G", getCodice() == "F1"
     */
    @Test
    public void testModificaRimuoveSpaziEsterni() throws DatiNonValidiException {
        aula.modifica("  Aula Nuova  ", "  Edificio G  ", -1, 60);
        assertEquals("Aula Nuova", aula.getNome());
        assertEquals("Edificio G", aula.getEdificio());
        assertEquals("F1", aula.getCodice());
    }

    /**
     * @brief UTC3.8 Test Aula – modifica con dati non validi.
     *
     * Una modifica non valida non altera alcun dato dell'aula.
     *
     * @par Test items
     * class Aula, modifica e getter
     * @par Input
     * modifica con capienza 0, nome "", "   " o null, edificio null
     * @par Oracle
     * ogni chiamata solleva DatiNonValidiException e l'aula conserva tutti i dati iniziali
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
     * @brief UTC3.9 Test Aula – equals e hashCode con codice in minuscolo.
     *
     * Equals confronta il codice senza distinguere maiuscole e minuscole e
     * hashCode resta coerente.
     *
     * @par Test items
     * class Aula, equals, hashCode
     * @par Input
     * aula "F1" e new Aula("f1", "Altro nome", "Altro edificio", 5, 10)
     * @par Oracle
     * le due aule sono uguali e hanno lo stesso hashCode
     */
    @Test
    public void testEqualsIgnoraMaiuscoleMinuscole() throws DatiNonValidiException {
        Aula stessoCodice = new Aula("f1", "Altro nome", "Altro edificio", 5, 10);
        assertEquals(aula, stessoCodice);
        assertEquals(aula.hashCode(), stessoCodice.hashCode());
    }

    /**
     * @brief UTC3.10 Test Aula – equals con oggetti diversi.
     *
     * Equals restituisce false per codice diverso, null o tipo diverso.
     *
     * @par Test items
     * class Aula, equals
     * @par Input
     * aula "F1" confrontata con l'aula "F2", con null, con la stringa "F1" e con se stessa
     * @par Oracle
     * diversa da "F2", da null e dalla stringa; uguale a se stessa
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
     * @brief UTC3.11 Test Aula – toString.
     *
     * ToString contiene codice, nome ed edificio.
     *
     * @par Test items
     * class Aula, toString
     * @par Input
     * aula.toString() sull'aula F1 di setUp
     * @par Oracle
     * il testo contiene "F1", "Aula Magna" e "Edificio F"
     */
    @Test
    public void testToString() {
        String s = aula.toString();
        assertTrue(s.contains("F1"));
        assertTrue(s.contains("Aula Magna"));
        assertTrue(s.contains("Edificio F"));
    }

    /**
     * @brief UTC3.12 Test Aula – serializzazione.
     *
     * Il round-trip di serializzazione conserva i dati dell'aula.
     *
     * @par Test items
     * class Aula (Serializable), ObjectOutputStream, ObjectInputStream
     * @par Input
     * l'aula F1 viene scritta in memoria e poi riletta
     * @par Oracle
     * l'aula letta è uguale all'originale, con lo stesso nome e la stessa capienza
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