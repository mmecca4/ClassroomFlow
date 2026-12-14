/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

/**
 * @brief Tipo di attività svolta in una prenotazione.
 *
 * Elenco chiuso dei tipi previsti da ED3.3: usare un enum invece di una
 * stringa impedisce valori non previsti.
 *
 * @author Maria Mecca
 */
public enum TipoAttivita {
    /** Lezione di un insegnamento. */
    LEZIONE,
    /** Esame o prova scritta/orale. */
    ESAME,
    /** Seminario. */
    SEMINARIO,
    /** Qualsiasi altra attività. */
    ALTRO
}
