package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Dipartimento;
import javafx.fxml.FXML;

/**
 * @brief Controller della finestra Cerca aule libere (IU4.2).
 *
 * L'Operatore indica data, orario e, facoltativamente, la capienza
 * minima; la tabella mostra le aule libere per l'intera fascia (UC11).
 */
public class AuleLibereController {

    private Dipartimento dipartimento;

    /**
     * @brief Riceve il Dipartimento da PrenotazioniController.
     * @param[in] d modello dell'applicazione
     * @pre d != null
     * @post Il controller usa d per tutte le operazioni.
     */
    public void setDipartimento(Dipartimento d) {
        this.dipartimento = d;
    }

    /**
     * @brief Cerca le aule libere nella fascia indicata (UC11).
     *
     * Invoca Dipartimento.auleLibere.
     *
     * @pre setDipartimento è stato invocato.
     * @post La tabella mostra le aule libere oppure il messaggio "Nessuna
     *       aula disponibile nella fascia indicata" (IU5.3); se i dati non
     *       sono validi è mostrato il messaggio d'errore (IU5.1). I dati non
     *       sono modificati.
     */
    @FXML
    private void cerca() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Chiude la finestra.
     * @pre Nessuna.
     * @post La finestra è chiusa.
     */
    @FXML
    private void chiudi() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}