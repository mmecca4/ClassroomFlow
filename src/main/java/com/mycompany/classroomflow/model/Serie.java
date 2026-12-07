/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * @brief Serie di occorrenze creata da una prenotazione ricorrente.
 *
 * Contiene l'identificativo della serie e la data di termine della
 * ricorrenza (ED3.8, ED3.9). Tutte le occorrenze della stessa serie fanno
 * riferimento allo stesso oggetto Serie (FI3.5); la serie non contiene
 * l'elenco delle occorrenze, che si ricavano da RegistroPrenotazioni.
 * La classe è immutabile.
 *
 * @invariant dataTermine non è null
 * @invariant id e dataTermine non cambiano dopo la creazione
 */
public class Serie implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private LocalDate dataTermine;

    /**
     * @brief Crea una serie.
     * @param[in] id          identificativo della serie, assegnato da RegistroPrenotazioni.nuovoIdSerie()
     * @param[in] dataTermine data dell'ultima occorrenza possibile della ricorrenza
     * @pre  dataTermine != null
     * @post getId() restituisce id e getDataTermine() restituisce dataTermine
     */
    public Serie(int id, LocalDate dataTermine) {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce l'identificativo della serie.
     * @return l'identificativo indicato alla creazione
     */
    public int getId() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Restituisce la data di termine della ricorrenza.
     * @return la data di termine, non null
     */
    public LocalDate getDataTermine() {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}
