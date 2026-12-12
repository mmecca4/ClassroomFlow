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
import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * @brief Controller della finestra Nuova prenotazione (IU4.1).
 *
 * La casella "Ricorrenza settimanale" distingue i due casi d'uso: se non
 * è attiva la conferma esegue UC12, se è attiva compare la data di termine
 * e la conferma esegue UC13. Le sovrapposizioni (UC18) sono verificate dal
 * modello.
 */
public class NuovaPrenotazioneController {

    /** Formato delle ore: accetta sia "9:00" sia "09:00". */
    private static final DateTimeFormatter FORMATO_ORA =
            DateTimeFormatter.ofPattern("H:mm");

    /** Formato delle date mostrate nei messaggi di conflitto. */
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Dipartimento dipartimento;

    /*
     * Come in PrenotazioniController: i menu mostrano testi leggibili, il
     * modello vuole codici ed email. Alla posizione i di queste liste c'è
     * il codice (o l'email) della voce i del menu.
     */
    private final List<String> codiciAule = new ArrayList<>();
    private final List<String> emailDocenti = new ArrayList<>();

    @FXML
    private ComboBox<String> campoAula;
    @FXML
    private ComboBox<String> campoDocente;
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
     * @post Il menu dei tipi contiene i quattro tipi di attività, la data
     *       proposta è oggi e la data di termine è visibile solo se la
     *       casella "Ricorrenza settimanale" è attiva.
     */
    @FXML
    private void initialize() {
        campoTipo.getItems().setAll(TipoAttivita.values());
        campoData.setValue(LocalDate.now());

        // La data di termine compare solo per le prenotazioni ricorrenti
        // (IU4.1). "managed" toglie anche lo spazio occupato dal campo.
        etichettaTermine.visibleProperty().bind(casellaRicorrente.selectedProperty());
        etichettaTermine.managedProperty().bind(casellaRicorrente.selectedProperty());
        campoTermine.visibleProperty().bind(casellaRicorrente.selectedProperty());
        campoTermine.managedProperty().bind(casellaRicorrente.selectedProperty());
    }

    /**
     * @brief Riceve il Dipartimento da PrenotazioniController.
     *
     * Riempie i menu a tendina delle aule e dei docenti.
     *
     * @param[in] d modello dell'applicazione
     * @pre d != null
     * @post Il controller usa d per tutte le operazioni.
     */
    public void setDipartimento(Dipartimento d) {
        assert d != null : "precondizione violata";
        this.dipartimento = d;

        for (Aula a : d.getAule()) {
            campoAula.getItems().add(a.getCodice() + " - " + a.getNome()
                    + " (" + a.getCapienza() + " posti)");
            codiciAule.add(a.getCodice());
        }
        for (Docente doc : d.getDocentiOrdinati()) {
            campoDocente.getItems().add(doc.getCognome() + " " + doc.getNome());
            emailDocenti.add(doc.getEmail());
        }
    }

    /**
     * @brief Inserisce la prenotazione con i dati inseriti (UC12 o UC13).
     *
     * Invoca Dipartimento.prenotaSingola oppure, se la ricorrenza è attiva,
     * Dipartimento.prenotaRicorrente. Sono ammesse anche date passate
     * (FI3.6).
     *
     * @pre setDipartimento è stato invocato.
     * @post Se l'inserimento riesce la finestra si chiude; altrimenti resta
     *       aperta ed è mostrato il messaggio d'errore o le prenotazioni in
     *       conflitto (IU5.1, IU5.2).
     */
    @FXML
    private void conferma() {
        // 1. Controlli sui campi che il modello non può fare: campi non
        //    scelti e ore scritte in un formato non valido (IU5.1).
        int indiceAula = campoAula.getSelectionModel().getSelectedIndex();
        int indiceDocente = campoDocente.getSelectionModel().getSelectedIndex();
        TipoAttivita tipo = campoTipo.getValue();
        LocalDate data = campoData.getValue();
        boolean ricorrente = casellaRicorrente.isSelected();
        LocalDate termine = campoTermine.getValue();

        if (indiceAula < 0) {
            Messaggi.errore("Aula: seleziona un'aula dall'elenco.");
            return;
        }
        if (indiceDocente < 0) {
            Messaggi.errore("Docente: seleziona un docente dall'elenco.");
            return;
        }
        if (tipo == null) {
            Messaggi.errore("Tipo di attività: seleziona un tipo dall'elenco.");
            return;
        }
        if (data == null) {
            Messaggi.errore("Data: scegli la data della prenotazione.");
            return;
        }
        if (ricorrente && termine == null) {
            Messaggi.errore("Data di termine: scegli la data dell'ultima occorrenza.");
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

        String codiceAula = codiciAule.get(indiceAula);
        String emailDocente = emailDocenti.get(indiceDocente);
        String denominazione = campoDenominazione.getText();

        // 2. Inserimento: gli altri controlli (denominazione vuota, fine
        //    non successiva all'inizio, sovrapposizioni) li fa il modello.
        try {
            if (ricorrente) {
                List<Prenotazione> occorrenze = dipartimento.prenotaRicorrente(
                        codiceAula, emailDocente, tipo, denominazione,
                        data, inizio, fine, termine);
                informa("Prenotazione ricorrente inserita: "
                        + occorrenze.size() + " occorrenze.");
            } else {
                dipartimento.prenotaSingola(codiceAula, emailDocente, tipo,
                        denominazione, data, inizio, fine);
            }
            chiudi();
        } catch (SovrapposizioneException e) {
            Messaggi.errore(descriviConflitto(e, ricorrente));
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
     * @brief Legge un'ora scritta in un campo di testo.
     * @param[in] campo campo da leggere
     * @param[in] nome nome del campo, usato nel messaggio d'errore
     * @return l'ora letta; null se il campo è vuoto o non valido, dopo aver
     *         mostrato il messaggio d'errore (IU5.1)
     */
    private static LocalTime leggiOra(TextField campo, String nome) {
        try {
            return LocalTime.parse(campo.getText().trim(), FORMATO_ORA);
        } catch (DateTimeParseException e) {
            Messaggi.errore(nome + ": scrivi l'ora nel formato ore:minuti, ad esempio 9:00.");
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
                    .append(", ").append(p.getDocente().getCognome())
                    .append(" ").append(p.getDocente().getNome());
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
}