/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
import java.io.Serializable;
import java.util.Locale;

/**
 * @brief Un'aula del dipartimento, identificata dal codice.
 *
 * Contiene i dati richiesti da ED2. Il codice è l'identificativo: non è
 * modificabile (FI1.4) ed è confrontato senza distinguere maiuscole e
 * minuscole (ED2.1).
 *
 * @invariant codice, nome ed edificio non sono vuoti
 * @invariant capienza > 0
 * @invariant il codice non cambia dopo la creazione
 * 
 * Scelte progettuali:
 * - I valori testuali vengono salvati senza spazi iniziali e finali.
 * - I valori null o vuoti generano DatiNonValidiException.
 * - Il piano accetta qualsiasi valore intero, come previsto da ED2.4.
 */

public class Aula implements Serializable {

    private static final long serialVersionUID = 1L;

    private String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;

    /**
     * @brief Crea un'aula.
     * @param[in] codice   codice univoco dell'aula, non vuoto
     * @param[in] nome     nome dell'aula, non vuoto
     * @param[in] edificio edificio in cui si trova, non vuoto
     * @param[in] piano    piano (0 piano terra, valori negativi per i piani interrati)
     * @param[in] capienza numero di posti, maggiore di 0
     * @throws DatiNonValidiException se un campo testuale è vuoto o capienza <= 0
     * @pre  codice, nome ed edificio non sono null
     * @post gli attributi testuali contengono i valori senza spazi iniziali e finali
     * @post piano e capienza contengono i valori indicati
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza)
            throws DatiNonValidiException {
        verificaTesto(codice, "codice");
        verificaDati(nome, edificio, capienza);

        this.codice = codice.trim();
        this.nome = nome.trim();
        this.edificio = edificio.trim();
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * @brief Modifica i dati dell'aula; il codice non è modificabile.
     * @param[in] nome     nuovo nome, non vuoto
     * @param[in] edificio nuovo edificio, non vuoto
     * @param[in] piano    nuovo piano
     * @param[in] capienza nuova capienza, maggiore di 0
     * @throws DatiNonValidiException se un campo testuale è vuoto o capienza <= 0
     * @pre  nome ed edificio non sono null
     * @post getNome(), getEdificio(), getPiano() e getCapienza() restituiscono i valori indicati
     * @post getCodice() restituisce lo stesso valore di prima
     */
    public void modifica(String nome, String edificio, int piano, int capienza)
            throws DatiNonValidiException {
        // valida PRIMA di assegnare, così un errore non cambia l'aula
        verificaDati(nome, edificio, capienza);
        this.nome = nome.trim();
        this.edificio = edificio.trim();
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * @brief Restituisce il codice dell'aula.
     * @return il codice, come inserito alla creazione
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return il nome, non vuoto
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return l'edificio, non vuoto
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano dell'aula.
     * @return il piano (0 piano terra, valori negativi per i piani interrati)
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * @return il numero di posti, maggiore di 0
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Confronta due aule per codice, senza distinguere maiuscole e minuscole.
     * @param[in] o oggetto da confrontare
     * @return true se o è un'Aula con lo stesso codice
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Aula)) {
            return false;
        }
        
        Aula altra = (Aula) o;
        return chiave().equals(altra.chiave());
    }

    /**
     * @brief Calcola l'hash coerente con equals.
     * @return hash calcolato sul codice in maiuscolo
     * @post aule uguali (equals) hanno lo stesso hash
     */
    @Override
    public int hashCode() {
        return chiave().hashCode();
    }

    /**
     * @brief Restituisce una descrizione testuale dell'aula.
     * @return stringa con codice, nome, edificio, piano e capienza
     */
    @Override
    public String toString() {
        return codice + " - " + nome +
                " (" + edificio + ", piano " + piano + ", " + capienza + " posti)";
    }
    
    // helper privati
    /** Chiave di confronto: codice in maiuscolo, indipendente dalla lingua (ED2.1). */
    private String chiave() {
        return codice.toUpperCase(Locale.ROOT);
    }

    /** Rifiuta valori null o vuoti (solo spazi inclusi). */
    private static void verificaTesto(String valore, String campo)
            throws DatiNonValidiException {
        if (valore == null || valore.isBlank()) {
            throw new DatiNonValidiException("Il campo " + campo + " non può essere vuoto");
        }
    }

    /** Controlli comuni a costruttore e modifica (ED2.2, ED2.3, ED2.5). */
    private static void verificaDati(String nome, String edificio, int capienza)
            throws DatiNonValidiException {
        verificaTesto(nome, "nome");
        verificaTesto(edificio, "edificio");
        if (capienza <= 0) {
            throw new DatiNonValidiException("La capienza deve essere un numero intero maggiore di 0");
        }
    }
    
}