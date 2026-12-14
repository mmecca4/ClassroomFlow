package com.mycompany.classroomflow.ui;

import java.net.URL;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * @brief Controller della Home Page (IU1).
 *
 * Ogni pulsante della Home Page corrisponde a un metodo che chiede al
 * Navigatore di mostrare l'area scelta. Non dipende dal modello. Carica
 * anche il logo mostrato in cima alla schermata iniziale.
 *
 * @author Giuseppe La Verghetta
 * @author Maria Mecca
 */
public class HomeController {

    private Navigatore navigatore;

    /**
     * @brief Logo dell'applicazione, mostrato nella Home Page.
     */
    @FXML
    private ImageView logo;

    /**
     * @brief Carica il logo della Home Page.
     *
     * È invocato automaticamente da FXMLLoader dopo aver collegato i campi
     * dell'FXML. Il file logo.png si trova nella stessa cartella delle
     * viste. Se la risorsa manca, la schermata funziona comunque senza
     * logo.
     *
     * @pre I campi dell'FXML sono stati collegati dall'FXMLLoader.
     * @post Il logo mostra l'immagine con le proporzioni originali e una
     *       risoluzione adeguata anche ai display ad alta densità.
     */
    @FXML
    private void initialize() {
        URL risorsa = HomeController.class.getResource("logo.png");
        if (risorsa == null) {
            return;
        }
        // 360x240 è il doppio della dimensione mostrata (180x120):
        // l'immagine resta nitida anche sui display Retina.
        Image immagine = new Image(risorsa.toExternalForm(), 360, 240, true, true);
        logo.setImage(immagine);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);
    }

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