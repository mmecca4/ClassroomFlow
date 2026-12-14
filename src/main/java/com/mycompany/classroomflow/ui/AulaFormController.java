package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Aula;
import com.mycompany.classroomflow.model.Dipartimento;
import com.mycompany.classroomflow.model.eccezioni.ClassroomFlowException;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * @brief Controller della finestra di inserimento e modifica di un'aula (IU2.1).
 *
 * La stessa finestra serve per UC1 e UC2: in modifica i campi sono già
 * compilati e il codice, che identifica l'aula, non è modificabile.
 *
 * @author Giuseppe La Verghetta
 */
public class AulaFormController {

    private Dipartimento dipartimento;

    /** true se la finestra modifica un'aula esistente (UC2). */
    private boolean inModifica;

    @FXML
    private TextField campoCodice;
    @FXML
    private TextField campoNome;
    @FXML
    private TextField campoEdificio;
    @FXML
    private TextField campoPiano;
    @FXML
    private TextField campoCapienza;

    /**
     * @brief Riceve il Dipartimento da AuleController.
     * @param[in] d modello dell'applicazione
     * @pre d != null
     * @post Il controller usa d per tutte le operazioni.
     */
    public void setDipartimento(Dipartimento d) {
        assert d != null : "precondizione violata";
        this.dipartimento = d;
    }

    /**
     * @brief Prepara la finestra per la modifica di un'aula esistente (UC2).
     * @param[in] aula aula da modificare
     * @pre aula != null
     * @post I campi contengono i dati dell'aula e il codice non è
     *       modificabile.
     */
    public void setAula(Aula aula) {
        assert aula != null : "precondizione violata";
        inModifica = true;
        campoCodice.setText(aula.getCodice());
        campoCodice.setDisable(true);
        campoNome.setText(aula.getNome());
        campoEdificio.setText(aula.getEdificio());
        campoPiano.setText(String.valueOf(aula.getPiano()));
        campoCapienza.setText(String.valueOf(aula.getCapienza()));
    }

    /**
     * @brief Salva l'aula con i dati inseriti (UC1 o UC2).
     *
     * Invoca Dipartimento.aggiungiAula o Dipartimento.modificaAula.
     *
     * @pre setDipartimento è stato invocato.
     * @post Se l'operazione riesce la finestra si chiude; altrimenti resta
     *       aperta ed è mostrato il messaggio d'errore con il campo errato o
     *       il codice duplicato (IU5.1).
     */
    @FXML
    private void salva() {
        int piano;
        int capienza;
        try {
            piano = Integer.parseInt(campoPiano.getText().strip());
        } catch (NumberFormatException e) {
            Messaggi.errore("Piano: deve essere un numero intero (ad esempio 0, 1, -1).");
            return;
        }
        try {
            capienza = Integer.parseInt(campoCapienza.getText().strip());
        } catch (NumberFormatException e) {
            Messaggi.errore("Capienza: deve essere un numero intero maggiore di 0.");
            return;
        }

        try {
            if (inModifica) {
                dipartimento.modificaAula(campoCodice.getText(), campoNome.getText(),
                        campoEdificio.getText(), piano, capienza);
            } else {
                dipartimento.aggiungiAula(campoCodice.getText(), campoNome.getText(),
                        campoEdificio.getText(), piano, capienza);
            }
            chiudi();
        } catch (ClassroomFlowException e) {
            Messaggi.errore(e.getMessage());   // dati non validi, codice duplicato, salvataggio
        }
    }

    /**
     * @brief Chiude la finestra senza salvare.
     * @pre Nessuna.
     * @post La finestra è chiusa e i dati non sono modificati.
     */
    @FXML
    private void annulla() {
        chiudi();
    }

    /**
     * @brief Chiude la finestra del form.
     */
    private void chiudi() {
        ((Stage) campoCodice.getScene().getWindow()).close();
    }
}