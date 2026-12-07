package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Dipartimento;
import javafx.fxml.FXML;

/**
 * @brief Controller della schermata Prenotazioni (IU4, IU4.3).
 *
 * Gestisce la tabella di tutte le prenotazioni, comprese le passate
 * (UC14), i due filtri combinati per aula e per docente (UC15) e la
 * cancellazione (UC16, UC17). Apre NuovaPrenotazioneController (UC12,
 * UC13) e AuleLibereController (UC11).
 */
public class PrenotazioniController {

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
     * @brief Apre la finestra Nuova prenotazione (UC12, UC13).
     * @pre setDipartimento è stato invocato.
     * @post Se l'inserimento riesce la tabella è aggiornata.
     */
    @FXML
    private void nuova() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Apre la finestra Cerca aule libere (UC11).
     * @pre setDipartimento è stato invocato.
     * @post I dati non sono modificati.
     */
    @FXML
    private void cercaAuleLibere() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Cancella la prenotazione selezionata (UC16, UC17).
     *
     * Se la prenotazione appartiene a una serie usa
     * Dipartimento.contaOccorrenzeDa e Messaggi.sceltaCancellazione (IU4.3);
     * altrimenti chiede una semplice conferma con Messaggi.conferma (IU6).
     *
     * @pre setDipartimento è stato invocato.
     * @post Con SOLO_QUESTA è cancellata solo la prenotazione selezionata;
     *       con QUESTA_E_SUCCESSIVE anche le occorrenze successive della
     *       serie; con ANNULLA non cambia nulla. La tabella è aggiornata.
     */
    @FXML
    private void cancella() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Applica i filtri per aula e per docente (UC15).
     *
     * Invoca Dipartimento.filtraPrenotazioni; la voce "Tutte le aule" o
     * "Tutti i docenti" corrisponde a null, cioè nessun filtro.
     *
     * @pre setDipartimento è stato invocato.
     * @post La tabella mostra le prenotazioni che soddisfano entrambi i
     *       filtri oppure il messaggio di elenco vuoto (IU5.3).
     */
    @FXML
    private void filtra() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}