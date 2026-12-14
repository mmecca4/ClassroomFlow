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
 *
 * Casi di test UTC12.1–UTC12.4, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Maria Mecca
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
     * @brief UTC12.1 Test SovrapposizioneException – costruttore e getMessage.
     *
     * GetMessage restituisce il messaggio indicato.
     *
     * @par Test items
     * class SovrapposizioneException, costruttore, getMessage
     * @par Input
     * - conflitti: due prenotazioni di Analisi 1 (aula A1, Mario Rossi, 9-11) il 14/12/2026 e il 21/12/2026
     * - new SovrapposizioneException("L'aula è già occupata in questo orario", conflitti)
     * @par Oracle
     * getMessage() restituisce lo stesso messaggio
     */
    @Test
    public void testGetMessage() {
        SovrapposizioneException e = new SovrapposizioneException(MESSAGGIO, conflitti);
        assertEquals(MESSAGGIO, e.getMessage());
    }

    /**
     * @brief UTC12.2 Test SovrapposizioneException – getConflitti.
     *
     * GetConflitti restituisce le prenotazioni indicate, nello stesso ordine.
     *
     * @par Test items
     * class SovrapposizioneException, costruttore, getConflitti
     * @par Input
     * - conflitti: due prenotazioni di Analisi 1 (aula A1, Mario Rossi, 9-11) il 14/12/2026 e il 21/12/2026
     * - new SovrapposizioneException(messaggio, conflitti)
     * @par Oracle
     * getConflitti() è uguale a conflitti, nello stesso ordine
     */
    @Test
    public void testGetConflitti() {
        SovrapposizioneException e = new SovrapposizioneException(MESSAGGIO, conflitti);
        assertEquals(conflitti, e.getConflitti());
    }

    /**
     * @brief UTC12.3 Test SovrapposizioneException – un solo conflitto (valore limite).
     *
     * Valore limite: un solo conflitto.
     *
     * @par Test items
     * class SovrapposizioneException, costruttore, getConflitti
     * @par Input
     * new SovrapposizioneException(messaggio, lista con la sola prenotazione del 14/12/2026)
     * @par Oracle
     * getConflitti().size() == 1
     */
    @Test
    public void testUnSoloConflitto() {
        List<Prenotazione> uno = conflitti.subList(0, 1);
        SovrapposizioneException e = new SovrapposizioneException(MESSAGGIO, uno);
        assertEquals(1, e.getConflitti().size());
    }

    /**
     * @brief UTC12.4 Test SovrapposizioneException – gerarchia delle eccezioni.
     *
     * L'eccezione fa parte della gerarchia del dominio, così l'interfaccia
     * può gestire tutti gli errori con un solo catch.
     *
     * @par Test items
     * class SovrapposizioneException, ClassroomFlowException
     * @par Input
     * new SovrapposizioneException(messaggio, conflitti)
     * @par Oracle
     * l'eccezione è un'istanza di ClassroomFlowException
     */
    @Test
    public void testGerarchia() {
        SovrapposizioneException e = new SovrapposizioneException(MESSAGGIO, conflitti);
        assertTrue(e instanceof ClassroomFlowException);
    }
}