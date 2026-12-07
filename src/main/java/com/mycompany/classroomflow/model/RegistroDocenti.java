/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.ElementoDuplicatoException;
import com.mycompany.classroomflow.model.eccezioni.ElementoNonTrovatoException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @brief Elenco dei docenti del dipartimento.
 *
 * I docenti sono memorizzati in una mappa con chiave l'email in minuscolo:
 * garantisce l'unicità richiesta da FI2.2 senza distinguere maiuscole e
 * minuscole. Gli elenchi restituiti sono copie non modificabili, ordinate
 * secondo l'ordine naturale di Docente (FI2.8).
 *
 * @invariant non esistono due docenti con la stessa email (maiuscole/minuscole ignorate)
 */
public class RegistroDocenti {

    private final Map<String, Docente> docenti = new HashMap<>();

    /**
     * @brief Aggiunge un docente al registro.
     * @param[in] d docente da aggiungere
     * @throws ElementoDuplicatoException se esiste già un docente con la stessa email
     * @pre  d != null
     * @post tuttiOrdinati() contiene d
     */
    public void aggiungi(Docente d) throws ElementoDuplicatoException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Rimuove il docente con l'email indicata.
     * @param[in] email email del docente da rimuovere (maiuscole/minuscole ignorate)
     * @throws ElementoNonTrovatoException se non esiste un docente con quell'email
     * @pre  email != null
     * @post tuttiOrdinati() non contiene più il docente rimosso
     */
    public void rimuovi(String email) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce il docente con l'email indicata.
     * @param[in] email email del docente (maiuscole/minuscole ignorate)
     * @return il docente trovato
     * @throws ElementoNonTrovatoException se non esiste un docente con quell'email
     * @pre  email != null
     */
    public Docente trova(String email) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce tutti i docenti in ordine naturale.
     * @return lista non modificabile, ordinata per cognome, poi nome (FI2.8)
     */
    public List<Docente> tuttiOrdinati() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Cerca i docenti con il cognome indicato.
     * @param[in] testo cognome da cercare (corrispondenza esatta, senza distinguere maiuscole e minuscole)
     * @return lista non modificabile, nello stesso ordine di tuttiOrdinati() (FI2.9); vuota se nessuno corrisponde
     * @pre  testo != null
     */
    public List<Docente> cercaPerCognome(String testo) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Cerca il docente con l'email indicata.
     * @param[in] email email da cercare (corrispondenza esatta, senza distinguere maiuscole e minuscole)
     * @return il docente trovato, oppure Optional vuoto (FI2.10)
     * @pre  email != null
     */
    public Optional<Docente> cercaPerEmail(String email) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}