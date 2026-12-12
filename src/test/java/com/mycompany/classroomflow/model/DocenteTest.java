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
 * @brief Test di unità della classe Docente.
 *
 * Verifica validazione dei dati, modifica, ordinamento naturale,
 * equals/hashCode, toString e serializzazione, con attenzione a ED1.
 */
public class DocenteTest {

    private Docente docente;

    /**
     * Crea il docente usato dai test.
     */
    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    }

    /**
     * Il costruttore memorizza tutti i dati e i getter li restituiscono.
     */
    @Test
    public void testCostruttore() {
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
    }

    /**
     * Il costruttore elimina gli spazi iniziali e finali dei campi testuali.
     */
    @Test
    public void testCostruttoreRimuoveSpaziEsterni() throws DatiNonValidiException {
        Docente d = new Docente("  a.b@unisa.it ", " Anna ", " Bianchi ");
        assertEquals("a.b@unisa.it", d.getEmail());
        assertEquals("Anna", d.getNome());
        assertEquals("Bianchi", d.getCognome());
    }

    /**
     * ED1.1 richiede il formato nome\@dominio: un dominio senza punto è
     * comunque accettato, perché la specifica non impone un punto.
     */
    @Test
    public void testEmailMinimaleAccettata() throws DatiNonValidiException {
        Docente d = new Docente("a@b", "Anna", "Bianchi");
        assertEquals("a@b", d.getEmail());
    }

    /**
     * Le email che non rispettano il formato nome\@dominio vengono rifiutate.
     */
    @Test
    public void testEmailNonValida() {
        String[] errate = {"mario.rossi", "@unisa.it", "mario@", "a@b@c", "a b@unisa.it", "  ", ""};
        for (String email : errate) {
            DatiNonValidiException e = assertThrows(DatiNonValidiException.class,
                    () -> new Docente(email, "Mario", "Rossi"), "email: " + email);
            assertTrue(e.getMessage().contains("email"));
        }
        DatiNonValidiException eNull = assertThrows(DatiNonValidiException.class,
                () -> new Docente(null, "Mario", "Rossi"));
        assertTrue(eNull.getMessage().contains("email"));
    }

    /**
     * Nome e cognome vuoti, composti solo da spazi o null vengono rifiutati.
     */
    @Test
    public void testNomeECognomeVuoti() {
        DatiNonValidiException eNome = assertThrows(DatiNonValidiException.class,
                () -> new Docente("a@b.it", "", "Rossi"));
        assertTrue(eNome.getMessage().contains("nome"));
        DatiNonValidiException eCognome = assertThrows(DatiNonValidiException.class,
                () -> new Docente("a@b.it", "Mario", "   "));
        assertTrue(eCognome.getMessage().contains("cognome"));
        DatiNonValidiException eNomeNull = assertThrows(DatiNonValidiException.class,
                () -> new Docente("a@b.it", null, "Rossi"));
        assertTrue(eNomeNull.getMessage().contains("nome"));
        DatiNonValidiException eCognomeNull = assertThrows(DatiNonValidiException.class,
                () -> new Docente("a@b.it", "Mario", null));
        assertTrue(eCognomeNull.getMessage().contains("cognome"));
    }

    /**
     * La modifica aggiorna nome e cognome e lascia invariata l'email (FI2.4).
     */
    @Test
    public void testModifica() throws DatiNonValidiException {
        docente.modifica("Marco", "Verdi");
        assertEquals("Marco", docente.getNome());
        assertEquals("Verdi", docente.getCognome());
        assertEquals("mario.rossi@unisa.it", docente.getEmail());   // l'email non cambia (FI2.4)
    }

    /**
     * La modifica elimina gli spazi iniziali e finali dei campi testuali.
     */
    @Test
    public void testModificaRimuoveSpaziEsterni() throws DatiNonValidiException {
        docente.modifica("  Marco  ", "  Verdi  ");
        assertEquals("Marco", docente.getNome());
        assertEquals("Verdi", docente.getCognome());
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
    }

    /**
     * Una modifica non valida non altera il docente.
     */
    @Test
    public void testModificaNonValidaNonCambiaNulla() {
        assertThrows(DatiNonValidiException.class, () -> docente.modifica("", "Verdi"));
        assertThrows(DatiNonValidiException.class, () -> docente.modifica("Marco", " "));
        assertThrows(DatiNonValidiException.class, () -> docente.modifica(null, "Verdi"));
        assertThrows(DatiNonValidiException.class, () -> docente.modifica("Marco", null));
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
    }

    /**
     * equals confronta l'email senza distinguere maiuscole e minuscole e
     * hashCode resta coerente.
     */
    @Test
    public void testEqualsIgnoraMaiuscoleMinuscole() throws DatiNonValidiException {
        Docente stessaEmail = new Docente("MARIO.ROSSI@UNISA.IT", "Altro", "Nome");
        assertEquals(docente, stessaEmail);
        assertEquals(docente.hashCode(), stessaEmail.hashCode());
    }

    /**
     * equals restituisce false per email diversa, null o tipo diverso.
     */
    @Test
    public void testEqualsCasiNegativi() throws DatiNonValidiException {
        Docente altraEmail = new Docente("mario.rossi@altro.it", "Mario", "Rossi");
        assertNotEquals(docente, altraEmail);
        assertNotEquals(docente, null);
        assertNotEquals(docente, "mario.rossi@unisa.it");
        assertEquals(docente, docente);
    }

    /**
     * L'ordine naturale è per cognome, poi nome, poi email.
     */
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

    /**
     * compareTo è antisimmetrico e transitivo.
     */
    @Test
    public void testCompareToSimmetriaETransitivita() throws DatiNonValidiException {
        Docente annaBianchi = new Docente("a@x.it", "Anna", "Bianchi");
        Docente brunoBianchi = new Docente("b@x.it", "Bruno", "Bianchi");
        Docente carloVerdi = new Docente("c@x.it", "Carlo", "Verdi");

        assertTrue(annaBianchi.compareTo(brunoBianchi) < 0);
        assertTrue(brunoBianchi.compareTo(annaBianchi) > 0);
        assertTrue(brunoBianchi.compareTo(carloVerdi) < 0);
        assertTrue(annaBianchi.compareTo(carloVerdi) < 0);
    }

    /**
     * L'ordine ignora maiuscole e minuscole.
     */
    @Test
    public void testCompareToIgnoraMaiuscole() throws DatiNonValidiException {
        Docente maiuscolo = new Docente("MARIO.ROSSI@UNISA.IT", "MARIO", "ROSSI");
        assertEquals(0, docente.compareTo(maiuscolo));
        assertEquals(docente, maiuscolo);
    }

    /**
     * equals usa solo l'email, mentre compareTo usa anche cognome e nome:
     * il caso è documentato per evitare usi errati in strutture ordinate.
     */
    @Test
    public void testCompareToNonCoerenteConEquals() throws DatiNonValidiException {
        Docente stessaEmailNomiDiversi =
                new Docente("mario.rossi@unisa.it", "Altro", "Nome");
        assertEquals(docente, stessaEmailNomiDiversi);
        assertNotEquals(0, docente.compareTo(stessaEmailNomiDiversi));
    }

    /**
     * toString contiene cognome, nome ed email.
     */
    @Test
    public void testToString() {
        String s = docente.toString();
        assertTrue(s.contains("Rossi"));
        assertTrue(s.contains("Mario"));
        assertTrue(s.contains("mario.rossi@unisa.it"));
    }

    /**
     * Il round-trip di serializzazione conserva i dati del docente.
     */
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