package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Dipartimento;
import com.mycompany.classroomflow.model.Docente;
import com.mycompany.classroomflow.model.eccezioni.ClassroomFlowException;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * @brief Controller della finestra di inserimento e modifica di un docente (IU3.1).
 *
 * La stessa finestra serve per UC6 e UC7: in modifica i campi sono già
 * compilati e l'email, che identifica il docente, non è modificabile.
 *
 * @author Giuseppe La Verghetta
 */
public class DocenteFormController {

    private Dipartimento dipartimento;

    /** true se la finestra modifica un docente esistente (UC7). */
    private boolean inModifica;

    @FXML
    private TextField campoEmail;
    @FXML
    private TextField campoNome;
    @FXML
    private TextField campoCognome;

    /**
     * @brief Riceve il Dipartimento da DocentiController.
     * @param[in] d modello dell'applicazione
     * @pre d != null
     * @post Il controller usa d per tutte le operazioni.
     */
    public void setDipartimento(Dipartimento d) {
        assert d != null : "precondizione violata";
        this.dipartimento = d;
    }

    /**
     * @brief Prepara la finestra per la modifica di un docente esistente (UC7).
     * @param[in] docente docente da modificare
     * @pre docente != null
     * @post I campi contengono i dati del docente e l'email non è
     *       modificabile.
     */
    public void setDocente(Docente docente) {
        assert docente != null : "precondizione violata";
        inModifica = true;
        campoEmail.setText(docente.getEmail());
        campoEmail.setDisable(true);
        campoNome.setText(docente.getNome());
        campoCognome.setText(docente.getCognome());
    }

    /**
     * @brief Salva il docente con i dati inseriti (UC6 o UC7).
     *
     * Invoca Dipartimento.aggiungiDocente o Dipartimento.modificaDocente.
     *
     * @pre setDipartimento è stato invocato.
     * @post Se l'operazione riesce la finestra si chiude; altrimenti resta
     *       aperta ed è mostrato il messaggio d'errore con il campo errato o
     *       l'email duplicata (IU5.1).
     */
    @FXML
    private void salva() {
        try {
            if (inModifica) {
                dipartimento.modificaDocente(campoEmail.getText(), campoNome.getText(),
                        campoCognome.getText());
            } else {
                dipartimento.aggiungiDocente(campoEmail.getText(), campoNome.getText(),
                        campoCognome.getText());
            }
            chiudi();
        } catch (ClassroomFlowException e) {
            Messaggi.errore(e.getMessage());   // dati non validi, email duplicata, salvataggio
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
        ((Stage) campoEmail.getScene().getWindow()).close();
    }
}