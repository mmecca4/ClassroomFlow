package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Dipartimento;
import com.mycompany.classroomflow.model.Docente;
import com.mycompany.classroomflow.model.eccezioni.ClassroomFlowException;
import java.io.IOException;
import java.util.List;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @brief Controller della schermata Docenti (IU3).
 *
 * Gestisce la tabella dei docenti (UC9), la ricerca (UC10) e
 * l'eliminazione (UC8); apre DocenteFormController per l'inserimento e la
 * modifica (UC6, UC7). Non contiene regole di dominio: per ogni azione
 * invoca un solo metodo di Dipartimento e mostra gli errori con Messaggi.
 *
 * @author Giuseppe La Verghetta
 */
public class DocentiController {

    /** Criteri di ricerca del menu a tendina (UC10). */
    private static final String PER_COGNOME = "Cognome";
    private static final String PER_EMAIL = "Email";

    private Dipartimento dipartimento;

    @FXML
    private ComboBox<String> criterio;
    @FXML
    private TextField campoRicerca;
    @FXML
    private TableView<Docente> tabella;
    @FXML
    private TableColumn<Docente, String> colonnaCognome;
    @FXML
    private TableColumn<Docente, String> colonnaNome;
    @FXML
    private TableColumn<Docente, String> colonnaEmail;

    /** Messaggio mostrato al posto della tabella vuota (IU5.3). */
    private final Label messaggioVuoto = new Label();

    /**
     * @brief Prepara colonne, menu e campo di ricerca.
     *
     * Chiamato automaticamente da JavaFX dopo il caricamento dell'FXML,
     * prima di setDipartimento.
     */
    @FXML
    private void initialize() {
        colonnaCognome.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getCognome()));
        colonnaNome.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getNome()));
        colonnaEmail.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getEmail()));

        messaggioVuoto.getStyleClass().add("messaggio-vuoto");
        tabella.setPlaceholder(messaggioVuoto);

        criterio.getItems().setAll(PER_COGNOME, PER_EMAIL);
        criterio.setValue(PER_COGNOME);

        // UC10, flusso 3a: svuotando il campo torna l'elenco completo.
        campoRicerca.textProperty().addListener((valore, prima, dopo) -> {
            if (dipartimento != null && dopo.isBlank()) {
                mostraTutti();
            }
        });
    }

    /**
     * @brief Riceve il Dipartimento dal Navigatore e mostra i docenti (UC9).
     * @param[in] d modello dell'applicazione
     * @pre d != null
     * @post Il controller usa d per tutte le operazioni e la tabella
     *       mostra tutti i docenti ordinati per cognome e nome.
     */
    public void setDipartimento(Dipartimento d) {
        assert d != null : "precondizione violata";
        this.dipartimento = d;
        mostraTutti();
    }

    /**
     * @brief Apre la finestra di inserimento di un nuovo docente (UC6).
     * @pre setDipartimento è stato invocato.
     * @post Se l'inserimento riesce la tabella è aggiornata; altrimenti è
     *       mostrato il messaggio d'errore (IU5.1).
     */
    @FXML
    private void aggiungi() {
        apriFinestraDocente(null);
    }

    /**
     * @brief Apre la finestra di modifica del docente selezionato (UC7).
     * @pre setDipartimento è stato invocato.
     * @post Se la modifica riesce la tabella è aggiornata; altrimenti è
     *       mostrato il messaggio d'errore (IU5.1).
     */
    @FXML
    private void modifica() {
        Docente selezionato = tabella.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            Messaggi.errore("Seleziona un docente nella tabella.");   // UC7, flusso 3a
            return;
        }
        apriFinestraDocente(selezionato);
    }

    /**
     * @brief Elimina il docente selezionato dopo la conferma (UC8).
     *
     * Prima controlla le prenotazioni future con
     * Dipartimento.contaPrenotazioniFuturePerDocente; se non ce ne sono
     * chiede conferma con Messaggi.conferma mostrando il docente (IU6, NF3).
     *
     * @pre setDipartimento è stato invocato.
     * @post Se l'Operatore conferma e l'eliminazione riesce, il docente non
     *       è più in tabella; altrimenti è mostrato il messaggio d'errore.
     */
    @FXML
    private void elimina() {
        Docente selezionato = tabella.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            Messaggi.errore("Seleziona un docente nella tabella.");   // UC8, flusso 3a
            return;
        }

        int future = dipartimento.contaPrenotazioniFuturePerDocente(selezionato.getEmail());
        if (future > 0) {                                             // UC8, flusso 4a
            Messaggi.errore("Il docente " + selezionato.getNome() + " " + selezionato.getCognome()
                    + " non può essere eliminato: è responsabile di " + future
                    + (future == 1 ? " prenotazione futura." : " prenotazioni future."));
            return;
        }

        if (!Messaggi.conferma(selezionato.toString())) {             // UC8, flusso 6a
            return;
        }
        try {
            dipartimento.eliminaDocente(selezionato.getEmail());
        } catch (ClassroomFlowException e) {
            Messaggi.errore(e.getMessage());
        }
        mostraTutti();
    }

    /**
     * @brief Cerca i docenti per cognome o per email (UC10).
     * @pre setDipartimento è stato invocato.
     * @post La tabella mostra i risultati oppure il messaggio "Nessun
     *       docente trovato" (IU5.3); con il campo vuoto mostra tutti i
     *       docenti.
     */
    @FXML
    private void cerca() {
        String testo = campoRicerca.getText().strip();
        if (testo.isEmpty()) {
            mostraTutti();
            return;
        }

        List<Docente> risultato;
        if (PER_EMAIL.equals(criterio.getValue())) {
            risultato = dipartimento.cercaDocentiPerEmail(testo)
                    .map(List::of).orElse(List.of());
        } else {
            risultato = dipartimento.cercaDocentiPerCognome(testo);
        }
        mostra(risultato, "Nessun docente trovato");                  // UC10, flusso 4a
    }

    /**
     * @brief Mostra tutti i docenti, ordinati per cognome e nome (UC9).
     */
    private void mostraTutti() {
        mostra(dipartimento.getDocentiOrdinati(), "Nessun docente presente");   // UC9, flusso 2a
    }

    /**
     * @brief Mette un elenco di docenti nella tabella.
     * @param[in] docenti docenti da mostrare
     * @param[in] seVuoto messaggio da mostrare se l'elenco è vuoto (IU5.3)
     */
    private void mostra(List<Docente> docenti, String seVuoto) {
        messaggioVuoto.setText(seVuoto);
        tabella.getItems().setAll(docenti);
    }

    /**
     * @brief Apre la finestra DocenteForm per inserire o modificare un docente.
     * @param[in] docente docente da modificare, oppure null per un nuovo docente
     * @post La finestra è chiusa e la tabella mostra l'elenco aggiornato.
     */
    private void apriFinestraDocente(Docente docente) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("DocenteForm.fxml"));
        Parent radice;
        try {
            radice = loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile caricare DocenteForm.fxml", e);
        }

        DocenteFormController form = loader.getController();
        form.setDipartimento(dipartimento);
        if (docente != null) {
            form.setDocente(docente);
        }

        Stage finestra = new Stage();
        finestra.initModality(Modality.APPLICATION_MODAL);
        finestra.initOwner(tabella.getScene().getWindow());
        finestra.setTitle(docente == null ? "Aggiungi docente" : "Modifica docente");
        Scene scena = new Scene(radice);
        Navigatore.applicaStile(scena);
        finestra.setScene(scena);
        finestra.showAndWait();

        campoRicerca.clear();
        mostraTutti();
    }
}