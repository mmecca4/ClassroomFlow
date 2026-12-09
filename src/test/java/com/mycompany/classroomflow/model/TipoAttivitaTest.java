/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unità dell'enumerazione TipoAttivita.
 */
public class TipoAttivitaTest {

    /**
     * L'elenco dei tipi è chiuso e contiene esattamente i quattro valori di ED3.3,
     * nell'ordine in cui sono dichiarati.
     */
    @Test
    public void testValori() {
        TipoAttivita[] attesi = {
            TipoAttivita.LEZIONE, TipoAttivita.ESAME,
            TipoAttivita.SEMINARIO, TipoAttivita.ALTRO
        };
        assertArrayEquals(attesi, TipoAttivita.values());
    }

    /**
     * valueOf restituisce la costante corrispondente al nome.
     */
    @Test
    public void testValueOf() {
        assertEquals(TipoAttivita.ESAME, TipoAttivita.valueOf("ESAME"));
    }

    /**
     * Caso speciale: un nome non previsto non corrisponde a nessun tipo.
     */
    @Test
    public void testValueOfNonValido() {
        assertThrows(IllegalArgumentException.class, () -> TipoAttivita.valueOf("LABORATORIO"));
    }
}