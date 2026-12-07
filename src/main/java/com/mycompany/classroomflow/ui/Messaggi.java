package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Prenotazione;

/**
 * @brief Finestre di dialogo usate da tutti i controller.
 *
 * Raccoglie in un solo punto i messaggi d'errore (IU5.1, IU5.2), le
 * conferme prima delle cancellazioni (IU6, NF3) e la scelta a tre opzioni
 * per le occorrenze di una serie (IU4.3), così lo stesso codice non è
 * ripetuto in ogni controller (DRY). La classe non ha stato: tutti i
 * metodi sono statici.
 */
public final class Messaggi {

    /**
     * @brief Costruttore privato: la classe contiene solo metodi statici e
     *        non va istanziata.
     */
    private Messaggi() {
    }

    /**
     * @brief Mostra una finestra di errore con il testo indicato (IU5.1, IU5.2).
     *
     * Di solito il testo è il messaggio di un'eccezione sollevata dal
     * modello, che indica il campo errato e il vincolo da rispettare oppure
     * la prenotazione in conflitto.
     *
     * @param[in] testo testo da mostrare
     * @pre testo != null
     * @post La finestra è stata mostrata e chiusa dall'Operatore; i dati non
     *       sono modificati.
     */
    public static void errore(String testo) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Chiede conferma prima di una cancellazione (IU6, NF3).
     * @param[in] elemento descrizione dell'elemento da cancellare, mostrata
     *            all'Operatore (ad esempio "F1 - Aula F1")
     * @pre elemento != null
     * @post I dati non sono modificati.
     * @return true se l'Operatore conferma, false se annulla o chiude la
     *         finestra
     */
    public static boolean conferma(String elemento) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Chiede come cancellare un'occorrenza di una serie (IU4.3).
     *
     * Mostra la prenotazione e tre scelte: "Solo questa occorrenza",
     * "Questa e le successive" con il numero di occorrenze che verranno
     * cancellate, e "Annulla". La scelta vale come conferma: UC17 non chiede
     * una seconda conferma.
     *
     * @param[in] p occorrenza selezionata
     * @param[in] n numero di occorrenze che "Questa e le successive"
     *            cancellerebbe (Dipartimento.contaOccorrenzeDa)
     * @pre p != null && n >= 1
     * @post I dati non sono modificati.
     * @return la scelta dell'Operatore; ANNULLA se chiude la finestra
     */
    public static Scelta sceltaCancellazione(Prenotazione p, int n) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}