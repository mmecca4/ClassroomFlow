/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model.eccezioni;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unità della classe ElementoDuplicatoException.
 */
public class ElementoDuplicatoExceptionTest {

    private static final String MESSAGGIO = "Esiste già un'aula con codice F1";

    /**
     * getMessage restituisce il messaggio indicato, comprensivo del valore
     * duplicato.
     */
    @Test
    public void testGetMessage() {
        ElementoDuplicatoException e = new ElementoDuplicatoException(MESSAGGIO);
        assertEquals(MESSAGGIO, e.getMessage());
    }

    /**
     * L'eccezione fa parte della gerarchia del dominio, così l'interfaccia
     * può gestire tutti gli errori con un solo catch.
     */
    @Test
    public void testGerarchia() {
        ElementoDuplicatoException e = new ElementoDuplicatoException(MESSAGGIO);
        assertTrue(e instanceof ClassroomFlowException);
    }
}