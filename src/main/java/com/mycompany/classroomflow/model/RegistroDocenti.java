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
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * @brief Elenco dei docenti del dipartimento.
 *
 * I docenti sono memorizzati in una mappa con chiave l'email in minuscolo:
 * garantisce l'unicità richiesta da FI2.2 senza distinguere maiuscole e
 * minuscole. Gli elenchi restituiti sono copie non modificabili, ordinate
 * secondo l'ordine naturale di Docente (FI2.8).
 *
 * @invariant non esistono due docenti con la stessa email (maiuscole/minuscole ignorate)
 *
 * @author Michele Manganiello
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
        String chiave = chiave(d.getEmail());
        if (docenti.containsKey(chiave)) {
            throw new ElementoDuplicatoException("Esiste già un docente con email " + d.getEmail());
        }
        docenti.put(chiave, d);
    }

    /**
     * @brief Rimuove il docente con l'email indicata.
     * @param[in] email email del docente da rimuovere (maiuscole/minuscole ignorate)
     * @throws ElementoNonTrovatoException se non esiste un docente con quell'email
     * @pre  email != null
     * @post tuttiOrdinati() non contiene più il docente rimosso
     */
    public void rimuovi(String email) throws ElementoNonTrovatoException {
        if (docenti.remove(chiave(email)) == null) {
            throw new ElementoNonTrovatoException("Nessun docente con email " + email);
        }
    }

    /**
     * @brief Restituisce il docente con l'email indicata.
     * @param[in] email email del docente (maiuscole/minuscole ignorate)
     * @return il docente trovato
     * @throws ElementoNonTrovatoException se non esiste un docente con quell'email
     * @pre  email != null
     */
    public Docente trova(String email) throws ElementoNonTrovatoException {
        Docente d = docenti.get(chiave(email));
        if (d == null) {
            throw new ElementoNonTrovatoException("Nessun docente con email " + email);
        }
        return d;
    }

    /**
     * @brief Restituisce tutti i docenti in ordine naturale.
     * @return lista non modificabile, ordinata per cognome, poi nome, poi
     *         email (FI2.8)
     */
    public List<Docente> tuttiOrdinati() {
        return docenti.values().stream()
                .sorted()
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * @brief Cerca i docenti con il cognome indicato.
     *
     * La ricerca è a corrispondenza esatta, senza distinguere maiuscole e
     * minuscole, e usa lo stesso ordine di tuttiOrdinati() (FI2.9).
     *
     * @param[in] testo cognome da cercare
     * @return lista non modificabile, nello stesso ordine di tuttiOrdinati();
     *         vuota se nessuno corrisponde
     * @pre  testo != null
     * @note Una stringa vuota o composta solo da spazi non corrisponde ad
     *       alcun cognome e restituisce una lista vuota.
     */
    public List<Docente> cercaPerCognome(String testo) {
        String cercato = testo.trim();
        return docenti.values().stream()
                .filter(d -> d.getCognome().equalsIgnoreCase(cercato))
                .sorted()
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * @brief Cerca il docente con l'email indicata.
     * @param[in] email email da cercare (corrispondenza esatta, senza distinguere maiuscole e minuscole)
     * @return il docente trovato, oppure Optional vuoto (FI2.10)
     * @pre  email != null
     * @note Una stringa vuota o composta solo da spazi restituisce Optional vuoto.
     */
    public Optional<Docente> cercaPerEmail(String email) {
        return Optional.ofNullable(docenti.get(chiave(email)));
    }
    
    // helper privato
    /**
     * @brief Calcola la chiave della mappa.
     * @param[in] email email del docente
     * @return l'email senza spazi esterni, in minuscolo (FI2.2)
     */
    private static String chiave(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}