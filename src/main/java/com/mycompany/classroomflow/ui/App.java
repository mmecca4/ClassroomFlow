package com.mycompany.classroomflow.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * @brief Classe di avvio dell'applicazione Classroom Flow (UC0).
 *
 * Nella versione finale start crea l'ArchivioFile, carica il Dipartimento
 * con Dipartimento.carica, crea il Navigatore e mostra la Home Page (IU1).
 * Se l'archivio è danneggiato o illeggibile mostra un messaggio d'errore
 * con il percorso del file e chiude l'applicazione con Platform.exit(),
 * senza modificare il file (NF5).
 *
 * Versione provvisoria: finché le classi del modello sono scheletri,
 * start mostra solo una finestra di prova, così il progetto compila e si
 * avvia.
 */
public class App extends Application {

    /**
     * @brief Avvia l'applicazione e mostra la finestra principale.
     * @param[in] stage la finestra fornita da JavaFX
     * @pre stage != null
     * @post La finestra è visibile.
     */
    @Override
    public void start(Stage stage) {
        Label label = new Label("Classroom Flow");
        Scene scene = new Scene(new StackPane(label), 640, 480);
        stage.setTitle("Classroom Flow");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * @brief Punto di ingresso del programma.
     * @param[in] args argomenti della riga di comando (non usati)
     */
    public static void main(String[] args) {
        launch();
    }
}