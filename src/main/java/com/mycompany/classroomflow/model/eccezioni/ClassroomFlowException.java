/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model.eccezioni;

/**
 * @brief Radice della gerarchia delle eccezioni di ClassroomFlow.
 *
 * Le violazioni delle regole del dominio sono comunicate con eccezioni
 * controllate, tutte sottoclassi di questa classe. Il messaggio descrive
 * l'errore in modo che l'interfaccia possa mostrarlo direttamente (IU5.1).
 *
 * @invariant il messaggio non è null
 *
 * @author Michele Manganiello
 */
public abstract class ClassroomFlowException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea un'eccezione con il messaggio indicato.
     * @param[in] messaggio descrizione dell'errore
     * @pre  messaggio != null
     * @post getMessage() restituisce messaggio
     */
    public ClassroomFlowException(String messaggio) {
        super(messaggio);
    }
}