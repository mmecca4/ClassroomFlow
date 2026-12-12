/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model.eccezioni;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unità della classe ElementoNonTrovatoException.
 */
public class ElementoNonTrovatoExceptionTest {

    private static final String MESSAGGIO = "Nessuna aula con codice Z9";

    /**
     * getMessage restituisce il messaggio indicato, comprensivo
     * dell'elemento non trovato.
     */
    @Test
    public void testGetMessage() {
        ElementoNonTrovatoException e = new ElementoNonTrovatoException(MESSAGGIO);
        assertEquals(MESSAGGIO, e.getMessage());
    }

    /**
     * L'eccezione fa parte della gerarchia del dominio, così l'interfaccia
     * può gestire tutti gli errori con un solo catch.
     */
    @Test
    public void testGerarchia() {
        ElementoNonTrovatoException e = new ElementoNonTrovatoException(MESSAGGIO);
        assertTrue(e instanceof ClassroomFlowException);
    }
}