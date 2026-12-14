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
 *
 * Casi di test UTC1.1–UTC1.3, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Maria Mecca
 */
public class TipoAttivitaTest {

    /**
     * @brief UTC1.1 Test TipoAttivita – values.
     *
     * L'elenco dei tipi è chiuso e contiene esattamente i quattro valori di ED3.3,
     * nell'ordine in cui sono dichiarati.
     *
     * @par Test items
     * enum TipoAttivita, values
     * @par Input
     * TipoAttivita.values()
     * @par Oracle
     * l'array è {LEZIONE, ESAME, SEMINARIO, ALTRO}, in questo ordine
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
     * @brief UTC1.2 Test TipoAttivita – valueOf.
     *
     * ValueOf restituisce la costante corrispondente al nome.
     *
     * @par Test items
     * enum TipoAttivita, valueOf
     * @par Input
     * TipoAttivita.valueOf("ESAME")
     * @par Oracle
     * il risultato è TipoAttivita.ESAME
     */
    @Test
    public void testValueOf() {
        assertEquals(TipoAttivita.ESAME, TipoAttivita.valueOf("ESAME"));
    }

    /**
     * @brief UTC1.3 Test TipoAttivita – valueOf con nome non previsto.
     *
     * Caso speciale: un nome non previsto non corrisponde a nessun tipo.
     *
     * @par Test items
     * enum TipoAttivita, valueOf
     * @par Input
     * TipoAttivita.valueOf("LABORATORIO")
     * @par Oracle
     * viene sollevata IllegalArgumentException
     */
    @Test
    public void testValueOfNonValido() {
        assertThrows(IllegalArgumentException.class, () -> TipoAttivita.valueOf("LABORATORIO"));
    }
}