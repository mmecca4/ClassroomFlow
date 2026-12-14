/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model.eccezioni;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unità della classe DatiNonValidiException.
 *
 * Casi di test UTC6.1–UTC6.2, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Michele Manganiello
 */
public class DatiNonValidiExceptionTest {

    private static final String MESSAGGIO =
            "La capienza deve essere un numero intero maggiore di 0";

    /**
     * @brief UTC6.1 Test DatiNonValidiException – costruttore e getMessage.
     *
     * GetMessage restituisce il messaggio indicato.
     *
     * @par Test items
     * class DatiNonValidiException, costruttore, getMessage
     * @par Input
     * new DatiNonValidiException("La capienza deve essere un numero intero maggiore di 0")
     * @par Oracle
     * getMessage() restituisce lo stesso messaggio
     */
    @Test
    public void testGetMessage() {
        DatiNonValidiException e = new DatiNonValidiException(MESSAGGIO);
        assertEquals(MESSAGGIO, e.getMessage());
    }

    /**
     * @brief UTC6.2 Test DatiNonValidiException – gerarchia delle eccezioni.
     *
     * L'eccezione fa parte della gerarchia del dominio, così l'interfaccia
     * può gestire tutti gli errori con un solo catch.
     *
     * @par Test items
     * class DatiNonValidiException, ClassroomFlowException
     * @par Input
     * new DatiNonValidiException("La capienza deve essere un numero intero maggiore di 0")
     * @par Oracle
     * l'eccezione è un'istanza di ClassroomFlowException
     */
    @Test
    public void testGerarchia() {
        DatiNonValidiException e = new DatiNonValidiException(MESSAGGIO);
        assertTrue(e instanceof ClassroomFlowException);
    }
}