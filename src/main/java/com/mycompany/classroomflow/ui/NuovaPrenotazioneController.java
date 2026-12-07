package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Dipartimento;
import javafx.fxml.FXML;

/**
 * @brief Controller della finestra Nuova prenotazione (IU4.1).
 *
 * La casella "Ricorrenza settimanale" distingue i due casi d'uso: se non
 * è attiva la conferma esegue UC12, se è attiva compare la data di termine
 * e la conferma esegue UC13. Le sovrapposizioni (UC18) sono verificate dal
 * modello.
 */
public class NuovaPrenotazioneController {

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
     * @brief Inserisce la prenotazione con i dati inseriti (UC12 o UC13).
     *
     * Invoca Dipartimento.prenotaSingola oppure, se la ricorrenza è attiva,
     * Dipartimento.prenotaRicorrente. Sono ammesse anche date passate
     * (FI3.6).
     *
     * @pre setDipartimento è stato invocato.
     * @post Se l'inserimento riesce la finestra si chiude; altrimenti resta
     *       aperta ed è mostrato il messaggio d'errore o le prenotazioni in
     *       conflitto (IU5.1, IU5.2).
     */
    @FXML
    private void conferma() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Chiude la finestra senza inserire nulla.
     * @pre Nessuna.
     * @post La finestra è chiusa e i dati non sono modificati.
     */
    @FXML
    private void annulla() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}