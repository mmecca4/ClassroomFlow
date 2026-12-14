package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Prenotazione;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Region;

/**
 * @brief Finestre di dialogo usate da tutti i controller.
 *
 * Raccoglie in un solo punto i messaggi d'errore (IU5.1, IU5.2), le
 * conferme prima delle cancellazioni (IU6, NF3) e la scelta a tre opzioni
 * per le occorrenze di una serie (IU4.3), così lo stesso codice non è
 * ripetuto in ogni controller (DRY). La classe non ha stato: tutti i
 * metodi sono statici.
 *
 * @author Giuseppe La Verghetta
 */
public final class Messaggi {

    /** Formato delle date mostrate all'Operatore (es. 15/01/2026). */
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * @brief Costruttore privato: la classe contiene solo metodi statici e
     *        non va istanziata.
     */
    private Messaggi() {
    }

    /**
     * @brief Mostra una finestra di errore con il testo indicato (IU5.1, IU5.2).
     *
     * Di solito il testo è il messaggio di un'eccezione sollevata dal
     * modello, che indica il campo errato e il vincolo da rispettare oppure
     * la prenotazione in conflitto.
     *
     * @param[in] testo testo da mostrare
     * @pre testo != null
     * @post La finestra è stata mostrata e chiusa dall'Operatore; i dati non
     *       sono modificati.
     */
    public static void errore(String testo) {
        assert testo != null : "precondizione violata";

        Alert alert = creaFinestra(AlertType.ERROR, "Errore",
                "L'operazione non è stata eseguita", testo);
        alert.showAndWait();
    }

    /**
     * @brief Chiede conferma prima di una cancellazione (IU6, NF3).
     * @param[in] elemento descrizione dell'elemento da cancellare, mostrata
     *            all'Operatore (ad esempio "F1 - Aula F1")
     * @pre elemento != null
     * @post I dati non sono modificati.
     * @return true se l'Operatore conferma, false se annulla o chiude la
     *         finestra
     */
    public static boolean conferma(String elemento) {
        assert elemento != null : "precondizione violata";

        ButtonType elimina = new ButtonType("Elimina", ButtonData.OK_DONE);
        ButtonType annulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);

        Alert alert = creaFinestra(AlertType.CONFIRMATION, "Conferma cancellazione",
                "Vuoi davvero cancellare questo elemento?", elemento);
        alert.getButtonTypes().setAll(elimina, annulla);

        Optional<ButtonType> scelta = alert.showAndWait();
        return scelta.isPresent() && scelta.get() == elimina;
    }

    /**
     * @brief Chiede come cancellare un'occorrenza di una serie (IU4.3).
     *
     * Mostra la prenotazione e tre scelte: "Solo questa occorrenza",
     * "Questa e le successive" con il numero di occorrenze che verranno
     * cancellate, e "Annulla". La scelta vale come conferma: UC17 non chiede
     * una seconda conferma.
     *
     * @param[in] p occorrenza selezionata
     * @param[in] n numero di occorrenze che "Questa e le successive"
     *            cancellerebbe (Dipartimento.contaOccorrenzeDa)
     * @pre p != null && n >= 1
     * @post I dati non sono modificati.
     * @return la scelta dell'Operatore; ANNULLA se chiude la finestra
     */
    public static Scelta sceltaCancellazione(Prenotazione p, int n) {
        assert p != null && n >= 1 : "precondizione violata";

        ButtonType soloQuesta = new ButtonType("Solo questa occorrenza", ButtonData.OTHER);
        ButtonType successive = new ButtonType(
                "Questa e le successive (" + n + ")", ButtonData.OTHER);
        ButtonType annulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);

        String testo = descrivi(p) + "\n\n\"Questa e le successive\" cancella "
                + n + (n == 1 ? " occorrenza." : " occorrenze.");
        Alert alert = creaFinestra(AlertType.CONFIRMATION, "Cancellazione di un'occorrenza",
                "La prenotazione fa parte di una serie. Cosa vuoi cancellare?", testo);
        alert.getButtonTypes().setAll(soloQuesta, successive, annulla);

        Optional<ButtonType> scelta = alert.showAndWait();
        if (scelta.isPresent() && scelta.get() == soloQuesta) {
            return Scelta.SOLO_QUESTA;
        }
        if (scelta.isPresent() && scelta.get() == successive) {
            return Scelta.QUESTA_E_SUCCESSIVE;
        }
        return Scelta.ANNULLA;
    }

    /**
     * @brief Crea una finestra di dialogo con titolo, intestazione e testo.
     *
     * Metodo di supporto usato dai tre metodi pubblici, così le
     * impostazioni comuni sono scritte una sola volta.
     *
     * @param[in] tipo         tipo di finestra (errore o conferma)
     * @param[in] titolo       titolo della finestra
     * @param[in] intestazione frase in evidenza sopra il testo
     * @param[in] testo        testo principale
     * @return la finestra pronta da mostrare
     */
    private static Alert creaFinestra(AlertType tipo, String titolo,
                                      String intestazione, String testo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(intestazione);
        alert.setContentText(testo);
        // Senza questa riga i testi lunghi verrebbero tagliati con "...".
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        return alert;
    }

    /**
     * @brief Descrive una prenotazione in poche righe leggibili.
     * @param[in] p prenotazione da descrivere
     * @return denominazione, data, orario, aula e docente della prenotazione
     */
    private static String descrivi(Prenotazione p) {
        return p.getDenominazione() + "\n"
                + p.getData().format(FORMATO_DATA) + ", "
                + p.getOraInizio() + " - " + p.getOraFine() + "\n"
                + "Aula " + p.getAula().getCodice() + " - "
                + p.getDocente().getNome() + " " + p.getDocente().getCognome();
    }
}