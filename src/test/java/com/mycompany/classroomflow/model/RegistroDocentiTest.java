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
     * Un registro nuovo è vuoto.
     */
    @Test
    public void testRegistroVuoto() {
        RegistroDocenti vuoto = new RegistroDocenti();
        assertTrue(vuoto.tuttiOrdinati().isEmpty());
        assertTrue(vuoto.cercaPerCognome("Rossi").isEmpty());
        assertFalse(vuoto.cercaPerEmail("m.rossi@unisa.it").isPresent());
    }

    /**
     * L'elenco è ordinato per cognome, poi nome (FI2.8).
     */
    @Test
    public void testTuttiOrdinatiPerCognomeENome() {
        assertEquals(List.of(bianchiLuca, rossiAnna, rossiMario), registro.tuttiOrdinati());
    }

    /**
     * La lista restituita da tuttiOrdinati() non è modificabile.
     */
    @Test
    public void testTuttiOrdinatiNonModificabile() {
        assertThrows(UnsupportedOperationException.class,
                () -> registro.tuttiOrdinati().add(rossiMario));
    }

    /**
     * Un'email già presente viene rifiutata senza distinguere maiuscole e
     * minuscole, e il registro resta invariato (FI2.2).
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
     * Il confronto per il duplicato ignora anche gli spazi esterni.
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
     * trova() ignora maiuscole, minuscole e spazi esterni; se il docente non
     * esiste lancia ElementoNonTrovatoException.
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
     * rimuovi() elimina il docente indicato senza distinguere maiuscole e
     * minuscole.
     */
    @Test
    public void testRimuovi() throws ElementoNonTrovatoException {
        registro.rimuovi("L.Bianchi@unisa.it");
        assertEquals(List.of(rossiAnna, rossiMario), registro.tuttiOrdinati());
        assertThrows(ElementoNonTrovatoException.class,
                () -> registro.trova("l.bianchi@unisa.it"));
    }

    /**
     * rimuovi() di un'email inesistente non modifica il registro.
     */
    @Test
    public void testRimuoviNonEsistente() {
        ElementoNonTrovatoException e = assertThrows(ElementoNonTrovatoException.class,
                () -> registro.rimuovi("x@unisa.it"));
        assertTrue(e.getMessage().contains("x@unisa.it"));
        assertEquals(3, registro.tuttiOrdinati().size());
    }

    /**
     * La ricerca per cognome è esatta e case-insensitive; un testo vuoto o
     * composto solo da spazi non corrisponde ad alcun cognome e restituisce
     * una lista vuota.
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
     * La lista restituita da cercaPerCognome non è modificabile.
     */
    @Test
    public void testCercaPerCognomeRestituisceListaNonModificabile() {
        List<Docente> risultato = registro.cercaPerCognome("rossi");
        assertThrows(UnsupportedOperationException.class, () -> risultato.add(rossiMario));
    }

    /**
     * La ricerca per email è esatta, case-insensitive e ignora gli spazi
     * esterni.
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