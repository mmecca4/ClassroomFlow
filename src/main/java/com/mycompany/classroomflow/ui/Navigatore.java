package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Dipartimento;
import javafx.stage.Stage;

/**
 * @brief Gestisce il passaggio tra le schermate principali.
 *
 * Carica la vista FXML della schermata richiesta, la mostra nella finestra
 * principale e consegna al controller il riferimento al Dipartimento.
 * È l'unico punto in cui il Dipartimento viene passato ai controller: non
 * esistono variabili statiche condivise.
 *
 * @invariant stage e dipartimento sono diversi da null.
 */
public class Navigatore {

    private final Stage stage;
    private final Dipartimento dipartimento;

    /**
     * @brief Crea il navigatore per la finestra principale.
     * @param[in] stage finestra principale dell'applicazione
     * @param[in] dipartimento modello da consegnare ai controller
     * @pre stage != null && dipartimento != null
     * @post Nessuna schermata è ancora mostrata.
     */
    public Navigatore(Stage stage, Dipartimento dipartimento) {
        this.stage = stage;
        this.dipartimento = dipartimento;
    }

    /**
     * @brief Mostra la Home Page (IU1).
     * @pre Nessuna.
     * @post La finestra principale mostra la Home Page.
     */
    public void mostraHome() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Mostra la schermata delle aule (IU2).
     * @pre Nessuna.
     * @post La finestra principale mostra la schermata Aule e il suo
     *       controller ha ricevuto il Dipartimento.
     */
    public void mostraAule() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Mostra la schermata dei docenti (IU3).
     * @pre Nessuna.
     * @post La finestra principale mostra la schermata Docenti e il suo
     *       controller ha ricevuto il Dipartimento.
     */
    public void mostraDocenti() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Mostra la schermata delle prenotazioni (IU4).
     * @pre Nessuna.
     * @post La finestra principale mostra la schermata Prenotazioni e il
     *       suo controller ha ricevuto il Dipartimento.
     */
    public void mostraPrenotazioni() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}