package com.mycompany.classroomflow.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * @brief Classe di avvio dell'applicazione Classroom Flow.
 *
 * Versione provvisoria: mostra solo una finestra di prova per verificare
 * che il progetto compili e si avvii. Il caricamento dell'archivio e la
 * navigazione tra le schermate verranno aggiunti con il package ui.
 */
public class App extends Application {

    /**
     * @brief Crea e mostra la finestra principale.
     * @param[in] stage la finestra fornita da JavaFX
     * @pre stage != null
     * @post La finestra e' visibile.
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
