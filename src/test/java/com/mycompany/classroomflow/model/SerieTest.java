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
     * Il costruttore memorizza l'identificativo indicato.
     */
    @Test
    public void testGetId() {
        assertEquals(ID, serie.getId());
    }

    /**
     * Il costruttore memorizza la data di termine indicata.
     */
    @Test
    public void testGetDataTermine() {
        assertEquals(TERMINE, serie.getDataTermine());
    }

    /**
     * Valore limite: l'identificativo 0 è ammesso (è il primo assegnato).
     */
    @Test
    public void testIdZero() {
        Serie prima = new Serie(0, TERMINE);
        assertEquals(0, prima.getId());
    }
}