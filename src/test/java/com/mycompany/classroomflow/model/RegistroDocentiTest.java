/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
import com.mycompany.classroomflow.model.eccezioni.ElementoDuplicatoException;
import com.mycompany.classroomflow.model.eccezioni.ElementoNonTrovatoException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unità della classe RegistroDocenti.
 *
 * Verifica unicità dell'email, ordinamento per cognome/nome/email, ricerche,
 * liste non modificabili e gestione degli argomenti nulli (FI2.2, FI2.8–FI2.10).
 *
 * Casi di test UTC15.1–UTC15.11, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Michele Manganiello
 */
public class RegistroDocentiTest {

    private RegistroDocenti registro;
    private Docente rossiMario;
    private Docente bianchiLuca;
    private Docente rossiAnna;

    /**
     * Crea un registro con tre docenti inseriti volutamente fuori ordine.
     */
    @BeforeEach
    public void setUp() throws DatiNonValidiException, ElementoDuplicatoException {
        registro = new RegistroDocenti();
        rossiMario = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        bianchiLuca = new Docente("l.bianchi@unisa.it", "Luca", "Bianchi");
        rossiAnna = new Docente("a.rossi@unisa.it", "Anna", "Rossi");
        registro.aggiungi(rossiMario);        // inseriti volutamente fuori ordine
        registro.aggiungi(bianchiLuca);
        registro.aggiungi(rossiAnna);
    }

    /**
     * @brief UTC15.1 Test RegistroDocenti – costruttore.
     *
     * Un registro nuovo è vuoto.
     *
     * @par Test items
     * class RegistroDocenti, costruttore, tuttiOrdinati, cercaPerCognome, cercaPerEmail
     * @par Input
     * RegistroDocenti vuoto = new RegistroDocenti();
     * @par Oracle
     * tuttiOrdinati() e cercaPerCognome("Rossi") sono vuote; cercaPerEmail("m.rossi\@unisa.it") non trova nulla
     */
    @Test
    public void testRegistroVuoto() {
        RegistroDocenti vuoto = new RegistroDocenti();
        assertTrue(vuoto.tuttiOrdinati().isEmpty());
        assertTrue(vuoto.cercaPerCognome("Rossi").isEmpty());
        assertFalse(vuoto.cercaPerEmail("m.rossi@unisa.it").isPresent());
    }

    /**
     * @brief UTC15.2 Test RegistroDocenti – tuttiOrdinati.
     *
     * L'elenco è ordinato per cognome, poi nome (FI2.8).
     *
     * @par Test items
     * class RegistroDocenti, aggiungi, tuttiOrdinati
     * @par Input
     * registro con Mario Rossi (m.rossi\@unisa.it), Luca Bianchi (l.bianchi\@unisa.it) e Anna Rossi (a.rossi\@unisa.it), inseriti in questo ordine (setUp)
     * @par Oracle
     * tuttiOrdinati() è [Luca Bianchi, Anna Rossi, Mario Rossi]
     */
    @Test
    public void testTuttiOrdinatiPerCognomeENome() {
        assertEquals(List.of(bianchiLuca, rossiAnna, rossiMario), registro.tuttiOrdinati());
    }

    /**
     * @brief UTC15.3 Test RegistroDocenti – tuttiOrdinati restituisce una lista non modificabile.
     *
     * La lista restituita da tuttiOrdinati() non è modificabile.
     *
     * @par Test items
     * class RegistroDocenti, tuttiOrdinati
     * @par Input
     * - registro con Mario Rossi (m.rossi\@unisa.it), Luca Bianchi (l.bianchi\@unisa.it) e Anna Rossi (a.rossi\@unisa.it), inseriti in questo ordine (setUp)
     * - registro.tuttiOrdinati().add(rossiMario)
     * @par Oracle
     * viene sollevata UnsupportedOperationException
     */
    @Test
    public void testTuttiOrdinatiNonModificabile() {
        assertThrows(UnsupportedOperationException.class,
                () -> registro.tuttiOrdinati().add(rossiMario));
    }

    /**
     * @brief UTC15.4 Test RegistroDocenti – aggiungi con email già presente.
     *
     * Un'email già presente viene rifiutata senza distinguere maiuscole e
     * minuscole, e il registro resta invariato (FI2.2).
     *
     * @par Test items
     * class RegistroDocenti, aggiungi, tuttiOrdinati, trova
     * @par Input
     * - registro con Mario Rossi (m.rossi\@unisa.it), Luca Bianchi (l.bianchi\@unisa.it) e Anna Rossi (a.rossi\@unisa.it), inseriti in questo ordine (setUp)
     * - registro.aggiungi(new Docente("M.ROSSI\@UNISA.IT", "Altro", "Nome"))
     * @par Oracle
     * ElementoDuplicatoException con "ROSSI" nel messaggio; 3 docenti; m.rossi\@unisa.it si chiama ancora Mario
     */
    @Test
    public void testAggiungiDuplicato() throws DatiNonValidiException,
            ElementoNonTrovatoException {
        Docente stessaEmail = new Docente("M.ROSSI@UNISA.IT", "Altro", "Nome");
        ElementoDuplicatoException e = assertThrows(ElementoDuplicatoException.class,
                () -> registro.aggiungi(stessaEmail));
        assertTrue(e.getMessage().contains("ROSSI"));
        assertEquals(3, registro.tuttiOrdinati().size());
        assertEquals("Mario", registro.trova("m.rossi@unisa.it").getNome());
    }

    /**
     * @brief UTC15.5 Test RegistroDocenti – aggiungi con email già presente e spazi.
     *
     * Il confronto per il duplicato ignora anche gli spazi esterni.
     *
     * @par Test items
     * class RegistroDocenti, aggiungi, tuttiOrdinati
     * @par Input
     * - registro con Mario Rossi (m.rossi\@unisa.it), Luca Bianchi (l.bianchi\@unisa.it) e Anna Rossi (a.rossi\@unisa.it), inseriti in questo ordine (setUp)
     * - registro.aggiungi(new Docente("  M.ROSSI\@UNISA.IT  ", "Altro", "Nome"))
     * @par Oracle
     * ElementoDuplicatoException con "ROSSI" nel messaggio; il registro ha ancora 3 docenti
     */
    @Test
    public void testAggiungiDuplicatoConSpazi() throws DatiNonValidiException {
        Docente stessaEmail = new Docente("  M.ROSSI@UNISA.IT  ", "Altro", "Nome");
        ElementoDuplicatoException e = assertThrows(ElementoDuplicatoException.class,
                () -> registro.aggiungi(stessaEmail));
        assertTrue(e.getMessage().contains("ROSSI"));
        assertEquals(3, registro.tuttiOrdinati().size());
    }

    /**
     * @brief UTC15.6 Test RegistroDocenti – trova.
     *
     * Trova() ignora maiuscole, minuscole e spazi esterni; se il docente non
     * esiste lancia ElementoNonTrovatoException.
     *
     * @par Test items
     * class RegistroDocenti, trova
     * @par Input
     * - registro con Mario Rossi (m.rossi\@unisa.it), Luca Bianchi (l.bianchi\@unisa.it) e Anna Rossi (a.rossi\@unisa.it), inseriti in questo ordine (setUp)
     * - trova("m.rossi\@unisa.it"), trova("  M.ROSSI\@unisa.it "), trova("x\@unisa.it")
     * @par Oracle
     * i primi due restituiscono Mario Rossi; il terzo solleva ElementoNonTrovatoException con "x\@unisa.it" nel messaggio
     */
    @Test
    public void testTrova() throws ElementoNonTrovatoException {
        assertSame(rossiMario, registro.trova("m.rossi@unisa.it"));
        assertSame(rossiMario, registro.trova("  M.ROSSI@unisa.it "));   // maiuscole e spazi ignorati
        ElementoNonTrovatoException e = assertThrows(ElementoNonTrovatoException.class,
                () -> registro.trova("x@unisa.it"));
        assertTrue(e.getMessage().contains("x@unisa.it"));
    }

    /**
     * @brief UTC15.7 Test RegistroDocenti – rimuovi.
     *
     * Rimuovi() elimina il docente indicato senza distinguere maiuscole e
     * minuscole.
     *
     * @par Test items
     * class RegistroDocenti, rimuovi, tuttiOrdinati, trova
     * @par Input
     * - registro con Mario Rossi (m.rossi\@unisa.it), Luca Bianchi (l.bianchi\@unisa.it) e Anna Rossi (a.rossi\@unisa.it), inseriti in questo ordine (setUp)
     * - registro.rimuovi("L.Bianchi\@unisa.it")
     * @par Oracle
     * tuttiOrdinati() è [Anna Rossi, Mario Rossi] e trova("l.bianchi\@unisa.it") solleva ElementoNonTrovatoException
     */
    @Test
    public void testRimuovi() throws ElementoNonTrovatoException {
        registro.rimuovi("L.Bianchi@unisa.it");
        assertEquals(List.of(rossiAnna, rossiMario), registro.tuttiOrdinati());
        assertThrows(ElementoNonTrovatoException.class,
                () -> registro.trova("l.bianchi@unisa.it"));
    }

    /**
     * @brief UTC15.8 Test RegistroDocenti – rimuovi con email inesistente.
     *
     * Rimuovi() di un'email inesistente non modifica il registro.
     *
     * @par Test items
     * class RegistroDocenti, rimuovi, tuttiOrdinati
     * @par Input
     * - registro con Mario Rossi (m.rossi\@unisa.it), Luca Bianchi (l.bianchi\@unisa.it) e Anna Rossi (a.rossi\@unisa.it), inseriti in questo ordine (setUp)
     * - registro.rimuovi("x\@unisa.it")
     * @par Oracle
     * ElementoNonTrovatoException con "x\@unisa.it" nel messaggio; il registro ha ancora 3 docenti
     */
    @Test
    public void testRimuoviNonEsistente() {
        ElementoNonTrovatoException e = assertThrows(ElementoNonTrovatoException.class,
                () -> registro.rimuovi("x@unisa.it"));
        assertTrue(e.getMessage().contains("x@unisa.it"));
        assertEquals(3, registro.tuttiOrdinati().size());
    }

    /**
     * @brief UTC15.9 Test RegistroDocenti – cercaPerCognome.
     *
     * La ricerca per cognome è esatta e case-insensitive; un testo vuoto o
     * composto solo da spazi non corrisponde ad alcun cognome e restituisce
     * una lista vuota.
     *
     * @par Test items
     * class RegistroDocenti, cercaPerCognome
     * @par Input
     * - registro con Mario Rossi (m.rossi\@unisa.it), Luca Bianchi (l.bianchi\@unisa.it) e Anna Rossi (a.rossi\@unisa.it), inseriti in questo ordine (setUp)
     * - cercaPerCognome con "rossi", " BIANCHI ", "Ross", "Verdi", "" e "   "
     * @par Oracle
     * [Anna Rossi, Mario Rossi]; [Luca Bianchi]; nelle altre quattro ricerche lista vuota
     */
    @Test
    public void testCercaPerCognome() {
        assertEquals(List.of(rossiAnna, rossiMario), registro.cercaPerCognome("rossi"));
        assertEquals(List.of(bianchiLuca), registro.cercaPerCognome(" BIANCHI "));
        assertTrue(registro.cercaPerCognome("Ross").isEmpty());          // solo corrispondenza esatta
        assertTrue(registro.cercaPerCognome("Verdi").isEmpty());
        assertTrue(registro.cercaPerCognome("").isEmpty());
        assertTrue(registro.cercaPerCognome("   ").isEmpty());
    }

    /**
     * @brief UTC15.10 Test RegistroDocenti – cercaPerCognome restituisce una lista non modificabile.
     *
     * La lista restituita da cercaPerCognome non è modificabile.
     *
     * @par Test items
     * class RegistroDocenti, cercaPerCognome
     * @par Input
     * - registro con Mario Rossi (m.rossi\@unisa.it), Luca Bianchi (l.bianchi\@unisa.it) e Anna Rossi (a.rossi\@unisa.it), inseriti in questo ordine (setUp)
     * - registro.cercaPerCognome("rossi").add(rossiMario)
     * @par Oracle
     * viene sollevata UnsupportedOperationException
     */
    @Test
    public void testCercaPerCognomeRestituisceListaNonModificabile() {
        List<Docente> risultato = registro.cercaPerCognome("rossi");
        assertThrows(UnsupportedOperationException.class, () -> risultato.add(rossiMario));
    }

    /**
     * @brief UTC15.11 Test RegistroDocenti – cercaPerEmail.
     *
     * La ricerca per email è esatta, case-insensitive e ignora gli spazi
     * esterni.
     *
     * @par Test items
     * class RegistroDocenti, cercaPerEmail
     * @par Input
     * - registro con Mario Rossi (m.rossi\@unisa.it), Luca Bianchi (l.bianchi\@unisa.it) e Anna Rossi (a.rossi\@unisa.it), inseriti in questo ordine (setUp)
     * - cercaPerEmail con "A.ROSSI\@unisa.it", "  a.rossi\@unisa.it  ", "x\@unisa.it", "" e "   "
     * @par Oracle
     * i primi due trovano Anna Rossi; gli altri non trovano nulla
     */
    @Test
    public void testCercaPerEmail() {
        assertEquals(rossiAnna, registro.cercaPerEmail("A.ROSSI@unisa.it").get());
        assertEquals(rossiAnna, registro.cercaPerEmail("  a.rossi@unisa.it  ").get());
        assertTrue(registro.cercaPerEmail("x@unisa.it").isEmpty());
        assertTrue(registro.cercaPerEmail("").isEmpty());
        assertTrue(registro.cercaPerEmail("   ").isEmpty());
    }
}