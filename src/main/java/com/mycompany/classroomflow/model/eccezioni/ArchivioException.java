/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model.eccezioni;

/**
 * @brief Segnala un errore di lettura o scrittura del file dell'archivio.
 *
 * Usata nel caricamento all'avvio (UC0, flusso 3a) e nel flusso comune E1
 * di tutti i casi d'uso che modificano i dati (NF4.2).
 *
 * @invariant il messaggio descrive l'errore sull'archivio
 *
 * @author Michele Manganiello
 */
public class ArchivioException extends ClassroomFlowException {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione con il messaggio indicato.
     * @param[in] messaggio descrizione dell'errore
     * @pre  messaggio != null
     * @post getMessage() restituisce messaggio
     */
    public ArchivioException(String messaggio) {
        super(messaggio);
    }
}