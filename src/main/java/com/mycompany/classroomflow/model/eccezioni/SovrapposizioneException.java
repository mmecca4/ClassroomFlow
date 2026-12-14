/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model.eccezioni;

import com.mycompany.classroomflow.model.Prenotazione;
import java.util.List;

/**
 * @brief Segnala un conflitto tra prenotazioni per aula o per docente.
 *
 * Casi previsti: UC12 (6a), UC13 (7a), UC18. L'eccezione contiene le
 * prenotazioni in conflitto; per una prenotazione ricorrente sono elencate
 * in ordine cronologico (FI3.10), così l'interfaccia può mostrarle (IU5.2).
 *
 * @invariant conflitti non è null e non è vuota
 *
 * @author Maria Mecca
 */
public class SovrapposizioneException extends ClassroomFlowException {

    private static final long serialVersionUID = 1L;

    private List<Prenotazione> conflitti;

    /**
     * @brief Crea l'eccezione con messaggio e prenotazioni in conflitto.
     * @param[in] messaggio descrizione del conflitto
     * @param[in] conflitti prenotazioni in conflitto, in ordine cronologico
     * @pre  messaggio != null
     * @pre  conflitti != null && !conflitti.isEmpty()
     * @post getMessage() restituisce messaggio
     * @post getConflitti() restituisce le prenotazioni indicate
     */
    public SovrapposizioneException(String messaggio, List<Prenotazione> conflitti) {
        super(messaggio);
        this.conflitti = conflitti;
    }

    /**
     * @brief Restituisce le prenotazioni in conflitto.
     * @return le prenotazioni in conflitto, in ordine cronologico
     */
    public List<Prenotazione> getConflitti() {
        return conflitti;
    }
}
