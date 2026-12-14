
package com.mycompany.classroomflow.ui;

/**
 * @brief Scelta dell'Operatore nella cancellazione di un'occorrenza (IU4.3).
 *
 * Valore restituito da Messaggi.sceltaCancellazione quando la prenotazione
 * selezionata appartiene a una serie. Usare un enum invece di un intero o
 * di una stringa impedisce valori non previsti.
 *
 * @author Giuseppe La Verghetta
 */
public enum Scelta {
    /** Cancella solo l'occorrenza selezionata (UC16). */
    SOLO_QUESTA,
    /** Cancella l'occorrenza selezionata e tutte le successive della serie (UC17). */
    QUESTA_E_SUCCESSIVE,
    /** Non cancella nulla. */
    ANNULLA
}