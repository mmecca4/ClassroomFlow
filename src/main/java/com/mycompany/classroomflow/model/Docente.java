/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
import java.io.Serializable;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * @brief Un docente, identificato dall'email istituzionale.
 *
 * Contiene i dati richiesti da ED1. L'email è l'identificativo: non è
 * modificabile (FI2.4) ed è confrontata senza distinguere maiuscole e
 * minuscole (ED1.1). L'ordine naturale è per cognome, poi per nome, poi
 * per email (maiuscole/minuscole ignorate), per garantire un ordinamento
 * deterministico anche quando cognome e nome coincidono.
 * 
 * @invariant l'email ha il formato nome\@dominio
 * @invariant nome e cognome non sono vuoti
 * @invariant l'email non cambia dopo la creazione
 *
 * @author Michele Manganiello
 */
public class Docente implements Serializable, Comparable<Docente> {

    private static final long serialVersionUID = 1L;

    private final String email;
    private String nome;
    private String cognome;

    /**
     * @brief Crea un docente.
     * @param[in] email   email istituzionale, nel formato nome\@dominio
     * @param[in] nome    nome, non vuoto
     * @param[in] cognome cognome, non vuoto
     * @throws DatiNonValidiException se l'email non è valida o nome/cognome sono null o vuoti
     * @pre  Nessuna (i valori sono validati dal costruttore)
     * @post gli attributi testuali contengono i valori senza spazi iniziali e finali
     * @post l'email rispetta il formato nome\@dominio
     */
    public Docente(String email, String nome, String cognome) throws DatiNonValidiException {
        verificaEmail(email);
        verificaNomi(nome, cognome);
        
        this.email = email.trim();
        this.nome = nome.trim();
        this.cognome = cognome.trim();
    }

    /**
     * @brief Modifica nome e cognome; l'email non è modificabile.
     * @param[in] nome    nuovo nome, non vuoto
     * @param[in] cognome nuovo cognome, non vuoto
     * @throws DatiNonValidiException se nome o cognome sono null o vuoti
     * @pre  Nessuna (i valori sono validati dal metodo)
     * @post getNome() e getCognome() restituiscono i valori senza spazi iniziali e finali
     * @post getEmail() restituisce lo stesso valore di prima
     */
    public void modifica(String nome, String cognome) throws DatiNonValidiException {
        // valida prima di assegnare
        verificaNomi(nome, cognome);
        
        this.nome = nome.trim();
        this.cognome = cognome.trim();
    }

    /**
     * @brief Restituisce l'email del docente.
     * @return l'email, come inserita alla creazione
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return il nome, non vuoto
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return il cognome, non vuoto
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Confronta due docenti per ordine naturale (FI2.8).
     * @param[in] altro docente con cui confrontare
     * @return negativo, zero o positivo secondo l'ordine per cognome, poi nome,
     *         poi email, ignorando maiuscole e minuscole
     * @pre  altro != null
     * @post il risultato è 0 solo se i due docenti hanno cognome, nome ed email
     *       uguali (maiuscole e minuscole ignorate)
     * @note L'ordine include cognome e nome, mentre equals confronta solo
     *       l'email: due docenti con la stessa email ma nomi diversi possono
     *       risultare uguali per equals e diversi per compareTo. Non usare
     *       Docente come chiave di TreeSet/TreeMap se i nomi possono cambiare.
     *       Per riassumere la differenza tra compareTo ed equals:
     *       compareTo restituisce 0 solo per docenti con cognome, nome ed email uguali;
     *       non vale il viceversa, perché equals confronta solo l'email.
     */
    @Override
    public int compareTo(Docente altro) {
        // cognome, poi nome, poi email, ignorando maiuscole/minuscole
        int risultato = cognome.compareToIgnoreCase(altro.cognome);
        if (risultato != 0) {
            return risultato;
        }
        risultato = nome.compareToIgnoreCase(altro.nome);
        if (risultato != 0) {
            return risultato;
        }
        return email.compareToIgnoreCase(altro.email);
    }

    /**
     * @brief Confronta due docenti per email, senza distinguere maiuscole e minuscole.
     * @param[in] o oggetto da confrontare
     * @return true se o è un Docente con la stessa email
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Docente)) {
            return false;
        }
        Docente altro = (Docente) o;
        return chiave().equals(altro.chiave());
    }

    /**
     * @brief Calcola l'hash coerente con equals.
     * @return hash calcolato sull'email in minuscolo
     * @post docenti uguali (equals) hanno lo stesso hash
     */
    @Override
    public int hashCode() {
        return chiave().hashCode();
    }

    /**
     * @brief Restituisce una descrizione testuale del docente.
     * @return stringa con cognome, nome ed email
     */
    @Override
    public String toString() {
        return cognome + " " + nome + " (" + email + ")";
    }
    
    // helper privati
    /**
     * Formato nome\@dominio. ED1.1 non impone la presenza di un punto nel
     * dominio, quindi sono accettati anche indirizzi come a\@b.
     */
    private static final Pattern FORMATO_EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+");

    /**
     * @brief Calcola la chiave di confronto del docente.
     * @return l'email in minuscolo, indipendente dalla lingua (ED1.1)
     */
    private String chiave() {
        return email.toLowerCase(Locale.ROOT);
    }

    /**
     * @brief Rifiuta i valori null o vuoti (solo spazi inclusi).
     * @param[in] valore valore da verificare
     * @param[in] campo nome del campo, usato nel messaggio d'errore
     * @throws DatiNonValidiException se valore è null o composto solo da spazi
     */
    private static void verificaTesto(String valore, String campo)
            throws DatiNonValidiException {
        if (valore == null || valore.isBlank()) {
            throw new DatiNonValidiException("Il campo " + campo + " non può essere vuoto");
        }
    }

    /**
     * @brief Verifica che l'email abbia il formato nome\@dominio (ED1.1).
     * @param[in] email email da verificare
     * @throws DatiNonValidiException se l'email è null, vuota o non valida
     */
    private static void verificaEmail(String email) throws DatiNonValidiException {
        verificaTesto(email, "email");
        if (!FORMATO_EMAIL.matcher(email.trim()).matches()) {
            throw new DatiNonValidiException("L'email deve avere il formato nome@dominio");
        }
    }

    /**
     * @brief Esegue i controlli comuni a costruttore e modifica (ED1.2, ED1.3).
     * @param[in] nome    nome del docente, non vuoto
     * @param[in] cognome cognome del docente, non vuoto
     * @throws DatiNonValidiException se nome o cognome sono null o vuoti
     */
    private static void verificaNomi(String nome, String cognome)
            throws DatiNonValidiException {
        verificaTesto(nome, "nome");
        verificaTesto(cognome, "cognome");
    }
}