package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Dipartimento;
import javafx.fxml.FXML;

/**
 * @brief Controller della schermata Aule (IU2).
 *
 * Gestisce la tabella delle aule (UC4), la ricerca (UC5) e l'eliminazione
 * (UC3); apre AulaFormController per l'inserimento e la modifica (UC1,
 * UC2). Non contiene regole di dominio: per ogni azione invoca un solo
 * metodo di Dipartimento e mostra gli errori con Messaggi.
 */
public class AuleController {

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
     * @brief Apre la finestra di inserimento di una nuova aula (UC1).
     * @pre setDipartimento è stato invocato.
     * @post Se l'inserimento riesce la tabella è aggiornata; altrimenti è
     *       mostrato il messaggio d'errore (IU5.1).
     */
    @FXML
    private void aggiungi() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Apre la finestra di modifica dell'aula selezionata (UC2).
     * @pre setDipartimento è stato invocato.
     * @post Se la modifica riesce la tabella è aggiornata; altrimenti è
     *       mostrato il messaggio d'errore (IU5.1).
     */
    @FXML
    private void modifica() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Elimina l'aula selezionata dopo la conferma (UC3).
     *
     * Prima controlla le prenotazioni future con
     * Dipartimento.contaPrenotazioniFuturePerAula; se non ce ne sono chiede
     * conferma con Messaggi.conferma mostrando l'aula (IU6, NF3).
     *
     * @pre setDipartimento è stato invocato.
     * @post Se l'Operatore conferma e l'eliminazione riesce, l'aula non è
     *       più in tabella; altrimenti è mostrato il messaggio d'errore.
     */
    @FXML
    private void elimina() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Cerca le aule per nome, codice o capienza minima (UC5).
     * @pre setDipartimento è stato invocato.
     * @post La tabella mostra i risultati oppure il messaggio "Nessuna aula
     *       trovata" (IU5.3); con il campo vuoto mostra tutte le aule.
     */
    @FXML
    private void cerca() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}