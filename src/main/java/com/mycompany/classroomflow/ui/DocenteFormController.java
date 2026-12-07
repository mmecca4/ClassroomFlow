package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Dipartimento;
import javafx.fxml.FXML;

/**
 * @brief Controller della finestra di inserimento e modifica di un docente (IU3.1).
 *
 * La stessa finestra serve per UC6 e UC7: in modifica i campi sono già
 * compilati e l'email, che identifica il docente, non è modificabile.
 */
public class DocenteFormController {

    private Dipartimento dipartimento;

    /**
     * @brief Riceve il Dipartimento da DocentiController.
     * @param[in] d modello dell'applicazione
     * @pre d != null
     * @post Il controller usa d per tutte le operazioni.
     */
    public void setDipartimento(Dipartimento d) {
        this.dipartimento = d;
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
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Chiude la finestra senza salvare.
     * @pre Nessuna.
     * @post La finestra è chiusa e i dati non sono modificati.
     */
    @FXML
    private void annulla() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}