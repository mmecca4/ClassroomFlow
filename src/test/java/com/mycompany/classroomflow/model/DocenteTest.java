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
 *
 * Casi di test UTC4.1–UTC4.16, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Michele Manganiello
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
     * @brief UTC4.1 Test Docente – costruttore.
     *
     * Il costruttore memorizza tutti i dati e i getter li restituiscono.
     *
     * @par Test items
     * class Docente, costruttore, getEmail, getNome, getCognome
     * @par Input
     * Docente docente = new Docente("mario.rossi\@unisa.it", "Mario", "Rossi");
     * @par Oracle
     * i getter restituiscono i tre valori dati
     */
    @Test
    public void testCostruttore() {
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
    }

    /**
     * @brief UTC4.2 Test Docente – costruttore con spazi esterni.
     *
     * Il costruttore elimina gli spazi iniziali e finali dei campi testuali.
     *
     * @par Test items
     * class Docente, costruttore, getEmail, getNome, getCognome
     * @par Input
     * new Docente("  a.b\@unisa.it ", " Anna ", " Bianchi ")
     * @par Oracle
     * i getter restituiscono "a.b\@unisa.it", "Anna" e "Bianchi"
     */
    @Test
    public void testCostruttoreRimuoveSpaziEsterni() throws DatiNonValidiException {
        Docente d = new Docente("  a.b@unisa.it ", " Anna ", " Bianchi ");
        assertEquals("a.b@unisa.it", d.getEmail());
        assertEquals("Anna", d.getNome());
        assertEquals("Bianchi", d.getCognome());
    }

    /**
     * @brief UTC4.3 Test Docente – email minima nome@dominio.
     *
     * ED1.1 richiede il formato nome\@dominio: un dominio senza punto è
     * comunque accettato, perché la specifica non impone un punto.
     *
     * @par Test items
     * class Docente, costruttore, getEmail
     * @par Input
     * new Docente("a\@b", "Anna", "Bianchi")
     * @par Oracle
     * nessuna eccezione; getEmail() == "a\@b"
     */
    @Test
    public void testEmailMinimaleAccettata() throws DatiNonValidiException {
        Docente d = new Docente("a@b", "Anna", "Bianchi");
        assertEquals("a@b", d.getEmail());
    }

    /**
     * @brief UTC4.4 Test Docente – costruttore con email non valida.
     *
     * Le email che non rispettano il formato nome\@dominio vengono rifiutate.
     *
     * @par Test items
     * class Docente, costruttore
     * @par Input
     * email "mario.rossi", "\@unisa.it", "mario\@", "a\@b\@c", "a b\@unisa.it", "  ", "" e null
     * @par Oracle
     * per ogni email DatiNonValidiException con un messaggio che contiene "email"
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
     * @brief UTC4.5 Test Docente – costruttore con nome o cognome vuoti.
     *
     * Nome e cognome vuoti, composti solo da spazi o null vengono rifiutati.
     *
     * @par Test items
     * class Docente, costruttore
     * @par Input
     * nome "" o null; cognome "   " o null (email valida)
     * @par Oracle
     * DatiNonValidiException con un messaggio che nomina il campo errato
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
     * @brief UTC4.6 Test Docente – modifica.
     *
     * La modifica aggiorna nome e cognome e lascia invariata l'email (FI2.4).
     *
     * @par Test items
     * class Docente, modifica, getNome, getCognome, getEmail
     * @par Input
     * docente.modifica("Marco", "Verdi");
     * @par Oracle
     * nome "Marco", cognome "Verdi"; l'email resta "mario.rossi\@unisa.it"
     */
    @Test
    public void testModifica() throws DatiNonValidiException {
        docente.modifica("Marco", "Verdi");
        assertEquals("Marco", docente.getNome());
        assertEquals("Verdi", docente.getCognome());
        assertEquals("mario.rossi@unisa.it", docente.getEmail());   // l'email non cambia (FI2.4)
    }

    /**
     * @brief UTC4.7 Test Docente – modifica con spazi esterni.
     *
     * La modifica elimina gli spazi iniziali e finali dei campi testuali.
     *
     * @par Test items
     * class Docente, modifica, getNome, getCognome, getEmail
     * @par Input
     * docente.modifica("  Marco  ", "  Verdi  ");
     * @par Oracle
     * nome "Marco" e cognome "Verdi" senza spazi; email invariata
     */
    @Test
    public void testModificaRimuoveSpaziEsterni() throws DatiNonValidiException {
        docente.modifica("  Marco  ", "  Verdi  ");
        assertEquals("Marco", docente.getNome());
        assertEquals("Verdi", docente.getCognome());
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
    }

    /**
     * @brief UTC4.8 Test Docente – modifica con dati non validi.
     *
     * Una modifica non valida non altera il docente.
     *
     * @par Test items
     * class Docente, modifica, getNome, getCognome, getEmail
     * @par Input
     * modifica con nome "" o null, cognome " " o null
     * @par Oracle
     * ogni chiamata solleva DatiNonValidiException e il docente resta Mario Rossi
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
     * @brief UTC4.9 Test Docente – equals e hashCode con email in maiuscolo.
     *
     * Equals confronta l'email senza distinguere maiuscole e minuscole e
     * hashCode resta coerente.
     *
     * @par Test items
     * class Docente, equals, hashCode
     * @par Input
     * docente "mario.rossi\@unisa.it" e new Docente("MARIO.ROSSI\@UNISA.IT", "Altro", "Nome")
     * @par Oracle
     * i due docenti sono uguali e hanno lo stesso hashCode
     */
    @Test
    public void testEqualsIgnoraMaiuscoleMinuscole() throws DatiNonValidiException {
        Docente stessaEmail = new Docente("MARIO.ROSSI@UNISA.IT", "Altro", "Nome");
        assertEquals(docente, stessaEmail);
        assertEquals(docente.hashCode(), stessaEmail.hashCode());
    }

    /**
     * @brief UTC4.10 Test Docente – equals con oggetti diversi.
     *
     * Equals restituisce false per email diversa, null o tipo diverso.
     *
     * @par Test items
     * class Docente, equals
     * @par Input
     * docente confrontato con "mario.rossi\@altro.it", con null, con una stringa e con se stesso
     * @par Oracle
     * diverso dai primi tre, uguale a se stesso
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
     * @brief UTC4.11 Test Docente – compareTo per cognome, nome ed email.
     *
     * L'ordine naturale è per cognome, poi nome, poi email.
     *
     * @par Test items
     * class Docente, compareTo
     * @par Input
     * Luca Bianchi, Anna Rossi e due omonimi Mario Rossi con email m.rossi\@a.it e m.rossi\@b.it
     * @par Oracle
     * Bianchi viene prima di Rossi; Anna Rossi prima di Mario Rossi; m.rossi\@a.it prima di m.rossi\@b.it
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
     * @brief UTC4.12 Test Docente – compareTo antisimmetrico e transitivo.
     *
     * CompareTo è antisimmetrico e transitivo.
     *
     * @par Test items
     * class Docente, compareTo
     * @par Input
     * Anna Bianchi, Bruno Bianchi e Carlo Verdi
     * @par Oracle
     * Anna minore di Bruno e Bruno maggiore di Anna; Bruno minore di Carlo, quindi Anna minore di Carlo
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
     * @brief UTC4.13 Test Docente – compareTo senza distinzione di maiuscole.
     *
     * L'ordine ignora maiuscole e minuscole.
     *
     * @par Test items
     * class Docente, compareTo, equals
     * @par Input
     * docente Mario Rossi e new Docente("MARIO.ROSSI\@UNISA.IT", "MARIO", "ROSSI")
     * @par Oracle
     * compareTo restituisce 0 e i due docenti sono uguali
     */
    @Test
    public void testCompareToIgnoraMaiuscole() throws DatiNonValidiException {
        Docente maiuscolo = new Docente("MARIO.ROSSI@UNISA.IT", "MARIO", "ROSSI");
        assertEquals(0, docente.compareTo(maiuscolo));
        assertEquals(docente, maiuscolo);
    }

    /**
     * @brief UTC4.14 Test Docente – compareTo ed equals su nomi diversi.
     *
     * Equals usa solo l'email, mentre compareTo usa anche cognome e nome:
     * il caso è documentato per evitare usi errati in strutture ordinate.
     *
     * @par Test items
     * class Docente, compareTo, equals
     * @par Input
     * docente Mario Rossi e new Docente("mario.rossi\@unisa.it", "Altro", "Nome")
     * @par Oracle
     * i due docenti sono uguali, ma compareTo è diverso da 0
     */
    @Test
    public void testCompareToNonCoerenteConEquals() throws DatiNonValidiException {
        Docente stessaEmailNomiDiversi =
                new Docente("mario.rossi@unisa.it", "Altro", "Nome");
        assertEquals(docente, stessaEmailNomiDiversi);
        assertNotEquals(0, docente.compareTo(stessaEmailNomiDiversi));
    }

    /**
     * @brief UTC4.15 Test Docente – toString.
     *
     * ToString contiene cognome, nome ed email.
     *
     * @par Test items
     * class Docente, toString
     * @par Input
     * docente.toString() su Mario Rossi
     * @par Oracle
     * il testo contiene "Rossi", "Mario" e "mario.rossi\@unisa.it"
     */
    @Test
    public void testToString() {
        String s = docente.toString();
        assertTrue(s.contains("Rossi"));
        assertTrue(s.contains("Mario"));
        assertTrue(s.contains("mario.rossi@unisa.it"));
    }

    /**
     * @brief UTC4.16 Test Docente – serializzazione.
     *
     * Il round-trip di serializzazione conserva i dati del docente.
     *
     * @par Test items
     * class Docente (Serializable), ObjectOutputStream, ObjectInputStream
     * @par Input
     * il docente viene scritto in memoria e poi riletto
     * @par Oracle
     * il docente letto è uguale all'originale, con lo stesso nome e cognome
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