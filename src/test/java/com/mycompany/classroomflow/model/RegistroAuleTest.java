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
 * @brief Test di unità della classe RegistroAule.
 *
 * Verifica unicità del codice, ricerche, ordinamento, liste non modificabili
 * e gestione degli argomenti nulli (FI1.2, FI1.8–FI1.11).
 */
public class RegistroAuleTest {

    private RegistroAule registro;
    private Aula f1;   // capienza 100
    private Aula a2;   // capienza 30
    private Aula f3;   // capienza 60

    /**
     * Crea un registro con tre aule inserite volutamente fuori ordine.
     */
    @BeforeEach
    public void setUp() throws DatiNonValidiException, ElementoDuplicatoException {
        registro = new RegistroAule();
        f1 = new Aula("F1", "Aula Magna", "Edificio F", 0, 100);
        a2 = new Aula("A2", "Laboratorio", "Edificio A", 1, 30);
        f3 = new Aula("F3", "Aula Studio", "Edificio F", 2, 60);
        registro.aggiungi(f3);
        registro.aggiungi(a2);
        registro.aggiungi(f1);
    }

    /**
     * Un registro nuovo è vuoto e non contiene aule.
     */
    @Test
    public void testRegistroVuoto() {
        RegistroAule vuoto = new RegistroAule();
        assertTrue(vuoto.tutte().isEmpty());
        assertFalse(vuoto.cercaPerCodice("F1").isPresent());
    }

    /**
     * tutte() restituisce le aule ordinate per codice (FI1.8).
     */
    @Test
    public void testTutteOrdinatePerCodice() {
        assertEquals(List.of(a2, f1, f3), registro.tutte());
    }

    /**
     * La lista restituita da tutte() non è modificabile.
     */
    @Test
    public void testTutteNonModificabile() {
        assertThrows(UnsupportedOperationException.class, () -> registro.tutte().add(f1));
    }

    /**
     * Un codice già presente viene rifiutato senza distinguere maiuscole e
     * minuscole, e il registro resta invariato (FI1.2).
     */
    @Test
    public void testAggiungiDuplicato() throws DatiNonValidiException,
            ElementoNonTrovatoException {
        Aula stessoCodice = new Aula("f1", "Altro nome", "Edificio G", 1, 20);
        ElementoDuplicatoException e = assertThrows(ElementoDuplicatoException.class,
                () -> registro.aggiungi(stessoCodice));
        assertTrue(e.getMessage().contains("f1"));
        assertEquals(3, registro.tutte().size());
        assertEquals("Aula Magna", registro.trova("F1").getNome());
    }

    /**
     * Il confronto per il duplicato ignora anche gli spazi esterni.
     */
    @Test
    public void testAggiungiDuplicatoConSpazi() throws DatiNonValidiException {
        Aula stessoCodice = new Aula("  f1  ", "Altro nome", "Edificio G", 1, 20);
        ElementoDuplicatoException e = assertThrows(ElementoDuplicatoException.class,
                () -> registro.aggiungi(stessoCodice));
        assertTrue(e.getMessage().contains("f1"));
        assertEquals(3, registro.tutte().size());
    }

    /**
     * trova() ignora maiuscole, minuscole e spazi esterni; se l'aula non
     * esiste lancia ElementoNonTrovatoException.
     */
    @Test
    public void testTrova() throws ElementoNonTrovatoException {
        assertSame(f1, registro.trova("F1"));
        assertSame(f1, registro.trova("  f1 "));      // maiuscole e spazi ignorati
        ElementoNonTrovatoException e = assertThrows(ElementoNonTrovatoException.class,
                () -> registro.trova("Z9"));
        assertTrue(e.getMessage().contains("Z9"));
    }

    /**
     * rimuovi() elimina l'aula indicata senza distinguere maiuscole e
     * minuscole.
     */
    @Test
    public void testRimuovi() throws ElementoNonTrovatoException {
        registro.rimuovi("f1");
        assertEquals(List.of(a2, f3), registro.tutte());
        assertThrows(ElementoNonTrovatoException.class, () -> registro.trova("F1"));
    }

    /**
     * rimuovi() di un codice inesistente non modifica il registro.
     */
    @Test
    public void testRimuoviNonEsistente() {
        ElementoNonTrovatoException e = assertThrows(ElementoNonTrovatoException.class,
                () -> registro.rimuovi("Z9"));
        assertTrue(e.getMessage().contains("Z9"));
        assertEquals(3, registro.tutte().size());
    }

    /**
     * La ricerca per nome è parziale e case-insensitive; un testo vuoto o
     * composto solo da spazi restituisce tutte le aule.
     */
    @Test
    public void testCercaPerNome() {
        assertEquals(List.of(f1, f3), registro.cercaPerNome("aula"));       // parziale
        assertEquals(List.of(f1), registro.cercaPerNome("MAGNA"));          // maiuscole ignorate
        assertTrue(registro.cercaPerNome("inesistente").isEmpty());
        assertEquals(registro.tutte(), registro.cercaPerNome(""));
        assertEquals(registro.tutte(), registro.cercaPerNome("   "));
    }

    /**
     * La lista restituita da cercaPerNome non è modificabile.
     */
    @Test
    public void testCercaPerNomeRestituisceListaNonModificabile() {
        List<Aula> risultato = registro.cercaPerNome("aula");
        assertThrows(UnsupportedOperationException.class, () -> risultato.add(f1));
    }

    /**
     * La ricerca per codice è esatta, case-insensitive e ignora gli spazi
     * esterni.
     */
    @Test
    public void testCercaPerCodice() {
        assertEquals(f1, registro.cercaPerCodice("f1").get());
        assertEquals(f1, registro.cercaPerCodice("  F1  ").get());
        assertTrue(registro.cercaPerCodice("Z9").isEmpty());
    }

    /**
     * La ricerca per capienza include il limite e ordina per codice.
     */
    @Test
    public void testCercaPerCapienzaMinima() throws DatiNonValidiException {
        assertEquals(List.of(f1, f3), registro.cercaPerCapienzaMinima(60));   // limite incluso
        assertEquals(List.of(a2, f1, f3), registro.cercaPerCapienzaMinima(1));
        assertTrue(registro.cercaPerCapienzaMinima(101).isEmpty());
    }

    /**
     * La lista restituita da cercaPerCapienzaMinima non è modificabile.
     */
    @Test
    public void testCercaPerCapienzaMinimaRestituisceListaNonModificabile()
            throws DatiNonValidiException {
        List<Aula> risultato = registro.cercaPerCapienzaMinima(1);
        assertThrows(UnsupportedOperationException.class, () -> risultato.add(f1));
    }

    /**
     * Una capienza minima minore o uguale a 0 viene rifiutata (FI1.11).
     */
    @Test
    public void testCapienzaMinimaNonValida() {
        assertThrows(DatiNonValidiException.class, () -> registro.cercaPerCapienzaMinima(0));
        assertThrows(DatiNonValidiException.class, () -> registro.cercaPerCapienzaMinima(-3));
    }
}