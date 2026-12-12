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
 */
public class DatiNonValidiExceptionTest {

    private static final String MESSAGGIO =
            "La capienza deve essere un numero intero maggiore di 0";

    /**
     * getMessage restituisce il messaggio indicato.
     */
    @Test
    public void testGetMessage() {
        DatiNonValidiException e = new DatiNonValidiException(MESSAGGIO);
        assertEquals(MESSAGGIO, e.getMessage());
    }

    /**
     * L'eccezione fa parte della gerarchia del dominio, così l'interfaccia
     * può gestire tutti gli errori con un solo catch.
     */
    @Test
    public void testGerarchia() {
        DatiNonValidiException e = new DatiNonValidiException(MESSAGGIO);
        assertTrue(e instanceof ClassroomFlowException);
    }
}