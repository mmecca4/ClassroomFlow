package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.ArchivioException;
import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
import com.mycompany.classroomflow.model.eccezioni.ElementoDuplicatoException;
import com.mycompany.classroomflow.model.eccezioni.ElementoNonTrovatoException;
import com.mycompany.classroomflow.model.eccezioni.OperazioneNonConsentitaException;
import com.mycompany.classroomflow.model.eccezioni.SovrapposizioneException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * @brief Punto d'accesso unico al modello.
 *
 * L'interfaccia grafica dialoga solo con questa classe. Dipartimento
 * contiene i tre registri, coordina le operazioni che ne coinvolgono piu'
 * di uno e, dopo ogni modifica, salva l'intero archivio prima di
 * restituire l'esito (FI4.3, NF4.1). Se il salvataggio fallisce annulla
 * la modifica, cosi' l'archivio resta com'era (NF4.2). Il momento attuale
 * e' letto dall'orologio ricevuto in carica, cosi' i test possono fissarlo.
 *
 * @invariant aule, docenti, prenotazioni, archivio e orologio sono diversi
 *            da null.
 * @invariant Al termine di ogni operazione, conclusa con successo o con
 *            un'eccezione, i dati in memoria coincidono con quelli
 *            dell'archivio.
 *
 * @author Dario Zinno
 */
public class Dipartimento {

    private final RegistroAule aule;
    private final RegistroDocenti docenti;
    private final RegistroPrenotazioni prenotazioni;
    private final Archivio archivio;
    private final Clock orologio;

    /**
     * @brief Crea un dipartimento con i registri vuoti.
     *
     * Privato: un Dipartimento si ottiene solo con carica.
     *
     * @param[in] archivio archivio in cui salvare i dati
     * @param[in] orologio orologio da cui leggere il momento attuale
     */
    private Dipartimento(Archivio archivio, Clock orologio) {
        this.aule = new RegistroAule();
        this.docenti = new RegistroDocenti();
        this.prenotazioni = new RegistroPrenotazioni();
        this.archivio = archivio;
        this.orologio = orologio;
    }

    /**
     * @brief Crea il dipartimento caricando i dati dall'archivio (UC0).
     * @param[in] archivio archivio da cui leggere e in cui salvare i dati
     * @param[in] orologio orologio da cui leggere il momento attuale
     * @pre archivio != null && orologio != null
     * @post I registri contengono aule, docenti e prenotazioni letti
     *       dall'archivio; se l'archivio non esiste ancora sono vuoti
     *       (FI4.1, FI4.2).
     * @return il dipartimento caricato
     * @throws ArchivioException se l'archivio e' danneggiato o illeggibile,
     *         oppure contiene due aule o due docenti con lo stesso
     *         identificativo; in questo caso l'archivio non e' modificato
     *         (NF5)
     */
    public static Dipartimento carica(Archivio archivio, Clock orologio)
            throws ArchivioException {
        DatiArchivio dati = archivio.carica();
        if (dati == null || dati.aule == null || dati.docenti == null
                || dati.prenotazioni == null) {
            throw new ArchivioException("L'archivio e' danneggiato: dati mancanti.");
        }

        Dipartimento d = new Dipartimento(archivio, orologio);
        try {
            for (Aula a : dati.aule) {
                d.aule.aggiungi(a);
            }
            for (Docente doc : dati.docenti) {
                d.docenti.aggiungi(doc);
            }
        } catch (ElementoDuplicatoException e) {
            throw new ArchivioException("L'archivio e' danneggiato: " + e.getMessage());
        }
        // Le prenotazioni salvate erano gia' valide: si reinseriscono senza
        // ripetere il controllo delle sovrapposizioni.
        d.prenotazioni.ripristina(dati.prenotazioni);
        d.prenotazioni.setProssimoIdSerie(dati.prossimoIdSerie);
        return d;
    }

    // ------------------------------------------------------------------
    // Aule
    // ------------------------------------------------------------------

    /**
     * @brief Aggiunge un'aula (UC1).
     * @param[in] codice codice dell'aula
     * @param[in] nome nome dell'aula
     * @param[in] edificio edificio in cui si trova l'aula
     * @param[in] piano piano dell'aula
     * @param[in] capienza numero di posti
     * @pre Nessuna (i valori sono controllati dal metodo).
     * @post Se non viene sollevata un'eccezione, l'aula fa parte del
     *       registro e l'archivio e' salvato.
     * @post Se viene sollevata un'eccezione, i dati non sono modificati.
     * @throws DatiNonValidiException se un campo e' vuoto o capienza <= 0
     * @throws ElementoDuplicatoException se esiste gia' un'aula con lo
     *         stesso codice, anche con maiuscole e minuscole diverse
     * @throws ArchivioException se il salvataggio fallisce
     */
    public void aggiungiAula(String codice, String nome, String edificio,
            int piano, int capienza) throws DatiNonValidiException,
            ElementoDuplicatoException, ArchivioException {
        Aula nuova = new Aula(codice, nome, edificio, piano, capienza);
        aule.aggiungi(nuova);
        salvaOAnnulla(() -> {
            try {
                aule.rimuovi(codice);
            } catch (ElementoNonTrovatoException e) {
                throw new IllegalStateException("Annullamento non riuscito", e);
            }
        });
    }

    /**
     * @brief Modifica i dati di un'aula; il codice non cambia (UC2).
     * @param[in] codice codice dell'aula da modificare
     * @param[in] nome nuovo nome
     * @param[in] edificio nuovo edificio
     * @param[in] piano nuovo piano
     * @param[in] capienza nuova capienza
     * @pre codice != null
     * @post Se non viene sollevata un'eccezione, l'aula ha i nuovi dati e
     *       l'archivio e' salvato.
     * @post Se viene sollevata un'eccezione, l'aula ha i dati precedenti.
     * @throws DatiNonValidiException se un campo e' vuoto o capienza <= 0
     * @throws ElementoNonTrovatoException se non esiste un'aula con quel
     *         codice
     * @throws ArchivioException se il salvataggio fallisce
     */
    public void modificaAula(String codice, String nome, String edificio,
            int piano, int capienza) throws DatiNonValidiException,
            ElementoNonTrovatoException, ArchivioException {
        Aula aula = aule.trova(codice);
        // Valori precedenti, letti prima della modifica, per l'annullamento.
        String vecchioNome = aula.getNome();
        String vecchioEdificio = aula.getEdificio();
        int vecchioPiano = aula.getPiano();
        int vecchiaCapienza = aula.getCapienza();

        aula.modifica(nome, edificio, piano, capienza);
        salvaOAnnulla(() -> {
            try {
                aula.modifica(vecchioNome, vecchioEdificio, vecchioPiano, vecchiaCapienza);
            } catch (DatiNonValidiException e) {
                throw new IllegalStateException("Annullamento non riuscito", e);
            }
        });
    }

    /**
     * @brief Elimina un'aula senza prenotazioni future (UC3).
     * @param[in] codice codice dell'aula da eliminare
     * @pre codice != null
     * @post Se non viene sollevata un'eccezione, l'aula non fa piu' parte
     *       del registro e l'archivio e' salvato; le prenotazioni passate
     *       dell'aula restano invariate (FI1.7).
     * @post Se viene sollevata un'eccezione, i dati non sono modificati.
     * @throws ElementoNonTrovatoException se non esiste un'aula con quel
     *         codice
     * @throws OperazioneNonConsentitaException se l'aula ha prenotazioni
     *         future (FI1.6)
     * @throws ArchivioException se il salvataggio fallisce
     */
    public void eliminaAula(String codice) throws ElementoNonTrovatoException,
            OperazioneNonConsentitaException, ArchivioException {
        Aula aula = aule.trova(codice);
        int future = prenotazioni.contaFuturePerAula(aula.getCodice(), adesso());
        if (future > 0) {
            throw new OperazioneNonConsentitaException("L'aula " + aula.getCodice()
                    + " ha " + future + " prenotazioni future e non puo' essere eliminata.",
                    future);
        }
        aule.rimuovi(codice);
        salvaOAnnulla(() -> {
            try {
                aule.aggiungi(aula);
            } catch (ElementoDuplicatoException e) {
                throw new IllegalStateException("Annullamento non riuscito", e);
            }
        });
    }

    /**
     * @brief Restituisce tutte le aule ordinate per codice (UC4, FI1.8).
     * @pre Nessuna.
     * @post I dati non sono modificati.
     * @return elenco non modificabile delle aule, eventualmente vuoto
     */
    public List<Aula> getAule() {
        return aule.tutte();
    }

    /**
     * @brief Cerca le aule il cui nome contiene un testo (UC5, FI1.9).
     * @param[in] testo testo da cercare nel nome
     * @pre testo != null
     * @post I dati non sono modificati.
     * @return le aule trovate, ordinate per codice; vuoto se nessuna
     */
    public List<Aula> cercaAulePerNome(String testo) {
        return aule.cercaPerNome(testo);
    }

    /**
     * @brief Cerca un'aula per codice (UC5, FI1.10).
     * @param[in] codice codice da cercare, senza distinguere maiuscole e
     *            minuscole
     * @pre codice != null
     * @post I dati non sono modificati.
     * @return l'aula trovata, oppure un Optional vuoto
     */
    public Optional<Aula> cercaAulePerCodice(String codice) {
        return aule.cercaPerCodice(codice);
    }

    /**
     * @brief Cerca le aule con almeno min posti (UC5, FI1.11).
     * @param[in] min capienza minima
     * @pre Nessuna (il valore e' controllato dal metodo).
     * @post I dati non sono modificati.
     * @return le aule trovate, ordinate per codice; vuoto se nessuna
     * @throws DatiNonValidiException se min <= 0
     */
    public List<Aula> cercaAulePerCapienza(int min) throws DatiNonValidiException {
        return aule.cercaPerCapienzaMinima(min);
    }

    // ------------------------------------------------------------------
    // Docenti
    // ------------------------------------------------------------------

    /**
     * @brief Aggiunge un docente (UC6).
     * @param[in] email email del docente, che lo identifica
     * @param[in] nome nome del docente
     * @param[in] cognome cognome del docente
     * @pre Nessuna (i valori sono controllati dal metodo).
     * @post Se non viene sollevata un'eccezione, il docente fa parte del
     *       registro e l'archivio e' salvato.
     * @post Se viene sollevata un'eccezione, i dati non sono modificati.
     * @throws DatiNonValidiException se nome o cognome sono vuoti o
     *         l'email non e' nel formato nome\@dominio
     * @throws ElementoDuplicatoException se esiste gia' un docente con la
     *         stessa email, anche con maiuscole e minuscole diverse
     * @throws ArchivioException se il salvataggio fallisce
     */
    public void aggiungiDocente(String email, String nome, String cognome)
            throws DatiNonValidiException, ElementoDuplicatoException,
            ArchivioException {
        Docente nuovo = new Docente(email, nome, cognome);
        docenti.aggiungi(nuovo);
        salvaOAnnulla(() -> {
            try {
                docenti.rimuovi(email);
            } catch (ElementoNonTrovatoException e) {
                throw new IllegalStateException("Annullamento non riuscito", e);
            }
        });
    }

    /**
     * @brief Modifica nome e cognome di un docente; l'email non cambia (UC7).
     * @param[in] email email del docente da modificare
     * @param[in] nome nuovo nome
     * @param[in] cognome nuovo cognome
     * @pre email != null
     * @post Se non viene sollevata un'eccezione, il docente ha i nuovi
     *       dati e l'archivio e' salvato.
     * @post Se viene sollevata un'eccezione, il docente ha i dati
     *       precedenti.
     * @throws DatiNonValidiException se nome o cognome sono vuoti
     * @throws ElementoNonTrovatoException se non esiste un docente con
     *         quella email
     * @throws ArchivioException se il salvataggio fallisce
     */
    public void modificaDocente(String email, String nome, String cognome)
            throws DatiNonValidiException, ElementoNonTrovatoException,
            ArchivioException {
        Docente docente = docenti.trova(email);
        String vecchioNome = docente.getNome();
        String vecchioCognome = docente.getCognome();

        docente.modifica(nome, cognome);
        salvaOAnnulla(() -> {
            try {
                docente.modifica(vecchioNome, vecchioCognome);
            } catch (DatiNonValidiException e) {
                throw new IllegalStateException("Annullamento non riuscito", e);
            }
        });
    }

    /**
     * @brief Elimina un docente senza prenotazioni future (UC8).
     * @param[in] email email del docente da eliminare
     * @pre email != null
     * @post Se non viene sollevata un'eccezione, il docente non fa piu'
     *       parte del registro e l'archivio e' salvato; le prenotazioni
     *       passate del docente restano invariate (FI2.7).
     * @post Se viene sollevata un'eccezione, i dati non sono modificati.
     * @throws ElementoNonTrovatoException se non esiste un docente con
     *         quella email
     * @throws OperazioneNonConsentitaException se il docente ha
     *         prenotazioni future (FI2.6)
     * @throws ArchivioException se il salvataggio fallisce
     */
    public void eliminaDocente(String email) throws ElementoNonTrovatoException,
            OperazioneNonConsentitaException, ArchivioException {
        Docente docente = docenti.trova(email);
        int future = prenotazioni.contaFuturePerDocente(docente.getEmail(), adesso());
        if (future > 0) {
            throw new OperazioneNonConsentitaException("Il docente " + docente.getEmail()
                    + " ha " + future + " prenotazioni future e non puo' essere eliminato.",
                    future);
        }
        docenti.rimuovi(email);
        salvaOAnnulla(() -> {
            try {
                docenti.aggiungi(docente);
            } catch (ElementoDuplicatoException e) {
                throw new IllegalStateException("Annullamento non riuscito", e);
            }
        });
    }

    /**
     * @brief Restituisce i docenti ordinati per cognome e nome (UC9, FI2.8).
     * @pre Nessuna.
     * @post I dati non sono modificati.
     * @return elenco non modificabile dei docenti, eventualmente vuoto
     */
    public List<Docente> getDocentiOrdinati() {
        return docenti.tuttiOrdinati();
    }

    /**
     * @brief Cerca i docenti con un dato cognome (UC10, FI2.9).
     * @param[in] cognome cognome da cercare, a corrispondenza esatta senza
     *            distinguere maiuscole e minuscole
     * @pre cognome != null
     * @post I dati non sono modificati.
     * @return i docenti trovati, nell'ordine dell'elenco; vuoto se nessuno
     */
    public List<Docente> cercaDocentiPerCognome(String cognome) {
        return docenti.cercaPerCognome(cognome);
    }

    /**
     * @brief Cerca un docente per email (UC10, FI2.10).
     * @param[in] email email da cercare, senza distinguere maiuscole e
     *            minuscole
     * @pre email != null
     * @post I dati non sono modificati.
     * @return il docente trovato, oppure un Optional vuoto
     */
    public Optional<Docente> cercaDocentiPerEmail(String email) {
        return docenti.cercaPerEmail(email);
    }

    /**
     * @brief Conta le prenotazioni future di un'aula (UC3, passo 4).
     * @param[in] codice codice dell'aula
     * @pre codice != null
     * @post I dati non sono modificati.
     * @return il numero di prenotazioni dell'aula che iniziano dopo il
     *         momento attuale (>= 0)
     */
    public int contaPrenotazioniFuturePerAula(String codice) {
        return prenotazioni.contaFuturePerAula(codice, adesso());
    }

    /**
     * @brief Conta le prenotazioni future di un docente (UC8, passo 4).
     * @param[in] email email del docente
     * @pre email != null
     * @post I dati non sono modificati.
     * @return il numero di prenotazioni del docente che iniziano dopo il
     *         momento attuale (>= 0)
     */
    public int contaPrenotazioniFuturePerDocente(String email) {
        return prenotazioni.contaFuturePerDocente(email, adesso());
    }

    // ------------------------------------------------------------------
    // Prenotazioni
    // ------------------------------------------------------------------

    /**
     * @brief Cerca le aule libere per un'intera fascia oraria (UC11).
     * @param[in] data data della fascia
     * @param[in] inizio ora di inizio
     * @param[in] fine ora di fine
     * @param[in] capienzaMin capienza minima richiesta
     * @pre data != null && inizio != null && fine != null
     * @post I dati non sono modificati.
     * @return le aule con almeno capienzaMin posti senza prenotazioni
     *         sovrapposte alla fascia, ordinate per codice; vuoto se
     *         nessuna (FI3.1, FI3.2)
     * @throws DatiNonValidiException se fine non e' successiva a inizio o
     *         capienzaMin non e' valida
     */
    public List<Aula> auleLibere(LocalDate data, LocalTime inizio,
            LocalTime fine, int capienzaMin) throws DatiNonValidiException {
        if (!fine.isAfter(inizio)) {
            throw new DatiNonValidiException(
                    "L'ora di fine deve essere successiva all'ora di inizio.");
        }
        List<Aula> libere = new ArrayList<>();
        for (Aula a : aule.cercaPerCapienzaMinima(capienzaMin)) {
            if (prenotazioni.aulaLibera(a, data, inizio, fine)) {
                libere.add(a);
            }
        }
        return Collections.unmodifiableList(libere);
    }

    /**
     * @brief Inserisce una prenotazione singola (UC12).
     * @param[in] codiceAula codice dell'aula
     * @param[in] emailDocente email del docente
     * @param[in] tipo tipo di attivita'
     * @param[in] denominazione denominazione dell'attivita'
     * @param[in] data data della prenotazione (anche passata, FI3.6)
     * @param[in] inizio ora di inizio
     * @param[in] fine ora di fine
     * @pre codiceAula != null && emailDocente != null && tipo != null
     * @post Se non viene sollevata un'eccezione, la prenotazione fa parte
     *       del registro e l'archivio e' salvato.
     * @post Se viene sollevata un'eccezione, i dati non sono modificati.
     * @return la prenotazione inserita
     * @throws DatiNonValidiException se la denominazione e' vuota o fine
     *         non e' successiva a inizio
     * @throws ElementoNonTrovatoException se l'aula o il docente non
     *         esistono
     * @throws SovrapposizioneException se la prenotazione si sovrappone a
     *         un'altra della stessa aula o dello stesso docente (UC18)
     * @throws ArchivioException se il salvataggio fallisce
     */
    public Prenotazione prenotaSingola(String codiceAula, String emailDocente,
            TipoAttivita tipo, String denominazione, LocalDate data,
            LocalTime inizio, LocalTime fine) throws DatiNonValidiException,
            ElementoNonTrovatoException, SovrapposizioneException,
            ArchivioException {
        Aula aula = aule.trova(codiceAula);
        Docente docente = docenti.trova(emailDocente);
        Prenotazione p = new Prenotazione(aula, docente, tipo, denominazione,
                data, inizio, fine, null);
        prenotazioni.inserisci(p);
        salvaOAnnulla(() -> prenotazioni.rimuovi(p));
        return p;
    }

    /**
     * @brief Inserisce una prenotazione ricorrente settimanale (UC13).
     *
     * Crea una serie e un'occorrenza ogni 7 giorni, da data a dataTermine
     * compresa, tutte collegate alla stessa serie (FI3.4, FI3.5).
     *
     * @param[in] codiceAula codice dell'aula
     * @param[in] emailDocente email del docente
     * @param[in] tipo tipo di attivita'
     * @param[in] denominazione denominazione dell'attivita'
     * @param[in] data data della prima occorrenza
     * @param[in] inizio ora di inizio
     * @param[in] fine ora di fine
     * @param[in] dataTermine data dell'ultima occorrenza possibile
     * @pre codiceAula != null && emailDocente != null && tipo != null
     * @post Se non viene sollevata un'eccezione, tutte le occorrenze fanno
     *       parte del registro e l'archivio e' salvato.
     * @post Se viene sollevata un'eccezione, nessuna occorrenza e' stata
     *       inserita (FI3.9) e il contatore delle serie non e' cambiato.
     * @return le occorrenze inserite, in ordine cronologico
     * @throws DatiNonValidiException se la denominazione e' vuota, fine non
     *         e' successiva a inizio o dataTermine e' precedente a data
     * @throws ElementoNonTrovatoException se l'aula o il docente non
     *         esistono
     * @throws SovrapposizioneException se almeno un'occorrenza e' in
     *         conflitto; riporta tutte le date in conflitto in ordine
     *         cronologico (FI3.10)
     * @throws ArchivioException se il salvataggio fallisce
     */
    public List<Prenotazione> prenotaRicorrente(String codiceAula,
            String emailDocente, TipoAttivita tipo, String denominazione,
            LocalDate data, LocalTime inizio, LocalTime fine,
            LocalDate dataTermine) throws DatiNonValidiException,
            ElementoNonTrovatoException, SovrapposizioneException,
            ArchivioException {
        Aula aula = aule.trova(codiceAula);
        Docente docente = docenti.trova(emailDocente);
        List<LocalDate> date = Ricorrenza.dateSettimanali(data, dataTermine);

        // Il contatore delle serie va ripristinato se l'inserimento fallisce,
        // così la memoria torna esattamente allo stato precedente (NF4.2).
        int idSeriePrecedente = prenotazioni.getProssimoIdSerie();
        Serie serie = new Serie(prenotazioni.nuovoIdSerie(), dataTermine);
        List<Prenotazione> occorrenze = new ArrayList<>();
        try {
            for (LocalDate giorno : date) {
                occorrenze.add(new Prenotazione(aula, docente, tipo, denominazione,
                        giorno, inizio, fine, serie));
            }
            prenotazioni.inserisciSerie(occorrenze);
        } catch (DatiNonValidiException | SovrapposizioneException e) {
            prenotazioni.setProssimoIdSerie(idSeriePrecedente);
            throw e;
        }
        salvaOAnnulla(() -> {
            for (Prenotazione p : occorrenze) {
                prenotazioni.rimuovi(p);
            }
            prenotazioni.setProssimoIdSerie(idSeriePrecedente);
        });
        return Collections.unmodifiableList(occorrenze);
    }

    /**
     * @brief Restituisce tutte le prenotazioni, comprese le passate (UC14).
     * @pre Nessuna.
     * @post I dati non sono modificati.
     * @return elenco non modificabile ordinato per data, ora di inizio e
     *         codice dell'aula (FI3.11)
     */
    public List<Prenotazione> getPrenotazioni() {
        return prenotazioni.tutteOrdinate();
    }

    /**
     * @brief Filtra le prenotazioni per aula e per docente (UC15).
     * @param[in] codiceAula codice dell'aula, oppure null per non filtrare
     *            per aula
     * @param[in] emailDocente email del docente, oppure null per non
     *            filtrare per docente
     * @pre Nessuna.
     * @post I dati non sono modificati.
     * @return le prenotazioni che soddisfano tutti i filtri non nulli,
     *         nell'ordine di FI3.11; tutte se entrambi i parametri sono
     *         null (FI3.12 - FI3.14)
     */
    public List<Prenotazione> filtraPrenotazioni(String codiceAula,
            String emailDocente) {
        return prenotazioni.filtra(codiceAula, emailDocente);
    }

    /**
     * @brief Conta le occorrenze che cancellaOccorrenzeDa(p) cancellerebbe.
     * @param[in] p occorrenza selezionata
     * @pre p != null && p fa parte del registro
     * @post I dati non sono modificati.
     * @return il numero di occorrenze della serie di p a partire da p
     *         compresa; 1 se p non fa parte di una serie
     */
    public int contaOccorrenzeDa(Prenotazione p) {
        return prenotazioni.contaOccorrenzeDa(p);
    }

    /**
     * @brief Cancella una sola prenotazione o occorrenza (UC16).
     * @param[in] p prenotazione da cancellare
     * @pre p != null && p fa parte del registro
     * @post Se non viene sollevata un'eccezione, p non fa piu' parte del
     *       registro, le altre occorrenze della serie restano invariate
     *       (FI3.15) e l'archivio e' salvato.
     * @post Se viene sollevata un'eccezione, i dati non sono modificati.
     * @throws ArchivioException se il salvataggio fallisce
     */
    public void cancellaPrenotazione(Prenotazione p) throws ArchivioException {
        prenotazioni.rimuovi(p);
        List<Prenotazione> rimosse = new ArrayList<>();
        rimosse.add(p);
        salvaOAnnulla(() -> prenotazioni.ripristina(rimosse));
    }

    /**
     * @brief Cancella un'occorrenza e tutte le successive della stessa
     *        serie (UC17).
     * @param[in] p occorrenza da cui iniziare la cancellazione
     * @pre p != null && p fa parte del registro
     * @post Se non viene sollevata un'eccezione, p e le occorrenze
     *       successive della serie non fanno piu' parte del registro, le
     *       precedenti restano (FI3.16, FI3.17) e l'archivio e' salvato.
     * @post Se viene sollevata un'eccezione, i dati non sono modificati.
     * @return il numero di occorrenze cancellate
     * @throws ArchivioException se il salvataggio fallisce
     */
    public int cancellaOccorrenzeDa(Prenotazione p) throws ArchivioException {
        List<Prenotazione> rimosse = prenotazioni.rimuoviOccorrenzeDa(p);
        salvaOAnnulla(() -> prenotazioni.ripristina(rimosse));
        return rimosse.size();
    }

    // ------------------------------------------------------------------
    // Salvataggio
    // ------------------------------------------------------------------

    /**
     * @brief Salva l'archivio; se il salvataggio fallisce annulla
     *        l'ultima modifica (NF4.1, NF4.2, flusso E1).
     * @param[in] annulla azione che riporta i registri allo stato
     *            precedente l'ultima modifica
     * @pre annulla != null
     * @post Se non viene sollevata un'eccezione, l'archivio contiene i
     *       dati attuali dei registri.
     * @post Se viene sollevata un'eccezione, annulla e' stata eseguita e i
     *       registri sono tornati allo stato precedente.
     * @throws ArchivioException se il salvataggio fallisce
     */
    private void salvaOAnnulla(Runnable annulla) throws ArchivioException {
        DatiArchivio dati = new DatiArchivio();
        dati.aule = new ArrayList<>(aule.tutte());
        dati.docenti = new ArrayList<>(docenti.tuttiOrdinati());
        dati.prenotazioni = new ArrayList<>(prenotazioni.tutteOrdinate());
        dati.prossimoIdSerie = prenotazioni.getProssimoIdSerie();
        try {
            archivio.salva(dati);
        } catch (ArchivioException e) {
            annulla.run();
            throw e;
        }
    }

    /**
     * @brief Restituisce il momento attuale letto dall'orologio.
     * @return data e ora attuali secondo orologio
     */
    private LocalDateTime adesso() {
        return LocalDateTime.now(orologio);
    }
}