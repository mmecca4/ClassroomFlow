/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model.eccezioni;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unità della classe ArchivioException.
 *
 * Casi di test UTC10.1–UTC10.2, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Michele Manganiello
 */
public class ArchivioExceptionTest {

    private static final String MESSAGGIO = "Impossibile leggere il file dell'archivio";

    /**
     * @brief UTC10.1 Test ArchivioException – costruttore e getMessage.
     *
     * GetMessage restituisce il messaggio indicato.
     *
     * @par Test items
     * class ArchivioException, costruttore, getMessage
     * @par Input
     * new ArchivioException("Impossibile leggere il file dell'archivio")
     * @par Oracle
     * getMessage() restituisce lo stesso messaggio
     */
    @Test
    public void testGetMessage() {
        ArchivioException e = new ArchivioException(MESSAGGIO);
        assertEquals(MESSAGGIO, e.getMessage());
    }

    /**
     * @brief UTC10.2 Test ArchivioException – gerarchia delle eccezioni.
     *
     * L'eccezione fa parte della gerarchia del dominio, così l'interfaccia
     * può gestire tutti gli errori con un solo catch.
     *
     * @par Test items
     * class ArchivioException, ClassroomFlowException
     * @par Input
     * new ArchivioException("Impossibile leggere il file dell'archivio")
     * @par Oracle
     * l'eccezione è un'istanza di ClassroomFlowException
     */
    @Test
    public void testGerarchia() {
        ArchivioException e = new ArchivioException(MESSAGGIO);
        assertTrue(e instanceof ClassroomFlowException);
    }
}