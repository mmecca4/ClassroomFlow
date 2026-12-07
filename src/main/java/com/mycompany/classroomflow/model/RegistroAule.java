/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
import com.mycompany.classroomflow.model.eccezioni.ElementoDuplicatoException;
import com.mycompany.classroomflow.model.eccezioni.ElementoNonTrovatoException;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;

/**
 * @brief Elenco delle aule del dipartimento.
 *
 * Le aule sono memorizzate in una TreeMap con chiave il codice in maiuscolo:
 * la stessa struttura garantisce l'unicità del codice senza distinguere
 * maiuscole e minuscole (FI1.2) e l'ordinamento per codice (FI1.8).
 * Gli elenchi restituiti sono copie non modificabili.
 *
 * @invariant non esistono due aule con lo stesso codice (maiuscole/minuscole ignorate)
 */
public class RegistroAule {

    private final TreeMap<String, Aula> aule = new TreeMap<>();

    /**
     * @brief Aggiunge un'aula al registro.
     * @param[in] a aula da aggiungere
     * @throws ElementoDuplicatoException se esiste già un'aula con lo stesso codice
     * @pre  a != null
     * @post tutte() contiene a
     */
    public void aggiungi(Aula a) throws ElementoDuplicatoException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Rimuove l'aula con il codice indicato.
     * @param[in] codice codice dell'aula da rimuovere (maiuscole/minuscole ignorate)
     * @throws ElementoNonTrovatoException se non esiste un'aula con quel codice
     * @pre  codice != null
     * @post tutte() non contiene più l'aula rimossa
     */
    public void rimuovi(String codice) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce l'aula con il codice indicato.
     * @param[in] codice codice dell'aula (maiuscole/minuscole ignorate)
     * @return l'aula trovata
     * @throws ElementoNonTrovatoException se non esiste un'aula con quel codice
     * @pre  codice != null
     */
    public Aula trova(String codice) throws ElementoNonTrovatoException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce tutte le aule ordinate per codice.
     * @return lista non modificabile, ordinata per codice (FI1.8)
     */
    public List<Aula> tutte() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Cerca le aule il cui nome contiene il testo indicato.
     * @param[in] testo testo da cercare (corrispondenza parziale, senza distinguere maiuscole e minuscole)
     * @return lista non modificabile di aule, ordinata per codice; vuota se nessuna corrisponde
     * @pre  testo != null
     */
    public List<Aula> cercaPerNome(String testo) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Cerca l'aula con il codice indicato.
     * @param[in] codice codice da cercare (corrispondenza esatta, maiuscole/minuscole ignorate)
     * @return l'aula trovata, oppure Optional vuoto
     * @pre  codice != null
     */
    public Optional<Aula> cercaPerCodice(String codice) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Cerca le aule con capienza maggiore o uguale a quella indicata.
     * @param[in] n capienza minima, maggiore di 0
     * @return lista non modificabile di aule, ordinata per codice; vuota se nessuna corrisponde
     * @throws DatiNonValidiException se n <= 0
     */
    public List<Aula> cercaPerCapienzaMinima(int n) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}