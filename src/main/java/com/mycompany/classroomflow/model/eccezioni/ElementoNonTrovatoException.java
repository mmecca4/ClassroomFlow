/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model.eccezioni;

/**
 * @brief Segnala che l'aula o il docente richiesti non esistono.
 *
 * @invariant il messaggio indica l'elemento non trovato
 *
 * @author Michele Manganiello
 */
public class ElementoNonTrovatoException extends ClassroomFlowException {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione con il messaggio indicato.
     * @param[in] messaggio descrizione dell'elemento non trovato
     * @pre  messaggio != null
     * @post getMessage() restituisce messaggio
     */
    public ElementoNonTrovatoException(String messaggio) {
        super(messaggio);
    }
}