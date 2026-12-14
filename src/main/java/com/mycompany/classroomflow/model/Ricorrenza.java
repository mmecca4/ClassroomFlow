/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Calcolo delle date di una ricorrenza settimanale.
 *
 * Classe senza stato con un solo metodo statico (FI3.4): non dipende da
 * nessun'altra classe del modello.
 *
 * @author Maria Mecca
 * @author Giuseppe La Verghetta
 */
public class Ricorrenza {

    /**
     * @brief Calcola le date di una ricorrenza settimanale.
     *
     * Le date sono una ogni 7 giorni, dalla data iniziale alla data di
     * termine compresa.
     *
     * @param[in] inizio  data della prima occorrenza
     * @param[in] termine data di termine della ricorrenza
     * @return le date delle occorrenze, in ordine cronologico
     * @throws DatiNonValidiException se termine è precedente a inizio (ED3.9)
     * @pre  inizio != null && termine != null
     * @post il primo elemento è inizio
     * @post due date consecutive distano 7 giorni
     * @post nessuna data è successiva a termine
     */
    public static List<LocalDate> dateSettimanali(LocalDate inizio, LocalDate termine)
            throws DatiNonValidiException {
        assert inizio != null && termine != null : "precondizione violata";

        if (termine.isBefore(inizio)) {
            throw new DatiNonValidiException("Data di termine: non può essere "
                    + "precedente alla data della prima occorrenza (" + inizio + ").");
        }

        List<LocalDate> date = new ArrayList<>();
        for (LocalDate d = inizio; !d.isAfter(termine); d = d.plusWeeks(1)) {
            date.add(d);
        }

        assert date.get(0).equals(inizio) : "postcondizione violata";
        assert !date.get(date.size() - 1).isAfter(termine) : "postcondizione violata";
        return date;
    }
}