package com.mycompany.classroomflow.persistence;

import com.mycompany.classroomflow.model.Archivio;
import com.mycompany.classroomflow.model.DatiArchivio;
import com.mycompany.classroomflow.model.eccezioni.ArchivioException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * @brief Archivio salvato in un unico file sul disco locale (ED4.1, IS2).
 *
 * Usa la serializzazione Java di DatiArchivio. Il salvataggio scrive prima
 * su un file temporaneo e sostituisce il file definitivo solo a scrittura
 * completata, cosi' un errore non danneggia l'archivio esistente
 * (NF4.1, NF4.2, NF5).
 *
 * @invariant percorso != null.
 *
 * @author Dario Zinno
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
        Path temporaneo = percorso.resolveSibling(percorso.getFileName() + ".tmp");

        // 1. Scrittura completa sul file temporaneo.
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(temporaneo.toFile()))) {
            out.writeObject(dati);
        } catch (IOException e) {
            eliminaSeEsiste(temporaneo);
            throw new ArchivioException("Impossibile salvare l'archivio in "
                    + percorso + ": " + e.getMessage());
        }

        // 2. Solo ora il file temporaneo prende il posto di quello definitivo.
        try {
            Files.move(temporaneo, percorso, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            eliminaSeEsiste(temporaneo);
            throw new ArchivioException("Impossibile salvare l'archivio in "
                    + percorso + ": " + e.getMessage());
        }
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
        if (!Files.exists(percorso)) {
            return new DatiArchivio();
        }
        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(percorso.toFile()))) {
            Object letto = in.readObject();
            if (!(letto instanceof DatiArchivio)) {
                throw new ArchivioException("Il file " + percorso
                        + " non contiene un archivio di Classroom Flow.");
            }
            return (DatiArchivio) letto;
        } catch (IOException | ClassNotFoundException e) {
            throw new ArchivioException("Impossibile leggere l'archivio "
                    + percorso + ": il file e' danneggiato o illeggibile.");
        }
    }

    /**
     * @brief Elimina un file se esiste, ignorando gli errori.
     *
     * Usato per non lasciare sul disco un file temporaneo incompleto.
     *
     * @param[in] file il file da eliminare
     */
    private static void eliminaSeEsiste(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            // Il file temporaneo rimasto non danneggia l'archivio: verra'
            // sovrascritto al prossimo salvataggio.
        }
    }
}