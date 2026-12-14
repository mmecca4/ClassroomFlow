package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Aula;
import com.mycompany.classroomflow.model.Dipartimento;
import com.mycompany.classroomflow.model.Docente;
import com.mycompany.classroomflow.model.Prenotazione;
import com.mycompany.classroomflow.model.eccezioni.ArchivioException;
import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @brief Controller della schermata Prenotazioni (IU4, IU4.3).
 *
 * Gestisce la tabella di tutte le prenotazioni, comprese le passate
 * (UC14), i due filtri combinati per aula e per docente (UC15) e la
 * cancellazione (UC16, UC17). Apre NuovaPrenotazioneController (UC12,
 * UC13) e AuleLibereController (UC11).
 *
 * @author Maria Mecca
 * @author Giuseppe La Verghetta
 */
public class PrenotazioniController {

    /** Formato delle date mostrate nella tabella, ad esempio 15/12/2026. */
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Prima voce dei due menu a tendina: disattiva il filtro. È anche il
     * testo segnaposto mostrato quando il filtro non è attivo.
     */
    private static final String TUTTE_LE_AULE = "Tutte le aule";
    private static final String TUTTI_I_DOCENTI = "Tutti i docenti";
    private static final String NESSUNA_PRESENTE = "Nessuna prenotazione presente";
    private static final String NESSUNA_TROVATA = "Nessuna prenotazione trovata";

    private Dipartimento dipartimento;

    /*
     * I menu a tendina mostrano testi leggibili ("F1 - Aula F1"), ma il
     * modello vuole codici ed email. Per ogni menu ci sono due liste con lo
     * stesso ordine: alla posizione i della prima c'è il testo della voce i,
     * alla posizione i della seconda il suo codice (o la sua email). In
     * posizione 0 c'è la voce che disattiva il filtro, con valore null.
     * Si cerca per testo e non per posizione nel menu, perché mentre
     * l'Operatore scrive il menu mostra solo una parte delle voci.
     */
    private final List<String> vociAule = new ArrayList<>();
    private final List<String> codiciAule = new ArrayList<>();
    private final List<String> vociDocenti = new ArrayList<>();
    private final List<String> emailDocenti = new ArrayList<>();

    @FXML
    private ComboBox<String> filtroAula;
    @FXML
    private ComboBox<String> filtroDocente;
    @FXML
    private TableView<Prenotazione> tabella;
    @FXML
    private Label messaggioVuoto;
    @FXML
    private TableColumn<Prenotazione, String> colonnaData;
    @FXML
    private TableColumn<Prenotazione, String> colonnaInizio;
    @FXML
    private TableColumn<Prenotazione, String> colonnaFine;
    @FXML
    private TableColumn<Prenotazione, String> colonnaAula;
    @FXML
    private TableColumn<Prenotazione, String> colonnaDocente;
    @FXML
    private TableColumn<Prenotazione, String> colonnaTipo;
    @FXML
    private TableColumn<Prenotazione, String> colonnaDenominazione;
    @FXML
    private TableColumn<Prenotazione, String> colonnaRicorrente;

    /**
     * @brief Indica a ogni colonna quale dato della prenotazione mostrare.
     *
     * È invocato automaticamente da FXMLLoader dopo aver collegato i campi
     * dell'FXML. Non usa il Dipartimento, che arriva dopo con setDipartimento.
     *
     * @pre I campi dell'FXML sono stati collegati dall'FXMLLoader.
     * @post Le colonne sanno come ricavare il proprio testo.
     */
    @FXML
    private void initialize() {
        colonnaData.setCellValueFactory(c -> testo(
                c.getValue().getData().format(FORMATO_DATA)));
        colonnaInizio.setCellValueFactory(c -> testo(
                c.getValue().getOraInizio().toString()));
        colonnaFine.setCellValueFactory(c -> testo(
                c.getValue().getOraFine().toString()));
        colonnaAula.setCellValueFactory(c -> testo(
                c.getValue().getAula().getCodice()));
        colonnaDocente.setCellValueFactory(c -> testo(
                c.getValue().getDocente().getNome() + " "
                        + c.getValue().getDocente().getCognome()));
        colonnaTipo.setCellValueFactory(c -> testo(
                c.getValue().getTipo().toString()));
        colonnaDenominazione.setCellValueFactory(c -> testo(
                c.getValue().getDenominazione()));
        // Colonna "Ric.": un segno per le occorrenze di una serie (IU4).
        colonnaRicorrente.setCellValueFactory(c -> testo(
                c.getValue().faParteDiSerie() ? "✓" : ""));

        // L'ordine è sempre per data e ora (FI3.11): il clic sulle intestazioni
        // non riordina, perché le colonne contengono testo (es. le date).
        tabella.getColumns().forEach(colonna -> colonna.setSortable(false));

        // Senza filtro il menu resta vuoto e mostra il segnaposto, come i
        // menu di Nuova prenotazione: si può scrivere subito per cercare.
        filtroAula.setPromptText(TUTTE_LE_AULE);
        filtroDocente.setPromptText(TUTTI_I_DOCENTI);
        svuotaSeSceltaPrimaVoce(filtroAula, TUTTE_LE_AULE);
        svuotaSeSceltaPrimaVoce(filtroDocente, TUTTI_I_DOCENTI);
    }

    /**
     * @brief Riceve il Dipartimento dal Navigatore.
     *
     * Riempie i due menu a tendina e mostra tutte le prenotazioni (UC14).
     *
     * @param[in] d modello dell'applicazione
     * @pre d != null
     * @post Il controller usa d per tutte le operazioni; i filtri sono
     *       disattivati e la tabella mostra tutte le prenotazioni.
     */
    public void setDipartimento(Dipartimento d) {
        assert d != null : "precondizione violata";
        this.dipartimento = d;
        riempiFiltri();
        aggiornaTabella();
    }

    /**
     * @brief Apre la finestra Nuova prenotazione (UC12, UC13).
     *
     * Il form parte senza aula e senza docente preselezionati: la scelta è
     * sempre esplicita dell'Operatore.
     *
     * @pre setDipartimento è stato invocato.
     * @post Se l'inserimento riesce la tabella è aggiornata.
     */
    @FXML
    private void nuova() {
        FXMLLoader loader = caricaVista("NuovaPrenotazione.fxml");
        NuovaPrenotazioneController controller = loader.getController();
        controller.setDipartimento(dipartimento);
        creaFinestra(loader.getRoot(), "Nuova prenotazione").showAndWait();
        // La finestra è chiusa: se è stata inserita una prenotazione deve
        // comparire nella tabella.
        aggiornaTabella();
    }

    /**
     * @brief Apre la finestra Cerca aule libere (UC11).
     * @pre setDipartimento è stato invocato.
     * @post I dati non sono modificati.
     */
    @FXML
    private void cercaAuleLibere() {
        FXMLLoader loader = caricaVista("AuleLibere.fxml");
        AuleLibereController controller = loader.getController();
        controller.setDipartimento(dipartimento);
        creaFinestra(loader.getRoot(), "Cerca aule libere").showAndWait();
    }

    /**
     * @brief Cancella la prenotazione selezionata (UC16, UC17).
     *
     * Se la prenotazione appartiene a una serie usa
     * Dipartimento.contaOccorrenzeDa e Messaggi.sceltaCancellazione (IU4.3);
     * altrimenti chiede una semplice conferma con Messaggi.conferma (IU6).
     *
     * @pre setDipartimento è stato invocato.
     * @post Con SOLO_QUESTA è cancellata solo la prenotazione selezionata;
     *       con QUESTA_E_SUCCESSIVE anche le occorrenze successive della
     *       serie; con ANNULLA non cambia nulla. La tabella è aggiornata.
     */
    @FXML
    private void cancella() {
        Prenotazione p = tabella.getSelectionModel().getSelectedItem();
        if (p == null) {
            Messaggi.errore("Seleziona nella tabella la prenotazione da cancellare.");
            return;
        }

        try {
            if (p.faParteDiSerie()) {
                // Occorrenza di una serie: una sola finestra con tre scelte,
                // che vale anche come conferma (IU4.3).
                int n = dipartimento.contaOccorrenzeDa(p);
                Scelta scelta = Messaggi.sceltaCancellazione(p, n);
                if (scelta == Scelta.SOLO_QUESTA) {
                    dipartimento.cancellaPrenotazione(p);
                } else if (scelta == Scelta.QUESTA_E_SUCCESSIVE) {
                    int cancellate = dipartimento.cancellaOccorrenzeDa(p);
                    informa("Occorrenze cancellate: " + cancellate + ".");
                }
            } else if (Messaggi.conferma(descrivi(p))) {
                // Prenotazione singola: semplice conferma (IU6, NF3).
                dipartimento.cancellaPrenotazione(p);
            }
        } catch (ArchivioException e) {
            // Il salvataggio è fallito: Dipartimento ha già annullato la
            // cancellazione, quindi basta avvisare l'Operatore (NF4.2).
            Messaggi.errore(e.getMessage());
        }
        aggiornaTabella();
    }

    /**
     * @brief Applica i filtri per aula e per docente (UC15).
     *
     * Invoca Dipartimento.filtraPrenotazioni; la voce "Tutte le aule" o
     * "Tutti i docenti" corrisponde a null, cioè nessun filtro.
     *
     * @pre setDipartimento è stato invocato.
     * @post La tabella mostra le prenotazioni che soddisfano entrambi i
     *       filtri oppure il messaggio di elenco vuoto (IU5.3).
     */
    @FXML
    private void filtra() {
        aggiornaTabella();
    }

    // ------------------------------------------------------------------
    // Metodi di supporto privati
    // ------------------------------------------------------------------

    /**
     * @brief Riempie i due menu a tendina con le aule e i docenti attuali.
     *
     * In entrambi i menu si può scrivere per cercare una voce, come nella
     * finestra Nuova prenotazione (NuovaPrenotazioneController.rendiCercabile);
     * un testo che non corrisponde a nessuna voce disattiva il filtro.
     *
     * @post Ogni menu ha come prima voce quella che disattiva il filtro;
     *       nessun filtro è attivo e i menu mostrano il segnaposto.
     */
    private void riempiFiltri() {
        vociAule.clear();
        codiciAule.clear();
        vociAule.add(TUTTE_LE_AULE);
        codiciAule.add(null);
        for (Aula a : dipartimento.getAule()) {
            vociAule.add(a.getCodice() + " - " + a.getNome());
            codiciAule.add(a.getCodice());
        }

        vociDocenti.clear();
        emailDocenti.clear();
        vociDocenti.add(TUTTI_I_DOCENTI);
        emailDocenti.add(null);
        for (Docente doc : dipartimento.getDocentiOrdinati()) {
            vociDocenti.add(doc.getNome() + " " + doc.getCognome() + " (" + doc.getEmail() + ")");
            emailDocenti.add(doc.getEmail());
        }

        NuovaPrenotazioneController.rendiCercabile(
                filtroAula, vociAule, voce -> voce);
        NuovaPrenotazioneController.rendiCercabile(
                filtroDocente, vociDocenti, voce -> voce);
        filtroAula.setValue(null);
        filtroDocente.setValue(null);
    }

    /**
     * @brief Svuota il menu quando viene scelta la voce che disattiva il filtro.
     *
     * Il filtro resta disattivato e il menu torna a mostrare il segnaposto,
     * con la casella vuota pronta per una nuova ricerca.
     *
     * @param[in] menu menu a tendina di un filtro
     * @param[in] primaVoce voce che disattiva il filtro
     * @post Scegliendo primaVoce il menu non ha alcuna voce scelta.
     */
    private static void svuotaSeSceltaPrimaVoce(ComboBox<String> menu, String primaVoce) {
        menu.valueProperty().addListener((osservato, prima, dopo) -> {
            if (primaVoce.equals(dopo)) {
                Platform.runLater(() -> menu.setValue(null));
            }
        });
    }

    /**
     * @brief Mostra nella tabella le prenotazioni che soddisfano i filtri.
     *
     * Se la tabella resta vuota mostra un messaggio (IU5.3): "Nessuna
     * prenotazione presente" se non è attivo alcun filtro (UC14, flusso 2a),
     * "Nessuna prenotazione trovata" se è attivo almeno un filtro (UC15).
     *
     * @post La tabella contiene il risultato di filtraPrenotazioni, già
     *       ordinato per data, ora di inizio e codice dell'aula (FI3.11).
     */
    private void aggiornaTabella() {
        String codiceAula = valoreScelto(filtroAula, vociAule, codiciAule);
        String emailDocente = valoreScelto(filtroDocente, vociDocenti, emailDocenti);
        boolean nessunFiltro = codiceAula == null && emailDocente == null;
        messaggioVuoto.setText(nessunFiltro ? NESSUNA_PRESENTE : NESSUNA_TROVATA);
        tabella.getItems().setAll(
                dipartimento.filtraPrenotazioni(codiceAula, emailDocente));
    }

    /**
     * @brief Restituisce il codice o l'email della voce scelta in un menu.
     * @param[in] menu menu a tendina
     * @param[in] voci testi di tutte le voci del menu
     * @param[in] valori codici o email, nello stesso ordine delle voci
     * @return il valore della voce scelta; null se è scelta la prima voce
     *         ("nessun filtro") o nessuna voce
     */
    private static String valoreScelto(ComboBox<String> menu, List<String> voci,
                                       List<String> valori) {
        int indice = voci.indexOf(menu.getValue());
        if (indice < 0) {
            return null;
        }
        return valori.get(indice);
    }

    /**
     * @brief Descrive una prenotazione per la finestra di conferma (IU6).
     * @param[in] p prenotazione da descrivere
     * @return denominazione, data, orario e aula della prenotazione
     */
    private static String descrivi(Prenotazione p) {
        return p.getDenominazione() + " - " + p.getData().format(FORMATO_DATA)
                + ", " + p.getOraInizio() + " - " + p.getOraFine()
                + " - Aula " + p.getAula().getCodice();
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
     * @brief Avvolge un testo nella proprietà richiesta dalle colonne.
     * @param[in] valore testo della cella
     * @return proprietà con il testo indicato
     */
    private static SimpleStringProperty testo(String valore) {
        return new SimpleStringProperty(valore);
    }

    /**
     * @brief Carica una vista FXML della cartella delle risorse del package ui.
     * @param[in] nomeFile nome del file FXML, ad esempio "NuovaPrenotazione.fxml"
     * @return il loader, già usato: getRoot() e getController() sono pronti
     * @throws IllegalStateException se il file non esiste o non è valido;
     *         è un errore di programmazione, non un errore dell'Operatore
     */
    private FXMLLoader caricaVista(String nomeFile) {
        URL posizione = getClass().getResource(nomeFile);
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
     * @brief Crea una finestra secondaria modale con lo stile comune.
     *
     * Finché è aperta, la schermata Prenotazioni non può essere usata.
     *
     * @param[in] radice contenuto della finestra
     * @param[in] titolo titolo della finestra
     * @return la finestra, pronta per showAndWait()
     */
    private Stage creaFinestra(Parent radice, String titolo) {
        Stage finestra = new Stage();
        finestra.initModality(Modality.APPLICATION_MODAL);
        finestra.initOwner(tabella.getScene().getWindow());
        finestra.setTitle(titolo);
        Scene scena = new Scene(radice);
        Navigatore.applicaStile(scena);
        finestra.setScene(scena);
        return finestra;
    }
}