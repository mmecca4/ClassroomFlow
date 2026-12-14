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
 *
 * Casi di test UTC8.1–UTC8.2, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Michele Manganiello
 */
public class ElementoNonTrovatoExceptionTest {

    private static final String MESSAGGIO = "Nessuna aula con codice Z9";

    /**
     * @brief UTC8.1 Test ElementoNonTrovatoException – costruttore e getMessage.
     *
     * GetMessage restituisce il messaggio indicato, comprensivo
     * dell'elemento non trovato.
     *
     * @par Test items
     * class ElementoNonTrovatoException, costruttore, getMessage
     * @par Input
     * new ElementoNonTrovatoException("Nessuna aula con codice Z9")
     * @par Oracle
     * getMessage() restituisce lo stesso messaggio
     */
    @Test
    public void testGetMessage() {
        ElementoNonTrovatoException e = new ElementoNonTrovatoException(MESSAGGIO);
        assertEquals(MESSAGGIO, e.getMessage());
    }

    /**
     * @brief UTC8.2 Test ElementoNonTrovatoException – gerarchia delle eccezioni.
     *
     * L'eccezione fa parte della gerarchia del dominio, così l'interfaccia
     * può gestire tutti gli errori con un solo catch.
     *
     * @par Test items
     * class ElementoNonTrovatoException, ClassroomFlowException
     * @par Input
     * new ElementoNonTrovatoException("Nessuna aula con codice Z9")
     * @par Oracle
     * l'eccezione è un'istanza di ClassroomFlowException
     */
    @Test
    public void testGerarchia() {
        ElementoNonTrovatoException e = new ElementoNonTrovatoException(MESSAGGIO);
        assertTrue(e instanceof ClassroomFlowException);
    }
}