/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model.eccezioni;

import com.mycompany.classroomflow.model.Aula;
import com.mycompany.classroomflow.model.Docente;
import com.mycompany.classroomflow.model.Prenotazione;
import com.mycompany.classroomflow.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unità della classe SovrapposizioneException.
 */
public class SovrapposizioneExceptionTest {

    private static final String MESSAGGIO = "L'aula è già occupata in questo orario";

    private List<Prenotazione> conflitti;

    @BeforeEach
    public void setUp() throws DatiNonValidiException {
        Aula aula = new Aula("A1", "Aula Magna", "Edificio E", 0, 100);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        LocalDate giorno = LocalDate.of(2026, 12, 14);
        Prenotazione prima = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi 1",
                giorno, LocalTime.of(9, 0), LocalTime.of(11, 0), null);
        Prenotazione seconda = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi 1",
                giorno.plusWeeks(1), LocalTime.of(9, 0), LocalTime.of(11, 0), null);
        conflitti = Arrays.asList(prima, seconda);
    }

    /**
     * getMessage restituisce il messaggio indicato.
     */
    @Test
    public void testGetMessage() {
        SovrapposizioneException e = new SovrapposizioneException(MESSAGGIO, conflitti);
        assertEquals(MESSAGGIO, e.getMessage());
    }

    /**
     * getConflitti restituisce le prenotazioni indicate, nello stesso ordine.
     */
    @Test
    public void testGetConflitti() {
        SovrapposizioneException e = new SovrapposizioneException(MESSAGGIO, conflitti);
        assertEquals(conflitti, e.getConflitti());
    }

    /**
     * Valore limite: un solo conflitto.
     */
    @Test
    public void testUnSoloConflitto() {
        List<Prenotazione> uno = conflitti.subList(0, 1);
        SovrapposizioneException e = new SovrapposizioneException(MESSAGGIO, uno);
        assertEquals(1, e.getConflitti().size());
    }

    /**
     * L'eccezione fa parte della gerarchia del dominio, così l'interfaccia
     * può gestire tutti gli errori con un solo catch.
     */
    @Test
    public void testGerarchia() {
        SovrapposizioneException e = new SovrapposizioneException(MESSAGGIO, conflitti);
        assertTrue(e instanceof ClassroomFlowException);
    }
}