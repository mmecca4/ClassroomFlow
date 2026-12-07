package com.mycompany.classroomflow.persistence;

import com.mycompany.classroomflow.model.Archivio;
import com.mycompany.classroomflow.model.DatiArchivio;
import com.mycompany.classroomflow.model.eccezioni.ArchivioException;
import java.nio.file.Path;

/**
 * @brief Archivio salvato in un unico file sul disco locale (ED4.1, IS2).
 *
 * Usa la serializzazione Java di DatiArchivio. Il salvataggio scrive prima
 * su un file temporaneo e sostituisce il file definitivo solo a scrittura
 * completata, cosi' un errore non danneggia l'archivio esistente
 * (NF4.1, NF4.2, NF5).
 *
 * @invariant percorso != null.
 */
public class ArchivioFile implements Archivio {

    private final Path percorso;

    /**
     * @brief Crea un archivio associato a un file.
     * @param[in] percorso percorso del file dell'archivio; il file puo'
     *            non esistere ancora
     * @pre percorso != null
     * @post Il file non viene letto ne' creato: le operazioni sul disco
     *       avvengono solo in salva e carica.
     */
    public ArchivioFile(Path percorso) {
        this.percorso = percorso;
    }

    /**
     * @brief Salva l'intero archivio nel file.
     * @param[in] dati i dati da salvare
     * @pre dati != null
     * @post Se non viene sollevata un'eccezione, il file contiene dati;
     *       se il file non esisteva viene creato (FI4.2).
     * @post Se viene sollevata un'eccezione, il file e' rimasto quello
     *       precedente alla chiamata (NF4.2).
     * @throws ArchivioException se la scrittura del file non e' riuscita
     */
    @Override
    public void salva(DatiArchivio dati) throws ArchivioException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }

    /**
     * @brief Legge l'intero archivio dal file.
     * @pre Nessuna.
     * @post Il file non e' modificato ne' sovrascritto (NF5).
     * @return i dati letti dal file; un archivio vuoto se il file non
     *         esiste (FI4.2)
     * @throws ArchivioException se il file esiste ma e' danneggiato o
     *         illeggibile
     */
    @Override
    public DatiArchivio carica() throws ArchivioException {
        throw new UnsupportedOperationException("Non ancora implementato");
    }
}
