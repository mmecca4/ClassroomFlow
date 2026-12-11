/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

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
public class RegistroDocentiTest {
    private RegistroDocenti registro;
    private Docente rossiMario;
    private Docente bianchiLuca;
    private Docente rossiAnna;

    @BeforeEach
    public void setUp() throws Exception {
        registro = new RegistroDocenti();
        rossiMario = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        bianchiLuca = new Docente("l.bianchi@unisa.it", "Luca", "Bianchi");
        rossiAnna = new Docente("a.rossi@unisa.it", "Anna", "Rossi");
        registro.aggiungi(rossiMario);        // inseriti volutamente fuori ordine
        registro.aggiungi(bianchiLuca);
        registro.aggiungi(rossiAnna);
    }

    @Test
    public void testRegistroVuoto() {
        RegistroDocenti vuoto = new RegistroDocenti();
        assertTrue(vuoto.tuttiOrdinati().isEmpty());
        assertTrue(vuoto.cercaPerCognome("Rossi").isEmpty());
        assertFalse(vuoto.cercaPerEmail("m.rossi@unisa.it").isPresent());
    }

    @Test
    public void testTuttiOrdinatiPerCognomeENome() {
        assertEquals(List.of(bianchiLuca, rossiAnna, rossiMario), registro.tuttiOrdinati());
    }

    @Test
    public void testTuttiOrdinatiNonModificabile() {
        assertThrows(UnsupportedOperationException.class,
                () -> registro.tuttiOrdinati().add(rossiMario));
    }

    @Test
    public void testAggiungiDuplicato() throws Exception {
        Docente stessaEmail = new Docente("M.ROSSI@UNISA.IT", "Altro", "Nome");
        assertThrows(ElementoDuplicatoException.class, () -> registro.aggiungi(stessaEmail));
        assertEquals(3, registro.tuttiOrdinati().size());
        assertEquals("Mario", registro.trova("m.rossi@unisa.it").getNome());
    }

    @Test
    public void testTrova() throws Exception {
        assertSame(rossiMario, registro.trova("m.rossi@unisa.it"));
        assertSame(rossiMario, registro.trova("  M.ROSSI@unisa.it "));   // maiuscole e spazi ignorati
        assertThrows(ElementoNonTrovatoException.class, () -> registro.trova("x@unisa.it"));
    }

    @Test
    public void testRimuovi() throws Exception {
        registro.rimuovi("L.Bianchi@unisa.it");
        assertEquals(List.of(rossiAnna, rossiMario), registro.tuttiOrdinati());
        assertThrows(ElementoNonTrovatoException.class,
                () -> registro.trova("l.bianchi@unisa.it"));
    }

    @Test
    public void testRimuoviNonEsistente() {
        assertThrows(ElementoNonTrovatoException.class, () -> registro.rimuovi("x@unisa.it"));
        assertEquals(3, registro.tuttiOrdinati().size());
    }

    @Test
    public void testCercaPerCognome() {
        assertEquals(List.of(rossiAnna, rossiMario), registro.cercaPerCognome("rossi"));
        assertEquals(List.of(bianchiLuca), registro.cercaPerCognome(" BIANCHI "));
        assertTrue(registro.cercaPerCognome("Ross").isEmpty());          // solo corrispondenza esatta
        assertTrue(registro.cercaPerCognome("Verdi").isEmpty());
    }

    @Test
    public void testCercaPerEmail() {
        assertEquals(rossiAnna, registro.cercaPerEmail("A.ROSSI@unisa.it").get());
        assertTrue(registro.cercaPerEmail("x@unisa.it").isEmpty());
    }
}
