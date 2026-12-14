/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test di unità della classe Serie.
 *
 * Casi di test UTC2.1–UTC2.3, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Maria Mecca
 */
public class SerieTest {

    private static final int ID = 7;
    private static final LocalDate TERMINE = LocalDate.of(2026, 12, 18);

    private Serie serie;

    @BeforeEach
    public void setUp() {
        serie = new Serie(ID, TERMINE);
    }

    /**
     * @brief UTC2.1 Test Serie – costruttore e getId.
     *
     * Il costruttore memorizza l'identificativo indicato.
     *
     * @par Test items
     * class Serie, costruttore, getId
     * @par Input
     * Serie serie = new Serie(7, 18/12/2026);
     * @par Oracle
     * serie.getId() == 7
     */
    @Test
    public void testGetId() {
        assertEquals(ID, serie.getId());
    }

    /**
     * @brief UTC2.2 Test Serie – costruttore e getDataTermine.
     *
     * Il costruttore memorizza la data di termine indicata.
     *
     * @par Test items
     * class Serie, costruttore, getDataTermine
     * @par Input
     * Serie serie = new Serie(7, 18/12/2026);
     * @par Oracle
     * serie.getDataTermine() è 18/12/2026
     */
    @Test
    public void testGetDataTermine() {
        assertEquals(TERMINE, serie.getDataTermine());
    }

    /**
     * @brief UTC2.3 Test Serie – identificativo 0 (valore limite).
     *
     * Valore limite: l'identificativo 0 è ammesso (è il primo assegnato).
     *
     * @par Test items
     * class Serie, costruttore, getId
     * @par Input
     * Serie prima = new Serie(0, 18/12/2026);
     * @par Oracle
     * prima.getId() == 0
     */
    @Test
    public void testIdZero() {
        Serie prima = new Serie(0, TERMINE);
        assertEquals(0, prima.getId());
    }
}