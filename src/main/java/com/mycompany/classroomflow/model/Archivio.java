package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.ArchivioException;

/**
 * @brief Archivio persistente di aule, docenti e prenotazioni.
 *
 * Il modello conosce solo questa interfaccia e non sa dove ne' in che
 * formato vengono salvati i dati. Nell'applicazione e' realizzata da
 * ArchivioFile (package persistence); nei test da ArchivioInMemoria.
 *
 * @invariant Dopo un salva(dati) concluso senza eccezioni, la successiva
 *            carica() restituisce gli stessi dati.
 *
 * @author Dario Zinno
 */
public interface Archivio {

    /**
     * @brief Salva l'intero archivio.
     * @param[in] dati i dati da salvare
     * @pre dati != null
     * @post Se non viene sollevata un'eccezione, l'archivio contiene
     *       esattamente dati.
     * @post Se viene sollevata un'eccezione, l'archivio e' rimasto quello
     *       precedente alla chiamata.
     * @throws ArchivioException se il salvataggio non e' riuscito
     */
    void salva(DatiArchivio dati) throws ArchivioException;

    /**
     * @brief Legge l'intero archivio.
     * @pre Nessuna.
     * @post L'archivio non e' modificato.
     * @return i dati salvati; un archivio vuoto se non e' mai stato
     *         salvato nulla
     * @throws ArchivioException se l'archivio esiste ma e' danneggiato o
     *         illeggibile
     */
    DatiArchivio carica() throws ArchivioException;
}
