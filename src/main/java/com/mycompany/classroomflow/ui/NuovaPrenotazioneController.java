package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Aula;
import com.mycompany.classroomflow.model.Dipartimento;
import com.mycompany.classroomflow.model.Docente;
import com.mycompany.classroomflow.model.Prenotazione;
import com.mycompany.classroomflow.model.TipoAttivita;
import com.mycompany.classroomflow.model.eccezioni.ClassroomFlowException;
import com.mycompany.classroomflow.model.eccezioni.SovrapposizioneException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.StringConverter;

/**
 * @brief Controller della finestra Nuova prenotazione (IU4.1).
 *
 * La casella "Ricorrenza settimanale" distingue i due casi d'uso: se non
 * è attiva la conferma esegue UC12, se è attiva compare la data di termine
 * e la conferma esegue UC13. Le sovrapposizioni (UC18) sono verificate dal
 * modello. I menu Aula e Docente contengono gli oggetti del modello e
 * mostrano un testo leggibile; per i docenti è sempre visibile l'email,
 * così eventuali omonimi restano distinguibili. Nei due menu si può anche
 * scrivere per cercare una voce (rendiCercabile).
 *
 * @author Maria Mecca
 * @author Giuseppe La Verghetta
 */
public class NuovaPrenotazioneController {

    /**
     * Formato delle ore: accetta sia "9:00" sia "09:00". STRICT rifiuta
     * valori come "24:00" o "9:60".
     */
    private static final DateTimeFormatter FORMATO_ORA =
            DateTimeFormatter.ofPattern("H:mm").withResolverStyle(ResolverStyle.STRICT);

    /** Formato delle date mostrate nei messaggi di conflitto. */
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Testo mostrato nel menu Aula quando nessuna voce è selezionata. */
    private static final String SELEZIONA_AULA = "Seleziona un'aula";

    /** Testo mostrato nel menu Docente quando nessuna voce è selezionata. */
    private static final String SELEZIONA_DOCENTE = "Seleziona un docente";

    private Dipartimento dipartimento;

    @FXML
    private ComboBox<Aula> campoAula;
    @FXML
    private ComboBox<Docente> campoDocente;
    @FXML
    private ComboBox<TipoAttivita> campoTipo;
    @FXML
    private TextField campoDenominazione;
    @FXML
    private DatePicker campoData;
    @FXML
    private TextField campoInizio;
    @FXML
    private TextField campoFine;
    @FXML
    private CheckBox casellaRicorrente;
    @FXML
    private Label etichettaTermine;
    @FXML
    private DatePicker campoTermine;

    /**
     * @brief Prepara i campi che non dipendono dal Dipartimento.
     *
     * È invocato automaticamente da FXMLLoader dopo aver collegato i campi
     * dell'FXML.
     *
     * @pre I campi dell'FXML sono stati collegati dall'FXMLLoader.
     * @post Il menu dei tipi contiene i quattro tipi di attività, i menu di
     *       aule e docenti mostrano testi leggibili (con l'email del
     *       docente), sono inizialmente senza selezione e mostrano i testi
     *       segnaposto; la data proposta è oggi e la data di termine è
     *       visibile solo se la casella "Ricorrenza settimanale" è attiva.
     */
    @FXML
    private void initialize() {
        campoTipo.getItems().setAll(TipoAttivita.values());
        // Date scelte dal calendario o scritte da tastiera (vedi CampoData).
        CampoData.configura(campoData);
        CampoData.configura(campoTermine);
        campoData.setValue(LocalDate.now());

        configuraMenuAule();
        configuraMenuDocenti();

        // La data di termine compare solo per le prenotazioni ricorrenti
        // (IU4.1). "managed" toglie anche lo spazio occupato dal campo.
        etichettaTermine.visibleProperty().bind(casellaRicorrente.selectedProperty());
        etichettaTermine.managedProperty().bind(casellaRicorrente.selectedProperty());
        campoTermine.visibleProperty().bind(casellaRicorrente.selectedProperty());
        campoTermine.managedProperty().bind(casellaRicorrente.selectedProperty());
    }

    /**
     * @brief Configura il menu delle aule.
     *
     * Imposta il testo segnaposto mostrato quando nessuna aula è
     * selezionata e il messaggio mostrato quando l'elenco è vuoto. Le voci
     * e la ricerca sono impostate da setDipartimento.
     *
     * @pre I campi dell'FXML sono stati collegati dall'FXMLLoader.
     * @post Il menu Aula mostra il segnaposto "Seleziona un'aula".
     */
    private void configuraMenuAule() {
        campoAula.setPromptText(SELEZIONA_AULA);
        campoAula.setPlaceholder(new Label("Nessuna aula disponibile"));
    }

    /**
     * @brief Configura il menu dei docenti.
     *
     * Imposta il testo segnaposto mostrato quando nessun docente è
     * selezionato e il messaggio mostrato quando l'elenco è vuoto. Le voci
     * e la ricerca sono impostate da setDipartimento.
     *
     * @pre I campi dell'FXML sono stati collegati dall'FXMLLoader.
     * @post Il menu Docente mostra il segnaposto "Seleziona un docente".
     */
    private void configuraMenuDocenti() {
        campoDocente.setPromptText(SELEZIONA_DOCENTE);
        campoDocente.setPlaceholder(new Label("Nessun docente disponibile"));
    }

    /**
     * @brief Riceve il Dipartimento da PrenotazioniController.
     *
     * Riempie i menu a tendina con gli oggetti Aula e Docente, senza
     * selezionare alcuna voce: la scelta è sempre esplicita dell'Operatore.
     * In entrambi i menu si può scrivere per cercare (rendiCercabile).
     *
     * @param[in] d modello dell'applicazione
     * @pre d != null
     * @post Il controller usa d per tutte le operazioni; i menu contengono
     *       le aule e i docenti attuali e non hanno alcuna voce selezionata.
     */
    public void setDipartimento(Dipartimento d) {
        assert d != null : "precondizione violata";
        this.dipartimento = d;

        rendiCercabile(campoAula, d.getAule(),
                NuovaPrenotazioneController::descriviAula);
        rendiCercabile(campoDocente, d.getDocentiOrdinati(),
                NuovaPrenotazioneController::descriviDocente);
        azzeraSelezioni();
    }

    /**
     * @brief Rende un menu a tendina "con ricerca".
     *
     * Il menu diventa scrivibile: mentre l'Operatore scrive, l'elenco mostra
     * solo le voci che contengono il testo scritto, senza distinguere
     * maiuscole e minuscole (ad esempio "ma" mostra Marano, Matta,
     * Mazzocca...). Entrando nel menu il testo già presente viene
     * selezionato, così si può scrivere subito senza cancellarlo a mano.
     * La voce si sceglie dall'elenco; se il testo scritto corrisponde a
     * una sola voce, questa viene scelta anche premendo Invio o passando a
     * un altro campo. Un testo che non corrisponde a nessuna voce viene
     * cancellato e il menu resta senza voce scelta, con il suo segnaposto.
     *
     * È usato anche da PrenotazioniController per i filtri della schermata
     * Prenotazioni, così il comportamento è scritto una sola volta.
     *
     * @param <T> tipo delle voci del menu
     * @param[in] menu menu da configurare
     * @param[in] voci tutte le voci, nell'ordine in cui mostrarle
     * @param[in] testo funzione che produce il testo mostrato per una voce
     * @pre menu, voci e testo non sono null
     * @post Il menu contiene tutte le voci, mostrate con il testo prodotto
     *       da testo, e filtra l'elenco mentre l'Operatore scrive.
     */
    static <T> void rendiCercabile(ComboBox<T> menu, List<T> voci,
                                   Function<T, String> testo) {
        assert menu != null && voci != null && testo != null : "precondizione violata";

        FilteredList<T> visibili = new FilteredList<>(
                FXCollections.observableArrayList(voci));
        menu.setItems(visibili);
        menu.setEditable(true);
        menu.setConverter(new StringConverter<T>() {
            @Override
            public String toString(T voce) {
                return voce == null ? "" : testo.apply(voce);
            }

            @Override
            public T fromString(String scritto) {
                return vocePerTesto(voci, testo, scritto);
            }
        });

        TextField editor = menu.getEditor();
        // Vale true mentre il testo del campo è cambiato dal codice e non
        // dall'Operatore: in quel caso l'elenco non va filtrato.
        boolean[] cambioInterno = {false};

        editor.textProperty().addListener((osservato, prima, dopo) -> {
            T scelta = menu.getValue();
            boolean testoDellaScelta = scelta != null && testo.apply(scelta).equals(dopo);
            if (cambioInterno[0] || !editor.isFocused() || testoDellaScelta) {
                return;
            }
            // runLater: l'elenco non si può modificare mentre il campo sta
            // ancora elaborando il tasto premuto.
            Platform.runLater(() -> filtra(menu, visibili, testo, cambioInterno));
        });

        // Aprendo il menu senza aver scritto nulla di nuovo si vedono tutte
        // le voci.
        menu.setOnShowing(evento -> {
            T scelta = menu.getValue();
            String scritto = editor.getText();
            if (scritto == null || scritto.isBlank()
                    || (scelta != null && testo.apply(scelta).equals(scritto))) {
                visibili.setPredicate(null);
            }
        });

        // Entrando nel menu il testo presente viene selezionato: scrivendo
        // lo si sostituisce. Passando a un altro campo, un testo che non
        // corrisponde a nessuna voce viene cancellato; se invece si passa a
        // un'altra applicazione il testo resta com'è.
        editor.focusedProperty().addListener((osservato, prima, aFuoco) -> {
            if (aFuoco) {
                Platform.runLater(editor::selectAll);
            } else if (editor.getScene() != null
                    && editor.getScene().getWindow().isFocused()) {
                Platform.runLater(() -> cancellaTestoSenzaVoce(menu, cambioInterno));
            }
        });

        // Invio conferma la voce scritta, senza attivare il pulsante
        // predefinito della finestra.
        editor.addEventFilter(KeyEvent.KEY_PRESSED, evento -> {
            if (evento.getCode() == KeyCode.ENTER) {
                menu.commitValue();
                menu.hide();
                cancellaTestoSenzaVoce(menu, cambioInterno);
                evento.consume();
            }
        });
    }

    /**
     * @brief Cancella il testo scritto se non corrisponde a nessuna voce.
     *
     * Così il menu non mostra un testo che non è stato scelto, ma il suo
     * segnaposto (ad esempio "Seleziona un docente" o "Tutti i docenti").
     *
     * @param <T> tipo delle voci del menu
     * @param[in] menu menu da controllare
     * @param[in] cambioInterno segnala che il testo è cambiato dal codice
     */
    private static <T> void cancellaTestoSenzaVoce(ComboBox<T> menu,
                                                   boolean[] cambioInterno) {
        if (menu.getValue() == null && !menu.getEditor().getText().isEmpty()) {
            cambioInterno[0] = true;
            menu.getEditor().setText("");
            cambioInterno[0] = false;
        }
    }

    /**
     * @brief Mostra nel menu solo le voci che contengono il testo scritto.
     *
     * Se c'era una voce scelta la toglie, perché l'Operatore sta scrivendo
     * un testo nuovo; il testo scritto e la posizione del cursore restano
     * quelli dell'Operatore.
     *
     * @param <T> tipo delle voci del menu
     * @param[in] menu menu da filtrare
     * @param[in] visibili elenco filtrato mostrato dal menu
     * @param[in] testo funzione che produce il testo mostrato per una voce
     * @param[in] cambioInterno segnala che il testo è cambiato dal codice
     */
    private static <T> void filtra(ComboBox<T> menu, FilteredList<T> visibili,
                                   Function<T, String> testo, boolean[] cambioInterno) {
        TextField editor = menu.getEditor();
        String scritto = editor.getText() == null ? "" : editor.getText();
        if (menu.getValue() != null) {
            int cursore = editor.getCaretPosition();
            cambioInterno[0] = true;
            menu.setValue(null);              // svuoterebbe anche il campo
            editor.setText(scritto);
            editor.positionCaret(Math.min(cursore, scritto.length()));
            cambioInterno[0] = false;
        }
        String cercato = scritto.strip().toLowerCase(Locale.ROOT);
        if (cercato.isEmpty()) {
            visibili.setPredicate(null);    // campo vuoto: tutte le voci
            return;
        }
        visibili.setPredicate(voce ->
                testo.apply(voce).toLowerCase(Locale.ROOT).contains(cercato));
        if (!menu.isShowing()) {
            menu.show();
        }
    }

    /**
     * @brief Trova la voce che corrisponde al testo scritto nel menu.
     *
     * Una voce corrisponde se il suo testo è uguale a quello scritto, oppure
     * se è l'unica voce che lo contiene (maiuscole e minuscole non contano).
     *
     * @param <T> tipo delle voci del menu
     * @param[in] voci tutte le voci del menu
     * @param[in] testo funzione che produce il testo mostrato per una voce
     * @param[in] scritto testo scritto dall'Operatore, anche null
     * @return la voce corrispondente, altrimenti null
     */
    private static <T> T vocePerTesto(List<T> voci, Function<T, String> testo,
                                      String scritto) {
        if (scritto == null || scritto.isBlank()) {
            return null;
        }
        String cercato = scritto.strip().toLowerCase(Locale.ROOT);
        T unica = null;
        int trovate = 0;
        for (T voce : voci) {
            String testoVoce = testo.apply(voce).toLowerCase(Locale.ROOT);
            if (testoVoce.equals(cercato)) {
                return voce;
            }
            if (testoVoce.contains(cercato)) {
                unica = voce;
                trovate++;
            }
        }
        return trovate == 1 ? unica : null;
    }

    /**
     * @brief Azzera la selezione dei menu Aula e Docente.
     *
     * Il form parte sempre senza aula e senza docente scelti: la scelta è
     * esplicita dell'Operatore. Se i registri sono vuoti, i menu mostrano
     * il segnaposto configurato in initialize.
     *
     * @pre setDipartimento è stato invocato.
     * @post I menu Aula e Docente non hanno alcuna voce selezionata e
     *       mostrano il proprio testo segnaposto.
     */
    private void azzeraSelezioni() {
        campoAula.getSelectionModel().clearSelection();
        campoDocente.getSelectionModel().clearSelection();
    }

    /**
     * @brief Inserisce la prenotazione con i dati inseriti (UC12 o UC13).
     *
     * Controlla i campi che il modello non può verificare (sceltaMancante
     * e leggiOra), poi lascia a inserisci la chiamata al modello. Sono
     * ammesse anche date passate (FI3.6).
     *
     * @pre setDipartimento è stato invocato.
     * @post Se l'inserimento riesce la finestra si chiude; altrimenti resta
     *       aperta ed è mostrato il messaggio d'errore o le prenotazioni in
     *       conflitto (IU5.1, IU5.2).
     */
    @FXML
    private void conferma() {
        // 1. Controlli che il modello non può fare: date e ore scritte in
        //    un formato non valido e campi non scelti (IU5.1).
        if (!CampoData.confermaTesto(campoData, "Data")) {
            return;
        }
        if (casellaRicorrente.isSelected()
                && !CampoData.confermaTesto(campoTermine, "Data di termine")) {
            return;
        }
        String sceltaMancante = sceltaMancante();
        if (sceltaMancante != null) {
            Messaggi.errore(sceltaMancante);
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

        // 2. Inserimento: gli altri controlli (denominazione vuota, fine
        //    non successiva all'inizio, sovrapposizioni) li fa il modello.
        try {
            inserisci(inizio, fine);
            chiudi();
        } catch (SovrapposizioneException e) {
            Messaggi.errore(descriviConflitto(e, casellaRicorrente.isSelected()));
        } catch (ClassroomFlowException e) {
            // DatiNonValidiException, ElementoNonTrovatoException o
            // ArchivioException: il messaggio indica già il problema.
            Messaggi.errore(e.getMessage());
        }
    }

    /**
     * @brief Chiude la finestra senza inserire nulla.
     * @pre Nessuna.
     * @post La finestra è chiusa e i dati non sono modificati.
     */
    @FXML
    private void annulla() {
        chiudi();
    }

    // ------------------------------------------------------------------
    // Metodi di supporto privati
    // ------------------------------------------------------------------

    /**
     * @brief Cerca il primo campo obbligatorio che non è stato scelto.
     *
     * I campi sono controllati nell'ordine in cui compaiono nella finestra;
     * la data di termine è obbligatoria solo se la ricorrenza è attiva.
     *
     * @return il messaggio d'errore per il primo campo mancante (IU5.1),
     *         oppure null se aula, docente, tipo, data e, per una serie,
     *         data di termine sono stati scelti
     */
    private String sceltaMancante() {
        if (campoAula.getValue() == null) {
            return "Aula: seleziona un'aula dall'elenco.";
        }
        if (campoDocente.getValue() == null) {
            return "Docente: seleziona un docente dall'elenco.";
        }
        if (campoTipo.getValue() == null) {
            return "Tipo di attività: seleziona un tipo dall'elenco.";
        }
        if (campoData.getValue() == null) {
            return "Data: scegli la data dal calendario o scrivila, ad esempio 9/2/26.";
        }
        if (casellaRicorrente.isSelected() && campoTermine.getValue() == null) {
            return "Data di termine: scegli o scrivi la data dell'ultima occorrenza.";
        }
        return null;
    }

    /**
     * @brief Inserisce nel modello la prenotazione descritta dai campi.
     *
     * Invoca Dipartimento.prenotaSingola oppure, se la ricorrenza è attiva,
     * Dipartimento.prenotaRicorrente; dopo una serie informa l'Operatore
     * del numero di occorrenze inserite.
     *
     * @param[in] inizio ora di inizio già letta dal campo
     * @param[in] fine ora di fine già letta dal campo
     * @pre sceltaMancante() restituisce null; inizio != null, fine != null
     * @post Se non viene sollevata un'eccezione la prenotazione (o la serie)
     *       è nell'archivio.
     * @throws ClassroomFlowException se il modello rifiuta l'inserimento
     *         (dati non validi, sovrapposizione, salvataggio non riuscito)
     */
    private void inserisci(LocalTime inizio, LocalTime fine)
            throws ClassroomFlowException {
        String codiceAula = campoAula.getValue().getCodice();
        String emailDocente = campoDocente.getValue().getEmail();
        TipoAttivita tipo = campoTipo.getValue();
        String denominazione = campoDenominazione.getText();
        LocalDate data = campoData.getValue();

        if (casellaRicorrente.isSelected()) {
            List<Prenotazione> occorrenze = dipartimento.prenotaRicorrente(
                    codiceAula, emailDocente, tipo, denominazione,
                    data, inizio, fine, campoTermine.getValue());
            informa("Prenotazione ricorrente inserita: "
                    + occorrenze.size() + " occorrenze.");
        } else {
            dipartimento.prenotaSingola(codiceAula, emailDocente, tipo,
                    denominazione, data, inizio, fine);
        }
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

    /**
     * @brief Prepara il testo del messaggio di conflitto (IU5.2).
     *
     * Per una prenotazione singola aggiunge al messaggio le prenotazioni
     * già presenti con cui è in conflitto; per una ricorrente il messaggio
     * del modello elenca già tutte le date in conflitto (FI3.10).
     *
     * @param[in] e eccezione sollevata dal modello
     * @param[in] ricorrente true se si stava inserendo una serie
     * @return il testo da mostrare all'Operatore
     */
    private static String descriviConflitto(SovrapposizioneException e,
                                            boolean ricorrente) {
        if (ricorrente) {
            return e.getMessage();
        }
        StringBuilder testo = new StringBuilder(e.getMessage());
        testo.append("\n\nPrenotazioni in conflitto:");
        for (Prenotazione p : e.getConflitti()) {
            testo.append("\n- ").append(p.getDenominazione())
                    .append(", ").append(p.getData().format(FORMATO_DATA))
                    .append(" ").append(p.getOraInizio())
                    .append(" - ").append(p.getOraFine())
                    .append(", aula ").append(p.getAula().getCodice())
                    .append(", ").append(p.getDocente().getNome())
                    .append(" ").append(p.getDocente().getCognome());
        }
        return testo.toString();
    }

    /**
     * @brief Mostra una finestra con un'informazione per l'Operatore.
     * @param[in] testo testo da mostrare
     */
    private static void informa(String testo) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Operazione completata");
        alert.setHeaderText(null);
        alert.setContentText(testo);
        alert.showAndWait();
    }

    /**
     * @brief Chiude la finestra Nuova prenotazione.
     * @post La finestra non è più visibile.
     */
    private void chiudi() {
        Stage finestra = (Stage) campoAula.getScene().getWindow();
        finestra.close();
    }

    /**
     * @brief Testo dell'aula mostrato nel menu a tendina.
     * @param[in] aula aula da descrivere
     * @return codice, nome e capienza dell'aula
     */
    private static String descriviAula(Aula aula) {
        return aula.getCodice() + " - " + aula.getNome()
                + " (" + aula.getCapienza() + " posti)";
    }

    /**
     * @brief Testo del docente mostrato nel menu a tendina.
     *
     * L'email è sempre visibile per distinguere eventuali omonimi (IU4.1).
     *
     * @param[in] docente docente da descrivere
     * @return nome, cognome ed email del docente
     */
    private static String descriviDocente(Docente docente) {
        return docente.getNome() + " " + docente.getCognome()
                + " (" + docente.getEmail() + ")";
    }
}
