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
 *
 * @author mich
 */
public class AulaTest {
    private Aula aula;

    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        aula = new Aula("F1", "Aula Magna", "Edificio F", 0, 100);
    }

    @Test
    public void testCostruttore() {
        assertEquals("F1", aula.getCodice());
        assertEquals("Aula Magna", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals(0, aula.getPiano());
        assertEquals(100, aula.getCapienza());
    }

    @Test
    public void testValoriLimiteAmmessi() throws DatiNonValidiException {
        Aula interrata = new Aula("S1", "Archivio", "Edificio A", -2, 1);
        assertEquals(-2, interrata.getPiano());
        assertEquals(1, interrata.getCapienza());
    }

    @Test
    public void testCostruttoreRimuoveSpaziEsterni() throws DatiNonValidiException {
        Aula a = new Aula("  F2 ", " Aula 2 ", " Edificio F ", 1, 30);
        assertEquals("F2", a.getCodice());
        assertEquals("Aula 2", a.getNome());
        assertEquals("Edificio F", a.getEdificio());
    }

    @Test
    public void testCapienzaNonValida() {
        DatiNonValidiException e0 = assertThrows(DatiNonValidiException.class,
                () -> new Aula("F3", "Aula 3", "Edificio F", 0, 0));
        assertTrue(e0.getMessage().contains("capienza"));
        assertThrows(DatiNonValidiException.class,
                () -> new Aula("F3", "Aula 3", "Edificio F", 0, -5));
    }

    @Test
    public void testCampiVuotiONulli() {
        DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                () -> new Aula("", "Aula", "Edificio", 0, 10));
        assertTrue(e.getMessage().contains("codice"));
        assertThrows(DatiNonValidiException.class,
                () -> new Aula("F4", "   ", "Edificio", 0, 10));
        assertThrows(DatiNonValidiException.class,
                () -> new Aula("F4", "Aula", null, 0, 10));
    }

    @Test
    public void testModifica() throws DatiNonValidiException {
        aula.modifica("Aula Nuova", "Edificio G", -1, 60);
        assertEquals("Aula Nuova", aula.getNome());
        assertEquals("Edificio G", aula.getEdificio());
        assertEquals(-1, aula.getPiano());
        assertEquals(60, aula.getCapienza());
        assertEquals("F1", aula.getCodice());      // il codice non cambia (FI1.4)
    }

    @Test
    public void testModificaNonValidaNonCambiaNulla() {
        assertThrows(DatiNonValidiException.class,
                () -> aula.modifica("Nome", "Edificio X", 3, 0));
        assertThrows(DatiNonValidiException.class,
                () -> aula.modifica("", "Edificio X", 3, 10));
        assertEquals("Aula Magna", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals(0, aula.getPiano());
        assertEquals(100, aula.getCapienza());
    }

    @Test
    public void testEqualsIgnoraMaiuscoleMinuscole() throws DatiNonValidiException {
        Aula stessoCodice = new Aula("f1", "Altro nome", "Altro edificio", 5, 10);
        assertEquals(aula, stessoCodice);
        assertEquals(aula.hashCode(), stessoCodice.hashCode());
    }

    @Test
    public void testEqualsCasiNegativi() throws DatiNonValidiException {
        Aula altroCodice = new Aula("F2", "Aula Magna", "Edificio F", 0, 100);
        assertNotEquals(aula, altroCodice);
        assertNotEquals(aula, null);
        assertNotEquals(aula, "F1");
        assertEquals(aula, aula);
    }

    @Test
    public void testToString() {
        String s = aula.toString();
        assertTrue(s.contains("F1"));
        assertTrue(s.contains("Aula Magna"));
        assertTrue(s.contains("Edificio F"));
    }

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
