/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * @brief Prenotazione di un'aula da parte di un docente (ED3).
 *
 * Contiene aula, docente, tipo di attività, denominazione, data e orario.
 * Oltre a garantire la validità dei propri dati, sa confrontarsi con
 * un'altra prenotazione. L'ordine naturale è per data, ora di inizio e, a
 * parità, codice dell'aula (FI3.11). Sono ammesse anche prenotazioni nel
 * passato (FI3.6).
 *
 * @invariant aula, docente, tipo, data, oraInizio e oraFine non sono null
 * @invariant denominazione non è vuota
 * @invariant oraFine è successiva a oraInizio, nella stessa data
 * @invariant serie è null per una prenotazione singola
 */
public class Prenotazione implements Comparable<Prenotazione>, Serializable {

    private static final long serialVersionUID = 1L;

    private Aula aula;
    private Docente docente;
    private TipoAttivita tipo;
    private String denominazione;
    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private Serie serie;

    /**
     * @brief Crea una prenotazione.
     * @param[in] aula          aula prenotata
     * @param[in] docente       docente che prenota
     * @param[in] tipo          tipo di attività
     * @param[in] denominazione denominazione dell'attività, non vuota
     * @param[in] data          data della prenotazione
     * @param[in] oraInizio     ora di inizio
     * @param[in] oraFine       ora di fine, successiva a oraInizio
     * @param[in] serie         serie di appartenenza, null per una prenotazione singola
     * @throws DatiNonValidiException se denominazione è vuota o oraFine non è
     *         successiva a oraInizio (ED3.4–ED3.7)
     * @pre  aula, docente, tipo, denominazione, data, oraInizio e oraFine non sono null
     * @post gli attributi hanno i valori indicati
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
            LocalDate data, LocalTime oraInizio, LocalTime oraFine, Serie serie)
            throws DatiNonValidiException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Verifica se gli intervalli di tempo delle due prenotazioni si sovrappongono.
     *
     * Due intervalli si sovrappongono se sono nella stessa data e ciascuno
     * inizia prima che l'altro finisca; due prenotazioni consecutive (la fine
     * dell'una coincide con l'inizio dell'altra) non si sovrappongono.
     *
     * @param[in] altra prenotazione da confrontare
     * @return true se le due prenotazioni si sovrappongono nel tempo
     * @pre  altra != null
     * @post il risultato è simmetrico: a.siSovrapponeTemporalmente(b) == b.siSovrapponeTemporalmente(a)
     */
    public boolean siSovrapponeTemporalmente(Prenotazione altra) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Verifica se le due prenotazioni usano la stessa aula o lo stesso docente.
     *
     * Il confronto avviene sugli identificativi: codice dell'aula ed email
     * del docente.
     *
     * @param[in] altra prenotazione da confrontare
     * @return true se l'aula o il docente coincidono
     * @pre  altra != null
     */
    public boolean usaStesseRisorse(Prenotazione altra) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Verifica se la prenotazione inizia dopo il momento indicato.
     * @param[in] adesso momento attuale
     * @return true se getInizio() è successivo ad adesso
     * @pre  adesso != null
     */
    public boolean isFutura(LocalDateTime adesso) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Verifica se la prenotazione è un'occorrenza di una serie.
     * @return true se la prenotazione appartiene a una serie (getSerie() != null)
     */
    public boolean faParteDiSerie() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce data e ora di inizio della prenotazione.
     * @return il momento di inizio, ottenuto da data e oraInizio
     */
    public LocalDateTime getInizio() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Confronta due prenotazioni secondo l'ordine richiesto da FI3.11.
     *
     * Ordine: data, poi ora di inizio, poi codice dell'aula.
     *
     * @param[in] altra prenotazione da confrontare
     * @return un valore negativo, zero o positivo se questa prenotazione
     *         precede, coincide o segue altra
     * @pre  altra != null
     */
    @Override
    public int compareTo(Prenotazione altra) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce l'aula prenotata.
     * @return l'aula, non null
     */
    public Aula getAula() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce il docente che ha effettuato la prenotazione.
     * @return il docente, non null
     */
    public Docente getDocente() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce il tipo di attività.
     * @return il tipo di attività, non null
     */
    public TipoAttivita getTipo() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return la denominazione, non vuota
     */
    public String getDenominazione() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce la data della prenotazione.
     * @return la data, non null
     */
    public LocalDate getData() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce l'ora di inizio.
     * @return l'ora di inizio, non null
     */
    public LocalTime getOraInizio() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce l'ora di fine.
     * @return l'ora di fine, successiva all'ora di inizio
     */
    public LocalTime getOraFine() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce la serie di appartenenza.
     * @return la serie, oppure null per una prenotazione singola
     */
    public Serie getSerie() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}
