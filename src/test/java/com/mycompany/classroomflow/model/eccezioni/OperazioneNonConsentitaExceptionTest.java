/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model.eccezioni;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unità della classe OperazioneNonConsentitaException.
 */
public class OperazioneNonConsentitaExceptionTest {

    private static final String MESSAGGIO =
            "Impossibile eliminare l'aula: 3 prenotazioni future";

    /**
     * getMessage restituisce il messaggio indicato.
     */
    @Test
    public void testGetMessage() {
        OperazioneNonConsentitaException e =
                new OperazioneNonConsentitaException(MESSAGGIO, 3);
        assertEquals(MESSAGGIO, e.getMessage());
    }

    /**
     * L'eccezione fa parte della gerarchia del dominio, così l'interfaccia
     * può gestire tutti gli errori con un solo catch.
     */
    @Test
    public void testGerarchia() {
        OperazioneNonConsentitaException e =
                new OperazioneNonConsentitaException(MESSAGGIO, 3);
        assertTrue(e instanceof ClassroomFlowException);
    }

    /**
     * getNumeroPrenotazioni restituisce il numero indicato nel costruttore.
     */
    @Test
    public void testGetNumeroPrenotazioni() {
        OperazioneNonConsentitaException e =
                new OperazioneNonConsentitaException(MESSAGGIO, 3);
        assertEquals(3, e.getNumeroPrenotazioni());
    }
}