package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.ArchivioException;

/**
 * @brief Archivio di test che tiene i dati in memoria (test stub).
 *
 * Sostituisce ArchivioFile nei test di Dipartimento: non scrive su disco,
 * conta i salvataggi e, a richiesta, simula un errore di salvataggio o di
 * lettura. Puo' sostituire ArchivioFile perche' rispetta lo stesso
 * contratto dell'interfaccia Archivio (principio di Liskov).
 *
 * @invariant numeroSalvataggi >= 0.
 *
 * @author Dario Zinno
 */
public class ArchivioInMemoria implements Archivio {

    private DatiArchivio datiSalvati;
    private int numeroSalvataggi;
    private boolean salvataggioFallisce;
    private boolean letturaFallisce;

    /**
     * @brief Crea un archivio di test vuoto, che non fallisce.
     * @post getNumeroSalvataggi() == 0 && getDatiSalvati() == null
     */
    public ArchivioInMemoria() {
        this.datiSalvati = null;
        this.numeroSalvataggi = 0;
        this.salvataggioFallisce = false;
        this.letturaFallisce = false;
    }

    /**
     * @brief Memorizza i dati, oppure simula un errore.
     * @param[in] dati i dati da salvare
     * @pre dati != null
     * @post Se il salvataggio non deve fallire, getDatiSalvati() == dati e
     *       il numero di salvataggi aumenta di 1.
     * @throws ArchivioException se e' stato chiesto di simulare un errore
     */
    @Override
    public void salva(DatiArchivio dati) throws ArchivioException {
        if (salvataggioFallisce) {
            throw new ArchivioException("Errore di salvataggio simulato");
        }
        datiSalvati = dati;
        numeroSalvataggi++;
    }

    /**
     * @brief Restituisce gli ultimi dati salvati.
     * @return gli ultimi dati salvati; un archivio vuoto se non e' mai
     *         stato salvato nulla
     * @throws ArchivioException se e' stato chiesto di simulare un errore
     */
    @Override
    public DatiArchivio carica() throws ArchivioException {
        if (letturaFallisce) {
            throw new ArchivioException("Errore di lettura simulato");
        }
        if (datiSalvati == null) {
            return new DatiArchivio();
        }
        return datiSalvati;
    }

    /**
     * @brief Sceglie se i prossimi salvataggi devono fallire.
     * @param[in] fallisce true per simulare un errore a ogni salva
     */
    public void setSalvataggioFallisce(boolean fallisce) {
        this.salvataggioFallisce = fallisce;
    }

    /**
     * @brief Sceglie se le prossime letture devono fallire.
     * @param[in] fallisce true per simulare un errore a ogni carica
     */
    public void setLetturaFallisce(boolean fallisce) {
        this.letturaFallisce = fallisce;
    }

    /**
     * @brief Imposta direttamente i dati dell'archivio.
     *
     * Serve a preparare un archivio con un contenuto preciso prima di
     * Dipartimento.carica.
     *
     * @param[in] dati i dati da mettere nell'archivio
     */
    public void setDatiSalvati(DatiArchivio dati) {
        this.datiSalvati = dati;
    }

    /**
     * @brief Restituisce gli ultimi dati salvati.
     * @return gli ultimi dati salvati, oppure null se non e' mai stato
     *         salvato nulla
     */
    public DatiArchivio getDatiSalvati() {
        return datiSalvati;
    }

    /**
     * @brief Restituisce quante volte salva e' andato a buon fine.
     * @return il numero di salvataggi riusciti
     */
    public int getNumeroSalvataggi() {
        return numeroSalvataggi;
    }
}