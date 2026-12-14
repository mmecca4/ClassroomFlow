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
 *
 * Casi di test UTC9.1–UTC9.3, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Michele Manganiello
 */
public class OperazioneNonConsentitaExceptionTest {

    private static final String MESSAGGIO =
            "Impossibile eliminare l'aula: 3 prenotazioni future";

    /**
     * @brief UTC9.1 Test OperazioneNonConsentitaException – costruttore e getMessage.
     *
     * GetMessage restituisce il messaggio indicato.
     *
     * @par Test items
     * class OperazioneNonConsentitaException, costruttore, getMessage
     * @par Input
     * new OperazioneNonConsentitaException("Impossibile eliminare l'aula: 3 prenotazioni future", 3)
     * @par Oracle
     * getMessage() restituisce lo stesso messaggio
     */
    @Test
    public void testGetMessage() {
        OperazioneNonConsentitaException e =
                new OperazioneNonConsentitaException(MESSAGGIO, 3);
        assertEquals(MESSAGGIO, e.getMessage());
    }

    /**
     * @brief UTC9.2 Test OperazioneNonConsentitaException – gerarchia delle eccezioni.
     *
     * L'eccezione fa parte della gerarchia del dominio, così l'interfaccia
     * può gestire tutti gli errori con un solo catch.
     *
     * @par Test items
     * class OperazioneNonConsentitaException, ClassroomFlowException
     * @par Input
     * new OperazioneNonConsentitaException("Impossibile eliminare l'aula: 3 prenotazioni future", 3)
     * @par Oracle
     * l'eccezione è un'istanza di ClassroomFlowException
     */
    @Test
    public void testGerarchia() {
        OperazioneNonConsentitaException e =
                new OperazioneNonConsentitaException(MESSAGGIO, 3);
        assertTrue(e instanceof ClassroomFlowException);
    }

    /**
     * @brief UTC9.3 Test OperazioneNonConsentitaException – getNumeroPrenotazioni.
     *
     * GetNumeroPrenotazioni restituisce il numero indicato nel costruttore.
     *
     * @par Test items
     * class OperazioneNonConsentitaException, costruttore, getNumeroPrenotazioni
     * @par Input
     * new OperazioneNonConsentitaException("Impossibile eliminare l'aula: 3 prenotazioni future", 3)
     * @par Oracle
     * getNumeroPrenotazioni() == 3
     */
    @Test
    public void testGetNumeroPrenotazioni() {
        OperazioneNonConsentitaException e =
                new OperazioneNonConsentitaException(MESSAGGIO, 3);
        assertEquals(3, e.getNumeroPrenotazioni());
    }
}