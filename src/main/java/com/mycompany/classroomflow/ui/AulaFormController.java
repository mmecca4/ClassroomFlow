package com.mycompany.classroomflow.ui;

import com.mycompany.classroomflow.model.Dipartimento;
import javafx.fxml.FXML;

/**
 * @brief Controller della finestra di inserimento e modifica di un'aula (IU2.1).
 *
 * La stessa finestra serve per UC1 e UC2: in modifica i campi sono già
 * compilati e il codice, che identifica l'aula, non è modificabile.
 */
public class AulaFormController {

    private Dipartimento dipartimento;

    /**
     * @brief Riceve il Dipartimento da AuleController.
     * @param[in] d modello dell'applicazione
     * @pre d != null
     * @post Il controller usa d per tutte le operazioni.
     */
    public void setDipartimento(Dipartimento d) {
        this.dipartimento = d;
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