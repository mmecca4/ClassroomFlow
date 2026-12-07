package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Dipartimento;
import javafx.fxml.FXML;

/**
 * @brief Controller della schermata Docenti (IU3).
 *
 * Gestisce la tabella dei docenti (UC9), la ricerca (UC10) e
 * l'eliminazione (UC8); apre DocenteFormController per l'inserimento e la
 * modifica (UC6, UC7). Non contiene regole di dominio: per ogni azione
 * invoca un solo metodo di Dipartimento e mostra gli errori con Messaggi.
 */
public class DocentiController {

    private Dipartimento dipartimento;

    /**
     * @brief Riceve il Dipartimento dal Navigatore.
     * @param[in] d modello dell'applicazione
     * @pre d != null
     * @post Il controller usa d per tutte le operazioni.
     */
    public void setDipartimento(Dipartimento d) {
        this.dipartimento = d;
    }

    /**
     * @brief Apre la finestra di inserimento di un nuovo docente (UC6).
     * @pre setDipartimento è stato invocato.
     * @post Se l'inserimento riesce la tabella è aggiornata; altrimenti è
     *       mostrato il messaggio d'errore (IU5.1).
     */
    @FXML
    private void aggiungi() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Apre la finestra di modifica del docente selezionato (UC7).
     * @pre setDipartimento è stato invocato.
     * @post Se la modifica riesce la tabella è aggiornata; altrimenti è
     *       mostrato il messaggio d'errore (IU5.1).
     */
    @FXML
    private void modifica() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Elimina il docente selezionato dopo la conferma (UC8).
     *
     * Prima controlla le prenotazioni future con
     * Dipartimento.contaPrenotazioniFuturePerDocente; se non ce ne sono
     * chiede conferma con Messaggi.conferma mostrando il docente (IU6, NF3).
     *
     * @pre setDipartimento è stato invocato.
     * @post Se l'Operatore conferma e l'eliminazione riesce, il docente non
     *       è più in tabella; altrimenti è mostrato il messaggio d'errore.
     */
    @FXML
    private void elimina() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Cerca i docenti per cognome o per email (UC10).
     * @pre setDipartimento è stato invocato.
     * @post La tabella mostra i risultati oppure il messaggio "Nessun
     *       docente trovato" (IU5.3); con il campo vuoto mostra tutti i
     *       docenti.
     */
    @FXML
    private void cerca() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}