package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Aula;
import com.mycompany.classroomflow.model.Dipartimento;
import com.mycompany.classroomflow.model.eccezioni.ClassroomFlowException;
import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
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
 * @brief Controller della schermata Aule (IU2).
 *
 * Gestisce la tabella delle aule (UC4), la ricerca (UC5) e l'eliminazione
 * (UC3); apre AulaFormController per l'inserimento e la modifica (UC1,
 * UC2). Non contiene regole di dominio: per ogni azione invoca un solo
 * metodo di Dipartimento e mostra gli errori con Messaggi.
 *
 * @author Giuseppe La Verghetta
 */
public class AuleController {

    /** Criteri di ricerca del menu a tendina (UC5). */
    private static final String PER_NOME = "Nome";
    private static final String PER_CODICE = "Codice";
    private static final String PER_CAPIENZA = "Capienza minima";

    private Dipartimento dipartimento;

    @FXML
    private ComboBox<String> criterio;
    @FXML
    private TextField campoRicerca;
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
    private final Label messaggioVuoto = new Label();

    /**
     * @brief Prepara colonne, menu e campo di ricerca.
     *
     * Chiamato automaticamente da JavaFX dopo il caricamento dell'FXML,
     * prima di setDipartimento.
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

        criterio.getItems().setAll(PER_NOME, PER_CODICE, PER_CAPIENZA);
        criterio.setValue(PER_NOME);

        // UC5, flusso 3b: svuotando il campo torna l'elenco completo.
        campoRicerca.textProperty().addListener((valore, prima, dopo) -> {
            if (dipartimento != null && dopo.isBlank()) {
                mostraTutte();
            }
        });
    }

    /**
     * @brief Riceve il Dipartimento dal Navigatore e mostra le aule (UC4).
     * @param[in] d modello dell'applicazione
     * @pre d != null
     * @post Il controller usa d per tutte le operazioni e la tabella
     *       mostra tutte le aule ordinate per codice.
     */
    public void setDipartimento(Dipartimento d) {
        assert d != null : "precondizione violata";
        this.dipartimento = d;
        mostraTutte();
    }

    /**
     * @brief Apre la finestra di inserimento di una nuova aula (UC1).
     * @pre setDipartimento è stato invocato.
     * @post Se l'inserimento riesce la tabella è aggiornata; altrimenti è
     *       mostrato il messaggio d'errore (IU5.1).
     */
    @FXML
    private void aggiungi() {
        apriFinestraAula(null);
    }

    /**
     * @brief Apre la finestra di modifica dell'aula selezionata (UC2).
     * @pre setDipartimento è stato invocato.
     * @post Se la modifica riesce la tabella è aggiornata; altrimenti è
     *       mostrato il messaggio d'errore (IU5.1).
     */
    @FXML
    private void modifica() {
        Aula selezionata = tabella.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            Messaggi.errore("Seleziona un'aula nella tabella.");   // UC2, flusso 3a
            return;
        }
        apriFinestraAula(selezionata);
    }

    /**
     * @brief Elimina l'aula selezionata dopo la conferma (UC3).
     *
     * Prima controlla le prenotazioni future con
     * Dipartimento.contaPrenotazioniFuturePerAula; se non ce ne sono chiede
     * conferma con Messaggi.conferma mostrando l'aula (IU6, NF3).
     *
     * @pre setDipartimento è stato invocato.
     * @post Se l'Operatore conferma e l'eliminazione riesce, l'aula non è
     *       più in tabella; altrimenti è mostrato il messaggio d'errore.
     */
    @FXML
    private void elimina() {
        Aula selezionata = tabella.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            Messaggi.errore("Seleziona un'aula nella tabella.");   // UC3, flusso 3a
            return;
        }

        int future = dipartimento.contaPrenotazioniFuturePerAula(selezionata.getCodice());
        if (future > 0) {                                          // UC3, flusso 4a
            Messaggi.errore("L'aula " + selezionata.getCodice() + " non può essere eliminata: ha "
                    + future + (future == 1 ? " prenotazione futura." : " prenotazioni future."));
            return;
        }

        if (!Messaggi.conferma(selezionata.toString())) {          // UC3, flusso 6a
            return;
        }
        try {
            dipartimento.eliminaAula(selezionata.getCodice());
        } catch (ClassroomFlowException e) {
            Messaggi.errore(e.getMessage());
        }
        mostraTutte();
    }

    /**
     * @brief Cerca le aule per nome, codice o capienza minima (UC5).
     * @pre setDipartimento è stato invocato.
     * @post La tabella mostra i risultati oppure il messaggio "Nessuna aula
     *       trovata" (IU5.3); con il campo vuoto mostra tutte le aule.
     */
    @FXML
    private void cerca() {
        String testo = campoRicerca.getText().strip();
        if (testo.isEmpty()) {
            mostraTutte();
            return;
        }

        List<Aula> risultato;
        switch (criterio.getValue()) {
            case PER_CODICE:
                risultato = dipartimento.cercaAulePerCodice(testo)
                        .map(List::of).orElse(List.of());
                break;
            case PER_CAPIENZA:
                try {
                    risultato = dipartimento.cercaAulePerCapienza(Integer.parseInt(testo));
                } catch (NumberFormatException | DatiNonValidiException e) {
                    Messaggi.errore("Capienza minima: deve essere un numero intero "
                            + "maggiore di 0.");                    // UC5, flusso 3a
                    return;
                }
                break;
            default:
                risultato = dipartimento.cercaAulePerNome(testo);
                break;
        }
        mostra(risultato, "Nessuna aula trovata");                 // UC5, flusso 4a
    }

    /**
     * @brief Mostra tutte le aule, ordinate per codice (UC4).
     */
    private void mostraTutte() {
        mostra(dipartimento.getAule(), "Nessuna aula presente");    // UC4, flusso 2a
    }

    /**
     * @brief Mette un elenco di aule nella tabella.
     * @param[in] aule aule da mostrare
     * @param[in] seVuoto messaggio da mostrare se l'elenco è vuoto (IU5.3)
     */
    private void mostra(List<Aula> aule, String seVuoto) {
        messaggioVuoto.setText(seVuoto);
        tabella.getItems().setAll(aule);
    }

    /**
     * @brief Apre la finestra AulaForm per inserire o modificare un'aula.
     * @param[in] aula aula da modificare, oppure null per una nuova aula
     * @post La finestra è chiusa e la tabella mostra l'elenco aggiornato.
     */
    private void apriFinestraAula(Aula aula) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("AulaForm.fxml"));
        Parent radice;
        try {
            radice = loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Impossibile caricare AulaForm.fxml", e);
        }

        AulaFormController form = loader.getController();
        form.setDipartimento(dipartimento);
        if (aula != null) {
            form.setAula(aula);
        }

        Stage finestra = new Stage();
        finestra.initModality(Modality.APPLICATION_MODAL);
        finestra.initOwner(tabella.getScene().getWindow());
        finestra.setTitle(aula == null ? "Aggiungi aula" : "Modifica aula");
        Scene scena = new Scene(radice);
        Navigatore.applicaStile(scena);
        finestra.setScene(scena);
        finestra.showAndWait();

        campoRicerca.clear();
        mostraTutte();
    }
}