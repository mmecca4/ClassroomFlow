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
 *
 * Casi di test UTC7.1–UTC7.2, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Michele Manganiello
 */
public class ElementoDuplicatoExceptionTest {

    private static final String MESSAGGIO = "Esiste già un'aula con codice F1";

    /**
     * @brief UTC7.1 Test ElementoDuplicatoException – costruttore e getMessage.
     *
     * GetMessage restituisce il messaggio indicato, comprensivo del valore
     * duplicato.
     *
     * @par Test items
     * class ElementoDuplicatoException, costruttore, getMessage
     * @par Input
     * new ElementoDuplicatoException("Esiste già un'aula con codice F1")
     * @par Oracle
     * getMessage() restituisce lo stesso messaggio
     */
    @Test
    public void testGetMessage() {
        ElementoDuplicatoException e = new ElementoDuplicatoException(MESSAGGIO);
        assertEquals(MESSAGGIO, e.getMessage());
    }

    /**
     * @brief UTC7.2 Test ElementoDuplicatoException – gerarchia delle eccezioni.
     *
     * L'eccezione fa parte della gerarchia del dominio, così l'interfaccia
     * può gestire tutti gli errori con un solo catch.
     *
     * @par Test items
     * class ElementoDuplicatoException, ClassroomFlowException
     * @par Input
     * new ElementoDuplicatoException("Esiste già un'aula con codice F1")
     * @par Oracle
     * l'eccezione è un'istanza di ClassroomFlowException
     */
    @Test
    public void testGerarchia() {
        ElementoDuplicatoException e = new ElementoDuplicatoException(MESSAGGIO);
        assertTrue(e instanceof ClassroomFlowException);
    }
}