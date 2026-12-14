package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Dipartimento;
import com.mycompany.classroomflow.model.eccezioni.ArchivioException;
import com.mycompany.classroomflow.persistence.ArchivioFile;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * @brief Classe di avvio dell'applicazione Classroom Flow (UC0).
 *
 * start crea l'ArchivioFile, carica il Dipartimento con
 * Dipartimento.carica, crea il Navigatore e mostra la Home Page (IU1).
 * Se l'archivio è danneggiato o illeggibile mostra un messaggio d'errore
 * con il percorso del file e chiude l'applicazione con Platform.exit(),
 * senza modificare il file (NF5).
 *
 * @author Giuseppe La Verghetta
 * @author Dario Zinno
 * @author Maria Mecca
 */
public class App extends Application {

    /**
     * Percorso del file dell'archivio: classroomflow.dat nella cartella
     * dell'utente. Path rende il percorso indipendente dal sistema
     * operativo (NF7).
     */
    private static final Path PERCORSO_ARCHIVIO =
            Paths.get(System.getProperty("user.home"), "classroomflow.dat");

    /**
     * @brief Avvia l'applicazione (UC0).
     * @param[in] stage la finestra fornita da JavaFX
     * @pre stage != null
     * @post Se l'archivio è stato caricato è mostrata la Home Page;
     *       altrimenti è stato mostrato il messaggio d'errore e
     *       l'applicazione è chiusa.
     */
    @Override
    public void start(Stage stage) {
        try {
            Dipartimento dipartimento = Dipartimento.carica(
                    new ArchivioFile(PERCORSO_ARCHIVIO), Clock.systemDefaultZone());

            stage.setMinWidth(800);
            stage.setMinHeight(550);
            impostaIcona(stage);
            Navigatore navigatore = new Navigatore(stage, dipartimento);
            navigatore.mostraHome();
        } catch (ArchivioException e) {
            Messaggi.errore("Impossibile leggere l'archivio:\n" + PERCORSO_ARCHIVIO
                    + "\n\n" + e.getMessage()
                    + "\n\nIl file non è stato modificato. L'applicazione verrà chiusa.");
            Platform.exit();
        }
    }

    /**
     * @brief Imposta l'icona della finestra principale.
     *
     * Usa lo stesso logo mostrato nella Home Page. Se la risorsa non è
     * disponibile, la finestra mantiene l'icona predefinita di JavaFX.
     *
     * @param[in] stage finestra principale dell'applicazione
     * @pre stage != null
     * @post Se logo.png esiste, la finestra ha l'icona dell'applicazione.
     */
    private static void impostaIcona(Stage stage) {
        URL risorsa = App.class.getResource("logo.png");
        if (risorsa != null) {
            stage.getIcons().add(
                    new Image(risorsa.toExternalForm(), 128, 128, true, true));
        }
    }

    /**
     * @brief Punto di ingresso del programma.
     * @param[in] args argomenti della riga di comando (non usati)
     */
    public static void main(String[] args) {
        launch(args);
    }
}