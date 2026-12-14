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
 *
 * Casi di test UTC14.1–UTC14.14, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Michele Manganiello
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
     * @brief UTC14.1 Test RegistroAule – costruttore.
     *
     * Un registro nuovo è vuoto e non contiene aule.
     *
     * @par Test items
     * class RegistroAule, costruttore, tutte, cercaPerCodice
     * @par Input
     * RegistroAule vuoto = new RegistroAule();
     * @par Oracle
     * vuoto.tutte() è vuota e cercaPerCodice("F1") non trova nulla
     */
    @Test
    public void testRegistroVuoto() {
        RegistroAule vuoto = new RegistroAule();
        assertTrue(vuoto.tutte().isEmpty());
        assertFalse(vuoto.cercaPerCodice("F1").isPresent());
    }

    /**
     * @brief UTC14.2 Test RegistroAule – tutte.
     *
     * Tutte() restituisce le aule ordinate per codice (FI1.8).
     *
     * @par Test items
     * class RegistroAule, aggiungi, tutte
     * @par Input
     * registro con le aule F3 (capienza 60), A2 (30) e F1 (100), inserite in questo ordine (setUp)
     * @par Oracle
     * registro.tutte() è [A2, F1, F3]
     */
    @Test
    public void testTutteOrdinatePerCodice() {
        assertEquals(List.of(a2, f1, f3), registro.tutte());
    }

    /**
     * @brief UTC14.3 Test RegistroAule – tutte restituisce una lista non modificabile.
     *
     * La lista restituita da tutte() non è modificabile.
     *
     * @par Test items
     * class RegistroAule, tutte
     * @par Input
     * - registro con le aule F3 (capienza 60), A2 (30) e F1 (100), inserite in questo ordine (setUp)
     * - registro.tutte().add(f1)
     * @par Oracle
     * viene sollevata UnsupportedOperationException
     */
    @Test
    public void testTutteNonModificabile() {
        assertThrows(UnsupportedOperationException.class, () -> registro.tutte().add(f1));
    }

    /**
     * @brief UTC14.4 Test RegistroAule – aggiungi con codice già presente.
     *
     * Un codice già presente viene rifiutato senza distinguere maiuscole e
     * minuscole, e il registro resta invariato (FI1.2).
     *
     * @par Test items
     * class RegistroAule, aggiungi, tutte, trova
     * @par Input
     * - registro con le aule F3 (capienza 60), A2 (30) e F1 (100), inserite in questo ordine (setUp)
     * - registro.aggiungi(new Aula("f1", "Altro nome", "Edificio G", 1, 20))
     * @par Oracle
     * ElementoDuplicatoException con "f1" nel messaggio; il registro ha ancora 3 aule e F1 si chiama "Aula Magna"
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
     * @brief UTC14.5 Test RegistroAule – aggiungi con codice già presente e spazi.
     *
     * Il confronto per il duplicato ignora anche gli spazi esterni.
     *
     * @par Test items
     * class RegistroAule, aggiungi, tutte
     * @par Input
     * - registro con le aule F3 (capienza 60), A2 (30) e F1 (100), inserite in questo ordine (setUp)
     * - registro.aggiungi(new Aula("  f1  ", "Altro nome", "Edificio G", 1, 20))
     * @par Oracle
     * ElementoDuplicatoException con "f1" nel messaggio; il registro ha ancora 3 aule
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
     * @brief UTC14.6 Test RegistroAule – trova.
     *
     * Trova() ignora maiuscole, minuscole e spazi esterni; se l'aula non
     * esiste lancia ElementoNonTrovatoException.
     *
     * @par Test items
     * class RegistroAule, trova
     * @par Input
     * - registro con le aule F3 (capienza 60), A2 (30) e F1 (100), inserite in questo ordine (setUp)
     * - trova("F1"), trova("  f1 "), trova("Z9")
     * @par Oracle
     * i primi due restituiscono l'aula F1; il terzo solleva ElementoNonTrovatoException con "Z9" nel messaggio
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
     * @brief UTC14.7 Test RegistroAule – rimuovi.
     *
     * Rimuovi() elimina l'aula indicata senza distinguere maiuscole e
     * minuscole.
     *
     * @par Test items
     * class RegistroAule, rimuovi, tutte, trova
     * @par Input
     * - registro con le aule F3 (capienza 60), A2 (30) e F1 (100), inserite in questo ordine (setUp)
     * - registro.rimuovi("f1")
     * @par Oracle
     * tutte() è [A2, F3] e trova("F1") solleva ElementoNonTrovatoException
     */
    @Test
    public void testRimuovi() throws ElementoNonTrovatoException {
        registro.rimuovi("f1");
        assertEquals(List.of(a2, f3), registro.tutte());
        assertThrows(ElementoNonTrovatoException.class, () -> registro.trova("F1"));
    }

    /**
     * @brief UTC14.8 Test RegistroAule – rimuovi con codice inesistente.
     *
     * Rimuovi() di un codice inesistente non modifica il registro.
     *
     * @par Test items
     * class RegistroAule, rimuovi, tutte
     * @par Input
     * - registro con le aule F3 (capienza 60), A2 (30) e F1 (100), inserite in questo ordine (setUp)
     * - registro.rimuovi("Z9")
     * @par Oracle
     * ElementoNonTrovatoException con "Z9" nel messaggio; il registro ha ancora 3 aule
     */
    @Test
    public void testRimuoviNonEsistente() {
        ElementoNonTrovatoException e = assertThrows(ElementoNonTrovatoException.class,
                () -> registro.rimuovi("Z9"));
        assertTrue(e.getMessage().contains("Z9"));
        assertEquals(3, registro.tutte().size());
    }

    /**
     * @brief UTC14.9 Test RegistroAule – cercaPerNome.
     *
     * La ricerca per nome è parziale e case-insensitive; un testo vuoto o
     * composto solo da spazi restituisce tutte le aule.
     *
     * @par Test items
     * class RegistroAule, cercaPerNome, tutte
     * @par Input
     * - registro con le aule F3 (capienza 60), A2 (30) e F1 (100), inserite in questo ordine (setUp)
     * - cercaPerNome con "aula", "MAGNA", "inesistente", "" e "   "
     * @par Oracle
     * [F1, F3]; [F1]; lista vuota; tutte le aule; tutte le aule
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
     * @brief UTC14.10 Test RegistroAule – cercaPerNome restituisce una lista non modificabile.
     *
     * La lista restituita da cercaPerNome non è modificabile.
     *
     * @par Test items
     * class RegistroAule, cercaPerNome
     * @par Input
     * - registro con le aule F3 (capienza 60), A2 (30) e F1 (100), inserite in questo ordine (setUp)
     * - registro.cercaPerNome("aula").add(f1)
     * @par Oracle
     * viene sollevata UnsupportedOperationException
     */
    @Test
    public void testCercaPerNomeRestituisceListaNonModificabile() {
        List<Aula> risultato = registro.cercaPerNome("aula");
        assertThrows(UnsupportedOperationException.class, () -> risultato.add(f1));
    }

    /**
     * @brief UTC14.11 Test RegistroAule – cercaPerCodice.
     *
     * La ricerca per codice è esatta, case-insensitive e ignora gli spazi
     * esterni.
     *
     * @par Test items
     * class RegistroAule, cercaPerCodice
     * @par Input
     * - registro con le aule F3 (capienza 60), A2 (30) e F1 (100), inserite in questo ordine (setUp)
     * - cercaPerCodice con "f1", "  F1  " e "Z9"
     * @par Oracle
     * i primi due trovano l'aula F1; il terzo non trova nulla
     */
    @Test
    public void testCercaPerCodice() {
        assertEquals(f1, registro.cercaPerCodice("f1").get());
        assertEquals(f1, registro.cercaPerCodice("  F1  ").get());
        assertTrue(registro.cercaPerCodice("Z9").isEmpty());
    }

    /**
     * @brief UTC14.12 Test RegistroAule – cercaPerCapienzaMinima.
     *
     * La ricerca per capienza include il limite e ordina per codice.
     *
     * @par Test items
     * class RegistroAule, cercaPerCapienzaMinima
     * @par Input
     * - registro con le aule F3 (capienza 60), A2 (30) e F1 (100), inserite in questo ordine (setUp)
     * - cercaPerCapienzaMinima con 60, 1 e 101
     * @par Oracle
     * [F1, F3] (il limite 60 è incluso); [A2, F1, F3]; lista vuota
     */
    @Test
    public void testCercaPerCapienzaMinima() throws DatiNonValidiException {
        assertEquals(List.of(f1, f3), registro.cercaPerCapienzaMinima(60));   // limite incluso
        assertEquals(List.of(a2, f1, f3), registro.cercaPerCapienzaMinima(1));
        assertTrue(registro.cercaPerCapienzaMinima(101).isEmpty());
    }

    /**
     * @brief UTC14.13 Test RegistroAule – cercaPerCapienzaMinima restituisce una lista non modificabile.
     *
     * La lista restituita da cercaPerCapienzaMinima non è modificabile.
     *
     * @par Test items
     * class RegistroAule, cercaPerCapienzaMinima
     * @par Input
     * - registro con le aule F3 (capienza 60), A2 (30) e F1 (100), inserite in questo ordine (setUp)
     * - registro.cercaPerCapienzaMinima(1).add(f1)
     * @par Oracle
     * viene sollevata UnsupportedOperationException
     */
    @Test
    public void testCercaPerCapienzaMinimaRestituisceListaNonModificabile()
            throws DatiNonValidiException {
        List<Aula> risultato = registro.cercaPerCapienzaMinima(1);
        assertThrows(UnsupportedOperationException.class, () -> risultato.add(f1));
    }

    /**
     * @brief UTC14.14 Test RegistroAule – cercaPerCapienzaMinima con capienza non valida.
     *
     * Una capienza minima minore o uguale a 0 viene rifiutata (FI1.11).
     *
     * @par Test items
     * class RegistroAule, cercaPerCapienzaMinima
     * @par Input
     * - registro con le aule F3 (capienza 60), A2 (30) e F1 (100), inserite in questo ordine (setUp)
     * - cercaPerCapienzaMinima(0) e cercaPerCapienzaMinima(-3)
     * @par Oracle
     * entrambe sollevano DatiNonValidiException
     */
    @Test
    public void testCapienzaMinimaNonValida() {
        assertThrows(DatiNonValidiException.class, () -> registro.cercaPerCapienzaMinima(0));
        assertThrows(DatiNonValidiException.class, () -> registro.cercaPerCapienzaMinima(-3));
    }
}