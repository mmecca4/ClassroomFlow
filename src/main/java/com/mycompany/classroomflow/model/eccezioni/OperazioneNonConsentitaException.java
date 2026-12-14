/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model.eccezioni;

/**
 * @brief Segnala un'operazione vietata dalle regole del dominio.
 *
 * Caso previsto: eliminazione di un'aula o di un docente con prenotazioni
 * future (FI1.6, FI2.6). L'eccezione contiene il numero di prenotazioni
 * che impediscono l'operazione.
 *
 * @invariant numeroPrenotazioni >= 1
 *
 * @author Michele Manganiello
 */
public class OperazioneNonConsentitaException extends ClassroomFlowException {

    private static final long serialVersionUID = 1L;

    /** Numero di prenotazioni future che impediscono l'operazione (>= 1). */
    private final int numeroPrenotazioni;

    /**
     * @brief Crea l'eccezione con messaggio e numero di prenotazioni.
     * @param[in] messaggio          descrizione dell'operazione negata
     * @param[in] numeroPrenotazioni numero di prenotazioni future che la impediscono
     * @pre  messaggio != null
     * @pre  numeroPrenotazioni >= 1
     * @post getMessage() restituisce messaggio
     * @post getNumeroPrenotazioni() restituisce numeroPrenotazioni
     */
    public OperazioneNonConsentitaException(String messaggio, int numeroPrenotazioni) {
        super(messaggio);
        this.numeroPrenotazioni = numeroPrenotazioni;
    }

    /**
     * @brief Restituisce il numero di prenotazioni che impediscono l'operazione.
     * @return numero di prenotazioni future, maggiore o uguale a 1
     */
    public int getNumeroPrenotazioni() {
        return numeroPrenotazioni;
    }
}