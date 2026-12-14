/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model.eccezioni;

/**
 * @brief Segnala un campo vuoto o un valore che viola un vincolo.
 *
 * Esempi: capienza minore o uguale a 0, capienza minima non valida,
 * email non valida, ora di fine non successiva all'inizio, data di termine
 * precedente alla data iniziale.
 *
 * @invariant il messaggio indica il campo errato e il vincolo da rispettare
 *
 * @author Michele Manganiello
 */
public class DatiNonValidiException extends ClassroomFlowException {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione con il messaggio indicato.
     * @param[in] messaggio campo errato e vincolo da rispettare
     * @pre  messaggio != null
     * @post getMessage() restituisce messaggio
     */
    public DatiNonValidiException(String messaggio) {
        super(messaggio);
    }
}