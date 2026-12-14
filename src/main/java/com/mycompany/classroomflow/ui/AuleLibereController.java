package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Aula;
import com.mycompany.classroomflow.model.Dipartimento;
import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * @brief Controller della finestra Cerca aule libere (IU4.2).
 *
 * L'Operatore indica data, orario e, facoltativamente, la capienza
 * minima; la tabella mostra le aule libere per l'intera fascia (UC11).
 *
 * @author Giuseppe La Verghetta
 */
public class AuleLibereController {

    /**
     * Formato delle ore, come nella finestra Nuova prenotazione: "9:00" o
     * "09:00". STRICT rifiuta valori come "24:00" o "9:60".
     */
    private static final DateTimeFormatter FORMATO_ORA =
            DateTimeFormatter.ofPattern("H:mm").withResolverStyle(ResolverStyle.STRICT);

    private Dipartimento dipartimento;

    @FXML
    private DatePicker campoData;
    @FXML
    private TextField campoInizio;
    @FXML
    private TextField campoFine;
    @FXML
    private TextField campoCapienza;
    @FXML
    private TableView<Aula> tabella;
    @FXML
    private TableColumn<Aula, String> colonnaCodice;
    @FXML
    private TableColumn<Aula, String> colonnaNome;
    @FXML
    private TableColumn<Aula, String> colonnaEdificio;
    @FXML
    private TableColumn<Aula, Integer> colonnaPiano;
    @FXML
    private TableColumn<Aula, Integer> colonnaCapienza;

    /** Messaggio mostrato al posto della tabella vuota (IU5.3). */
    private final Label messaggioVuoto = new Label("Indica data e orario, poi premi Cerca.");

    /**
     * @brief Prepara le colonne della tabella e la data di oggi.
     *
     * Chiamato automaticamente da JavaFX dopo il caricamento dell'FXML.
     */
    @FXML
    private void initialize() {
        colonnaCodice.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getCodice()));
        colonnaNome.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getNome()));
        colonnaEdificio.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getEdificio()));
        colonnaPiano.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getPiano()));
        colonnaCapienza.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getCapienza()));

        messaggioVuoto.getStyleClass().add("messaggio-vuoto");
        tabella.setPlaceholder(messaggioVuoto);
        CampoData.configura(campoData);
        campoData.setValue(LocalDate.now());
    }

    /**
     * @brief Riceve il Dipartimento da PrenotazioniController.
     * @param[in] d modello dell'applicazione
     * @pre d != null
     * @post Il controller usa d per tutte le operazioni.
     */
    public void setDipartimento(Dipartimento d) {
        assert d != null : "precondizione violata";
        this.dipartimento = d;
    }

    /**
     * @brief Cerca le aule libere nella fascia indicata (UC11).
     *
     * Invoca Dipartimento.auleLibere.
     *
     * @pre setDipartimento è stato invocato.
     * @post La tabella mostra le aule libere oppure il messaggio "Nessuna
     *       aula disponibile nella fascia indicata" (IU5.3); se i dati non
     *       sono validi è mostrato il messaggio d'errore (IU5.1). I dati non
     *       sono modificati.
     */
    @FXML
    private void cerca() {
        if (!CampoData.confermaTesto(campoData, "Data")) {
            return;
        }
        LocalDate data = campoData.getValue();
        if (data == null) {
            Messaggi.errore("Data: scegli una data dal calendario o scrivila, ad esempio 9/2/26.");
            return;
        }
        LocalTime inizio = leggiOra(campoInizio, "Ora di inizio");
        if (inizio == null) {
            return;
        }
        LocalTime fine = leggiOra(campoFine, "Ora di fine");
        if (fine == null) {
            return;
        }

        // Capienza minima facoltativa: se il campo è vuoto va bene qualsiasi aula.
        int capienzaMinima = 1;
        String testoCapienza = campoCapienza.getText().strip();
        if (!testoCapienza.isEmpty()) {
            try {
                capienzaMinima = Integer.parseInt(testoCapienza);
            } catch (NumberFormatException e) {
                Messaggi.errore("Capienza minima: deve essere un numero intero maggiore di 0.");
                return;
            }
        }

        try {
            List<Aula> libere = dipartimento.auleLibere(data, inizio, fine, capienzaMinima);
            messaggioVuoto.setText("Nessuna aula disponibile nella fascia indicata");   // UC11, flusso 6a
            tabella.getItems().setAll(libere);
        } catch (DatiNonValidiException e) {
            Messaggi.errore(e.getMessage());                                           // UC11, flusso 5a
        }
    }

    /**
     * @brief Chiude la finestra.
     * @pre Nessuna.
     * @post La finestra è chiusa.
     */
    @FXML
    private void chiudi() {
        ((Stage) tabella.getScene().getWindow()).close();
    }

    /**
     * @brief Legge un'ora scritta in un campo di testo.
     *
     * Accetta "9", "09", "9:30", "09:30" e "9.30": se è indicata solo l'ora,
     * i minuti valgono 0. Dopo la lettura il campo mostra l'ora completa
     * (ad esempio "9" diventa "9:00"), così l'Operatore vede cosa è stato
     * capito.
     *
     * @param[in] campo campo da leggere
     * @param[in] nome nome del campo, usato nel messaggio d'errore
     * @return l'ora letta; null se il campo è vuoto o non valido, dopo aver
     *         mostrato il messaggio d'errore (IU5.1)
     */
    private static LocalTime leggiOra(TextField campo, String nome) {
        String testo = campo.getText().strip().replace('.', ':');
        if (testo.matches("\\d{1,2}")) {
            testo = testo + ":00";          // solo l'ora, es. "9" -> "9:00"
        }
        try {
            LocalTime ora = LocalTime.parse(testo, FORMATO_ORA);
            campo.setText(ora.format(FORMATO_ORA));
            return ora;
        } catch (DateTimeParseException e) {
            Messaggi.errore(nome + ": scrivi un'ora valida, ad esempio 9, 9:30 o 14:00.");
            return null;
        }
    }
}