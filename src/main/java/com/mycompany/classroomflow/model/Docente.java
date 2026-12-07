/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
import java.io.Serializable;

/**
 * @brief Un docente, identificato dall'email istituzionale.
 *
 * Contiene i dati richiesti da ED1. L'email è l'identificativo: non è
 * modificabile (FI2.4) ed è confrontata senza distinguere maiuscole e
 * minuscole (ED1.1). L'ordine naturale è per cognome, poi per nome, poi
 * per email (maiuscole/minuscole ignorate), così da essere coerente con equals.
 *
 * @invariant l'email ha il formato nome\@dominio
 * @invariant nome e cognome non sono vuoti
 * @invariant l'email non cambia dopo la creazione
 */
public class Docente implements Serializable, Comparable<Docente> {

    private static final long serialVersionUID = 1L;

    private String email;
    private String nome;
    private String cognome;

    /**
     * @brief Crea un docente.
     * @param[in] email   email istituzionale, nel formato nome\@dominio
     * @param[in] nome    nome, non vuoto
     * @param[in] cognome cognome, non vuoto
     * @throws DatiNonValidiException se l'email non è valida o nome/cognome sono vuoti
     * @pre  email, nome e cognome non sono null
     * @post gli attributi hanno i valori indicati
     */
    public Docente(String email, String nome, String cognome) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Modifica nome e cognome; l'email non è modificabile.
     * @param[in] nome    nuovo nome, non vuoto
     * @param[in] cognome nuovo cognome, non vuoto
     * @throws DatiNonValidiException se nome o cognome sono vuoti
     * @pre  nome e cognome non sono null
     * @post getNome() e getCognome() restituiscono i valori indicati
     * @post getEmail() restituisce lo stesso valore di prima
     */
    public void modifica(String nome, String cognome) throws DatiNonValidiException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce l'email del docente.
     * @return l'email, come inserita alla creazione
     */
    public String getEmail() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return il nome, non vuoto
     */
    public String getNome() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return il cognome, non vuoto
     */
    public String getCognome() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Confronta due docenti per ordine naturale (FI2.8).
     * @param[in] altro docente con cui confrontare
     * @return negativo, zero o positivo secondo l'ordine per cognome, poi nome,
     *         poi email, ignorando maiuscole e minuscole
     * @pre  altro != null
     * @post il risultato è 0 se e solo se equals(altro) è true
     */
    @Override
    public int compareTo(Docente altro) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Confronta due docenti per email, senza distinguere maiuscole e minuscole.
     * @param[in] o oggetto da confrontare
     * @return true se o è un Docente con la stessa email
     */
    @Override
    public boolean equals(Object o) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Calcola l'hash coerente con equals.
     * @return hash calcolato sull'email in minuscolo
     * @post docenti uguali (equals) hanno lo stesso hash
     */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce una descrizione testuale del docente.
     * @return stringa con cognome, nome ed email
     */
    @Override
    public String toString() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}