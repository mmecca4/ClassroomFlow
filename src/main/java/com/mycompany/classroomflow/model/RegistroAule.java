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
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * @brief Elenco delle aule del dipartimento.
 *
 * Le aule sono memorizzate in una TreeMap con chiave il codice in maiuscolo:
 * la stessa struttura garantisce l'unicità del codice senza distinguere
 * maiuscole e minuscole (FI1.2) e l'ordinamento per codice (FI1.8).
 * Gli elenchi restituiti sono copie non modificabili.
 *
 * @invariant non esistono due aule con lo stesso codice (maiuscole/minuscole ignorate)
 *
 * @author Michele Manganiello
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
        String chiave = chiave(a.getCodice());
        if (aule.containsKey(chiave)) {
            throw new ElementoDuplicatoException("Esiste già un'aula con codice " + a.getCodice());
        }
        aule.put(chiave, a);
    }

    /**
     * @brief Rimuove l'aula con il codice indicato.
     * @param[in] codice codice dell'aula da rimuovere (maiuscole/minuscole ignorate)
     * @throws ElementoNonTrovatoException se non esiste un'aula con quel codice
     * @pre  codice != null
     * @post tutte() non contiene più l'aula rimossa
     */
    public void rimuovi(String codice) throws ElementoNonTrovatoException {
        if (aule.remove(chiave(codice)) == null) {
            throw new ElementoNonTrovatoException("Nessuna aula con codice " + codice);
        }
    }

    /**
     * @brief Restituisce l'aula con il codice indicato.
     * @param[in] codice codice dell'aula (maiuscole/minuscole ignorate)
     * @return l'aula trovata
     * @throws ElementoNonTrovatoException se non esiste un'aula con quel codice
     * @pre  codice != null
     */
    public Aula trova(String codice) throws ElementoNonTrovatoException {
        Aula a = aule.get(chiave(codice));
        if (a == null) {
            throw new ElementoNonTrovatoException("Nessuna aula con codice " + codice);
        }
        return a;
    }

    /**
     * @brief Restituisce tutte le aule ordinate per codice.
     * @return lista non modificabile, ordinata per codice (FI1.8)
     */
    public List<Aula> tutte() {
        return List.copyOf(aule.values());
    }

    /**
     * @brief Cerca le aule il cui nome contiene il testo indicato.
     * @param[in] testo testo da cercare (corrispondenza parziale, senza distinguere maiuscole e minuscole)
     * @return lista non modificabile di aule, ordinata per codice; vuota se nessuna corrisponde
     * @pre  testo != null
     * @note Un testo vuoto o composto solo da spazi restituisce tutte le aule,
     *       perché la stringa vuota è contenuta in ogni nome.
     */
    public List<Aula> cercaPerNome(String testo) {
        String cercato = testo.trim().toLowerCase(Locale.ROOT);
        return aule.values().stream()
                .filter(a -> a.getNome().toLowerCase(Locale.ROOT).contains(cercato))
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * @brief Cerca l'aula con il codice indicato.
     * @param[in] codice codice da cercare (corrispondenza esatta, maiuscole/minuscole ignorate)
     * @return l'aula trovata, oppure Optional vuoto
     * @pre  codice != null
     */
    public Optional<Aula> cercaPerCodice(String codice) {
        return Optional.ofNullable(aule.get(chiave(codice)));
    }

    /**
     * @brief Cerca le aule con capienza maggiore o uguale a quella indicata.
     * @param[in] n capienza minima, maggiore di 0
     * @return lista non modificabile di aule, ordinata per codice; vuota se nessuna corrisponde
     * @throws DatiNonValidiException se n <= 0
     */
    public List<Aula> cercaPerCapienzaMinima(int n) throws DatiNonValidiException {
        if (n <= 0) {
            throw new DatiNonValidiException("La capienza minima deve essere un numero intero maggiore di 0");
        }
        return aule.values().stream()
                .filter(a -> a.getCapienza() >= n)
                .collect(Collectors.toUnmodifiableList());
    }
    
    /**
     * @brief Calcola la chiave della mappa.
     * @param[in] codice codice dell'aula
     * @return il codice senza spazi esterni, in maiuscolo (FI1.2)
     */
    private static String chiave(String codice) {
        return codice.trim().toUpperCase(Locale.ROOT);
    }
}