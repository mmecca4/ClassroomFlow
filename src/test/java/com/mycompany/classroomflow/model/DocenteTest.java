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
public class DocenteTest {
    private Docente docente;

    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    }

    @Test
    public void testCostruttore() {
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
    }

    @Test
    public void testCostruttoreRimuoveSpaziEsterni() throws DatiNonValidiException {
        Docente d = new Docente("  a.b@unisa.it ", " Anna ", " Bianchi ");
        assertEquals("a.b@unisa.it", d.getEmail());
        assertEquals("Anna", d.getNome());
        assertEquals("Bianchi", d.getCognome());
    }

    @Test
    public void testEmailNonValida() {
        String[] errate = {"mario.rossi", "@unisa.it", "mario@", "a@b@c", "a b@unisa.it", "  ", ""};
        for (String email : errate) {
            DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                    () -> new Docente(email, "Mario", "Rossi"), "email: " + email);
            assertTrue(e.getMessage().contains("email"));
        }
        assertThrows(DatiNonValidiException.class, () -> new Docente(null, "Mario", "Rossi"));
    }

    @Test
    public void testNomeECognomeVuoti() {
        assertThrows(DatiNonValidiException.class, () -> new Docente("a@b.it", "", "Rossi"));
        assertThrows(DatiNonValidiException.class, () -> new Docente("a@b.it", "Mario", "   "));
        assertThrows(DatiNonValidiException.class, () -> new Docente("a@b.it", null, "Rossi"));
    }

    @Test
    public void testModifica() throws DatiNonValidiException {
        docente.modifica("Marco", "Verdi");
        assertEquals("Marco", docente.getNome());
        assertEquals("Verdi", docente.getCognome());
        assertEquals("mario.rossi@unisa.it", docente.getEmail());   // l'email non cambia (FI2.4)
    }

    @Test
    public void testModificaNonValidaNonCambiaNulla() {
        assertThrows(DatiNonValidiException.class, () -> docente.modifica("", "Verdi"));
        assertThrows(DatiNonValidiException.class, () -> docente.modifica("Marco", " "));
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
    }

    @Test
    public void testEqualsIgnoraMaiuscoleMinuscole() throws DatiNonValidiException {
        Docente stessaEmail = new Docente("MARIO.ROSSI@UNISA.IT", "Altro", "Nome");
        assertEquals(docente, stessaEmail);
        assertEquals(docente.hashCode(), stessaEmail.hashCode());
    }

    @Test
    public void testEqualsCasiNegativi() throws DatiNonValidiException {
        Docente altraEmail = new Docente("mario.rossi@altro.it", "Mario", "Rossi");
        assertNotEquals(docente, altraEmail);
        assertNotEquals(docente, null);
        assertNotEquals(docente, "mario.rossi@unisa.it");
        assertEquals(docente, docente);
    }

    @Test
    public void testCompareToPerCognomeNomeEmail() throws DatiNonValidiException {
        Docente bianchi = new Docente("l.bianchi@unisa.it", "Luca", "Bianchi");
        Docente rossiAnna = new Docente("a.rossi@unisa.it", "Anna", "Rossi");
        Docente rossiOmonimoA = new Docente("m.rossi@a.it", "Mario", "Rossi");
        Docente rossiOmonimoB = new Docente("m.rossi@b.it", "Mario", "Rossi");
        assertTrue(bianchi.compareTo(docente) < 0);              // cognome
        assertTrue(docente.compareTo(bianchi) > 0);
        assertTrue(rossiAnna.compareTo(docente) < 0);            // stesso cognome: nome
        assertTrue(rossiOmonimoA.compareTo(rossiOmonimoB) < 0);  // stesso nome: email
    }

    @Test
    public void testCompareToIgnoraMaiuscoleEUgualeAEquals() throws DatiNonValidiException {
        Docente maiuscolo = new Docente("MARIO.ROSSI@UNISA.IT", "MARIO", "ROSSI");
        assertEquals(0, docente.compareTo(maiuscolo));
        assertEquals(docente, maiuscolo);
    }

    @Test
    public void testToString() {
        String s = docente.toString();
        assertTrue(s.contains("Rossi"));
        assertTrue(s.contains("Mario"));
        assertTrue(s.contains("mario.rossi@unisa.it"));
    }

    @Test
    public void testSerializzazione() throws IOException, ClassNotFoundException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(out)) {
            oos.writeObject(docente);
        }
        try (ObjectInputStream ois =
                new ObjectInputStream(new ByteArrayInputStream(out.toByteArray()))) {
            Docente letto = (Docente) ois.readObject();
            assertEquals(docente, letto);
            assertEquals("Mario", letto.getNome());
            assertEquals("Rossi", letto.getCognome());
        }
    }
}
