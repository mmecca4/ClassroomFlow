package com.mycompany.classroomflow.ui;

import javafx.fxml.FXML;

/**
 * @brief Controller della Home Page (IU1).
 *
 * Ogni pulsante della Home Page corrisponde a un metodo che chiede al
 * Navigatore di mostrare l'area scelta. Non dipende dal modello.
 */
public class HomeController {

    private Navigatore navigatore;

    /**
     * @brief Riceve il Navigatore che mostra le altre schermate.
     * @param[in] n navigatore dell'applicazione
     * @pre n != null
     * @post I pulsanti della Home Page usano n per cambiare schermata.
     */
    public void setNavigatore(Navigatore n) {
        assert n != null : "precondizione violata";
        this.navigatore = n;
    }

    /**
     * @brief Apre la schermata delle aule (pulsante "Aule").
     * @pre setNavigatore è stato invocato.
     * @post È mostrata la schermata Aule (IU2).
     */
    @FXML
    private void apriAule() {
        navigatore.mostraAule();
    }

    /**
     * @brief Apre la schermata dei docenti (pulsante "Docenti").
     * @pre setNavigatore è stato invocato.
     * @post È mostrata la schermata Docenti (IU3).
     */
    @FXML
    private void apriDocenti() {
        navigatore.mostraDocenti();
    }

    /**
     * @brief Apre la schermata delle prenotazioni (pulsante "Prenotazioni").
     * @pre setNavigatore è stato invocato.
     * @post È mostrata la schermata Prenotazioni (IU4).
     */
    @FXML
    private void apriPrenotazioni() {
        navigatore.mostraPrenotazioni();
    }
}