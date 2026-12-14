/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Regola di conflitto tra prenotazioni (FI3.7, FI3.8, UC18).
 *
 * Classe senza stato che contiene un'unica regola: una prenotazione è in
 * conflitto con un'altra se si sovrappongono nel tempo e usano la stessa
 * aula o lo stesso docente. Isolare la regola permette di riusarla per
 * l'inserimento singolo, l'inserimento ricorrente e la ricerca delle aule
 * libere, e di testarla separatamente.
 *
 * @author Maria Mecca
 * @author Giuseppe La Verghetta
 */
public class VerificaSovrapposizioni {

    /**
     * @brief Trova le prenotazioni esistenti in conflitto con la candidata.
     * @param[in] candidata  prenotazione da inserire
     * @param[in] esistenti  prenotazioni già presenti
     * @return le prenotazioni di esistenti che si sovrappongono nel tempo alla
     *         candidata e usano la stessa aula o lo stesso docente; lista
     *         vuota se non ci sono conflitti
     * @pre  candidata != null && esistenti != null
     * @post esistenti non è modificata
     * @post ogni elemento p del risultato soddisfa
     *       p.siSovrapponeTemporalmente(candidata) && p.usaStesseRisorse(candidata)
     */
    public List<Prenotazione> trovaConflitti(Prenotazione candidata, List<Prenotazione> esistenti) {
        assert candidata != null && esistenti != null : "precondizione violata";

        List<Prenotazione> conflitti = new ArrayList<>();
        for (Prenotazione p : esistenti) {
            if (p.siSovrapponeTemporalmente(candidata) && p.usaStesseRisorse(candidata)) {
                conflitti.add(p);
            }
        }
        return conflitti;
    }
}