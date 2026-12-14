/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model.eccezioni;

/**
 * @brief Segnala che un codice aula o un'email sono già presenti.
 *
 * Il confronto non distingue maiuscole e minuscole (FI1.2, FI2.2).
 *
 * @invariant il messaggio indica il valore duplicato
 *
 * @author Michele Manganiello
 */
public class ElementoDuplicatoException extends ClassroomFlowException {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione con il messaggio indicato.
     * @param[in] messaggio descrizione del valore duplicato
     * @pre  messaggio != null
     * @post getMessage() restituisce messaggio
     */
    public ElementoDuplicatoException(String messaggio) {
        super(messaggio);
    }
}