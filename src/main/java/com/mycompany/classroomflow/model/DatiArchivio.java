package com.mycompany.classroomflow.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Contenitore di tutti i dati salvati nell'archivio (ED4).
 *
 * E' l'unico oggetto scambiato tra Dipartimento e Archivio: contiene gli
 * elenchi di aule, docenti e prenotazioni e il contatore delle serie.
 * Le prenotazioni passate di aule o docenti eliminati sono salvate con
 * i dati storici dell'aula e del docente, perche' la serializzazione
 * salva tutti gli oggetti raggiungibili (ED3.10).
 *
 * @invariant aule != null, docenti != null, prenotazioni != null.
 *
 * @author Dario Zinno
 */
public class DatiArchivio implements Serializable {

    private static final long serialVersionUID = 1L;

    /** @brief Elenco delle aule del dipartimento. */
    public List<Aula> aule = new ArrayList<>();

    /** @brief Elenco dei docenti del dipartimento. */
    public List<Docente> docenti = new ArrayList<>();

    /** @brief Elenco di tutte le prenotazioni, comprese quelle passate. */
    public List<Prenotazione> prenotazioni = new ArrayList<>();

    /** @brief Identificativo da assegnare alla prossima serie. */
    public int prossimoIdSerie;
}
