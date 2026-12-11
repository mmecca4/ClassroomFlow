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
 *
 * @author mich
 */
public class RegistroAuleTest {
    private RegistroAule registro;
    private Aula f1;   // capienza 100
    private Aula a2;   // capienza 30
    private Aula f3;   // capienza 60

    @BeforeEach
    public void setUp() throws Exception {
        registro = new RegistroAule();
        f1 = new Aula("F1", "Aula Magna", "Edificio F", 0, 100);
        a2 = new Aula("A2", "Laboratorio", "Edificio A", 1, 30);
        f3 = new Aula("F3", "Aula Studio", "Edificio F", 2, 60);
        registro.aggiungi(f3);
        registro.aggiungi(a2);
        registro.aggiungi(f1);
    }

    @Test
    public void testRegistroVuoto() {
        RegistroAule vuoto = new RegistroAule();
        assertTrue(vuoto.tutte().isEmpty());
        assertFalse(vuoto.cercaPerCodice("F1").isPresent());
    }

    @Test
    public void testTutteOrdinatePerCodice() {
        assertEquals(List.of(a2, f1, f3), registro.tutte());
    }

    @Test
    public void testTutteNonModificabile() {
        assertThrows(UnsupportedOperationException.class, () -> registro.tutte().add(f1));
    }

    @Test
    public void testAggiungiDuplicato() throws Exception {
        Aula stessoCodice = new Aula("f1", "Altro nome", "Edificio G", 1, 20);
        assertThrows(ElementoDuplicatoException.class, () -> registro.aggiungi(stessoCodice));
        assertEquals(3, registro.tutte().size());
        assertEquals("Aula Magna", registro.trova("F1").getNome());
    }

    @Test
    public void testTrova() throws Exception {
        assertSame(f1, registro.trova("F1"));
        assertSame(f1, registro.trova("  f1 "));      // maiuscole e spazi ignorati
        assertThrows(ElementoNonTrovatoException.class, () -> registro.trova("Z9"));
    }

    @Test
    public void testRimuovi() throws Exception {
        registro.rimuovi("f1");
        assertEquals(List.of(a2, f3), registro.tutte());
        assertThrows(ElementoNonTrovatoException.class, () -> registro.trova("F1"));
    }

    @Test
    public void testRimuoviNonEsistente() {
        assertThrows(ElementoNonTrovatoException.class, () -> registro.rimuovi("Z9"));
        assertEquals(3, registro.tutte().size());
    }

    @Test
    public void testCercaPerNome() {
        assertEquals(List.of(f1, f3), registro.cercaPerNome("aula"));       // parziale
        assertEquals(List.of(f1), registro.cercaPerNome("MAGNA"));          // maiuscole ignorate
        assertTrue(registro.cercaPerNome("inesistente").isEmpty());
    }

    @Test
    public void testCercaPerCodice() {
        assertEquals(f1, registro.cercaPerCodice("f1").get());
        assertTrue(registro.cercaPerCodice("Z9").isEmpty());
    }

    @Test
    public void testCercaPerCapienzaMinima() throws Exception {
        assertEquals(List.of(f1, f3), registro.cercaPerCapienzaMinima(60));   // limite incluso
        assertEquals(List.of(a2, f1, f3), registro.cercaPerCapienzaMinima(1));
        assertTrue(registro.cercaPerCapienzaMinima(101).isEmpty());
    }

    @Test
    public void testCapienzaMinimaNonValida() {
        assertThrows(DatiNonValidiException.class, () -> registro.cercaPerCapienzaMinima(0));
        assertThrows(DatiNonValidiException.class, () -> registro.cercaPerCapienzaMinima(-3));
    }
}
