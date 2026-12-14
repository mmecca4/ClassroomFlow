package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Dipartimento;
import java.io.IOException;
import java.net.URL;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * @brief Gestisce il passaggio tra le schermate principali.
 *
 * Carica la vista FXML della schermata richiesta, la mostra nella finestra
 * principale e consegna al controller il riferimento al Dipartimento.
 * È l'unico punto in cui il Dipartimento viene passato ai controller: non
 * esistono variabili statiche condivise.
 *
 * Le viste FXML e il foglio di stile si trovano nella cartella
 * src/main/resources/com/mycompany/classroomflow/ui/. Le schermate delle
 * tre aree hanno in alto una barra con il pulsante "Home".
 *
 * @invariant stage e dipartimento sono diversi da null.
 *
 * @author Giuseppe La Verghetta
 */
public class Navigatore {

    /** Nome del foglio di stile comune a tutte le finestre. */
    private static final String FOGLIO_DI_STILE = "stile.css";

    /** Dimensioni iniziali della finestra principale. */
    private static final double LARGHEZZA = 1000;
    private static final double ALTEZZA = 650;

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
        assert stage != null && dipartimento != null : "precondizione violata";
        this.stage = stage;
        this.dipartimento = dipartimento;
    }

    /**
     * @brief Mostra la Home Page (IU1).
     * @pre Nessuna.
     * @post La finestra principale mostra la Home Page.
     */
    public void mostraHome() {
        FXMLLoader loader = caricaVista("Home.fxml");
        HomeController controller = loader.getController();
        controller.setNavigatore(this);
        mostra(loader.getRoot(), "Classroom Flow");
    }

    /**
     * @brief Mostra la schermata delle aule (IU2).
     * @pre Nessuna.
     * @post La finestra principale mostra la schermata Aule e il suo
     *       controller ha ricevuto il Dipartimento.
     */
    public void mostraAule() {
        FXMLLoader loader = caricaVista("Aule.fxml");
        AuleController controller = loader.getController();
        controller.setDipartimento(dipartimento);
        mostraArea(loader.getRoot(), "Aule");
    }

    /**
     * @brief Mostra la schermata dei docenti (IU3).
     * @pre Nessuna.
     * @post La finestra principale mostra la schermata Docenti e il suo
     *       controller ha ricevuto il Dipartimento.
     */
    public void mostraDocenti() {
        FXMLLoader loader = caricaVista("Docenti.fxml");
        DocentiController controller = loader.getController();
        controller.setDipartimento(dipartimento);
        mostraArea(loader.getRoot(), "Docenti");
    }

    /**
     * @brief Mostra la schermata delle prenotazioni (IU4).
     * @pre Nessuna.
     * @post La finestra principale mostra la schermata Prenotazioni e il
     *       suo controller ha ricevuto il Dipartimento.
     */
    public void mostraPrenotazioni() {
        FXMLLoader loader = caricaVista("Prenotazioni.fxml");
        PrenotazioniController controller = loader.getController();
        controller.setDipartimento(dipartimento);
        mostraArea(loader.getRoot(), "Prenotazioni");
    }

    /**
     * @brief Aggiunge il foglio di stile comune a una scena.
     *
     * Usato anche dai controller che aprono finestre secondarie (ad
     * esempio il form di un'aula), così tutte le finestre hanno lo stesso
     * aspetto.
     *
     * @param[in] scena scena a cui applicare lo stile
     * @pre scena != null
     * @post Se il foglio di stile esiste, la scena lo usa.
     */
    static void applicaStile(Scene scena) {
        URL stile = Navigatore.class.getResource(FOGLIO_DI_STILE);
        if (stile != null) {
            scena.getStylesheets().add(stile.toExternalForm());
        }
    }

    /**
     * @brief Carica una vista FXML della cartella delle risorse del package ui.
     * @param[in] nomeFile nome del file FXML, ad esempio "Aule.fxml"
     * @return il loader, già usato: getRoot() e getController() sono pronti
     * @throws IllegalStateException se il file non esiste o non è valido;
     *         è un errore di programmazione, non un errore dell'Operatore
     */
    private FXMLLoader caricaVista(String nomeFile) {
        URL posizione = Navigatore.class.getResource(nomeFile);
        if (posizione == null) {
            throw new IllegalStateException("Vista non trovata: " + nomeFile);
        }
        FXMLLoader loader = new FXMLLoader(posizione);
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile caricare la vista " + nomeFile, e);
        }
        return loader;
    }

    /**
     * @brief Mostra la schermata di un'area con la barra di navigazione.
     * @param[in] contenuto radice della vista caricata
     * @param[in] titolo nome dell'area, mostrato nella barra e nel titolo
     */
    private void mostraArea(Parent contenuto, String titolo) {
        Button home = new Button("← Home");
        home.setOnAction(evento -> mostraHome());

        Label etichetta = new Label(titolo);
        etichetta.getStyleClass().add("titolo-area");

        HBox barra = new HBox(16, home, etichetta);
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setPadding(new Insets(10, 16, 10, 16));
        barra.getStyleClass().add("barra-navigazione");

        BorderPane radice = new BorderPane(contenuto);
        radice.setTop(barra);
        mostra(radice, "Classroom Flow – " + titolo);
    }

    /**
     * @brief Mette una radice nella finestra principale.
     *
     * La prima volta crea la scena; le volte successive sostituisce solo
     * la radice, così la finestra mantiene dimensione e posizione.
     *
     * @param[in] radice contenuto da mostrare
     * @param[in] titolo titolo della finestra
     */
    private void mostra(Parent radice, String titolo) {
        if (stage.getScene() == null) {
            Scene scena = new Scene(radice, LARGHEZZA, ALTEZZA);
            applicaStile(scena);
            stage.setScene(scena);
        } else {
            stage.getScene().setRoot(radice);
        }
        stage.setTitle(titolo);
        stage.show();
    }
}