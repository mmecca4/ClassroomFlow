/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.mycompany.classroomflow.model;

import com.mycompany.classroomflow.model.eccezioni.SovrapposizioneException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Elenco delle prenotazioni del dipartimento.
 *
 * Gestisce inserimento singolo e di una serie, cancellazione di
 * un'occorrenza o di un'occorrenza con tutte le successive della stessa
 * serie, elenco ordinato, filtro per aula e docente, disponibilità di
 * un'aula e conteggio delle prenotazioni future (FI3.1–FI3.17). Il
 * controllo dei conflitti è delegato a VerificaSovrapposizioni.
 *
 * @invariant Non esistono due prenotazioni della stessa aula, o dello
 *            stesso docente, con intervalli sovrapposti.
 *
 * @author Maria Mecca
 */
public class RegistroPrenotazioni {

    private final List<Prenotazione> prenotazioni = new ArrayList<>();
    private int prossimoIdSerie;

    // Il controllo dei conflitti è delegato: il registro decide solo cosa fare se ce ne sono.
    private final VerificaSovrapposizioni verifica = new VerificaSovrapposizioni();

    /**
     * @brief Inserisce una prenotazione singola.
     * @param[in] p la prenotazione da inserire
     * @pre p != null
     * @post Se p non e' in conflitto, fa parte del registro.
     * @post Se p e' in conflitto, il registro non e' modificato.
     * @throws SovrapposizioneException con le prenotazioni in conflitto
     *         per aula o per docente (FI3.7, FI3.8)
     */
    public void inserisci(Prenotazione p) throws SovrapposizioneException {
        assert p != null : "precondizione violata";

        List<Prenotazione> conflitti = verifica.trovaConflitti(p, prenotazioni);
        if (!conflitti.isEmpty()) {
            // Ordinati come nell'elenco delle prenotazioni, così l'interfaccia li mostra in ordine.
            Collections.sort(conflitti);
            throw new SovrapposizioneException(
                    "L'aula o il docente sono già impegnati in questo orario", conflitti);
        }
        prenotazioni.add(p);
    }

    /**
     * @brief Inserisce tutte le occorrenze di una prenotazione ricorrente.
     * @param[in] occorrenze le occorrenze da inserire, tutte della stessa serie
     * @pre occorrenze != null && !occorrenze.isEmpty()
     * @post Se nessuna occorrenza e' in conflitto, tutte fanno parte del registro.
     * @post Se almeno un'occorrenza e' in conflitto, il registro non e' modificato.
     * @throws SovrapposizioneException con le date delle occorrenze in conflitto,
     *         in ordine cronologico
     */
    public void inserisciSerie(List<Prenotazione> occorrenze)
            throws SovrapposizioneException {
        assert occorrenze != null && !occorrenze.isEmpty() : "precondizione violata";

        // Prima si controllano tutte le occorrenze, poi si inserisce: o tutte o nessuna.
        List<Prenotazione> inConflitto = new ArrayList<>();
        for (Prenotazione occorrenza : occorrenze) {
            if (!verifica.trovaConflitti(occorrenza, prenotazioni).isEmpty()) {
                inConflitto.add(occorrenza);
            }
        }
        if (!inConflitto.isEmpty()) {
            Collections.sort(inConflitto);
            throw new SovrapposizioneException(
                    "Prenotazione ricorrente non inserita. Date in conflitto: "
                    + elencoDate(inConflitto), inConflitto);
        }
        prenotazioni.addAll(occorrenze);
    }

    /**
     * @brief Restituisce un nuovo identificativo per una serie.
     * @return un identificativo mai restituito prima
     * @post prossimoIdSerie è incrementato di 1
     */
    public int nuovoIdSerie() {
        // Restituisce il valore attuale e poi lo incrementa (post-incremento).
        return prossimoIdSerie++;
    }

    /**
     * @brief Restituisce l'identificativo che verra' assegnato alla prossima serie.
     *
     * Usato da Dipartimento per salvare il contatore nell'archivio (ED4).
     * Visibile solo nel package model: serve alla persistenza, non all'interfaccia.
     *
     * @return il valore che nuovoIdSerie() restituira' alla prossima chiamata
     * @post il registro non e' modificato
     */
    int getProssimoIdSerie() {
        return prossimoIdSerie;
    }

    /**
     * @brief Reimposta il contatore delle serie.
     *
     * Usato da Dipartimento.carica per ripristinare il contatore letto
     * dall'archivio, cosi' le nuove serie non riusano identificativi esistenti.
     * Visibile solo nel package model: dall'esterno si potrebbe violare
     * l'unicita' degli identificativi delle serie.
     *
     * @param[in] valore il prossimo identificativo da assegnare
     * @post getProssimoIdSerie() == valore
     */
    void setProssimoIdSerie(int valore) {
        this.prossimoIdSerie = valore;
    }

    /**
     * @brief Rimuove una prenotazione (singola o una sola occorrenza di una serie).
     * @param[in] p la prenotazione da rimuovere
     * @pre p != null
     * @post p non fa parte del registro
     * @post le altre occorrenze della stessa serie restano invariate (FI3.15)
     */
    public void rimuovi(Prenotazione p) {
        assert p != null : "precondizione violata";

        prenotazioni.remove(p);
    }

    /**
     * @brief Conta le occorrenze che verrebbero cancellate da rimuoviOccorrenzeDa(p).
     * @param[in] p occorrenza da cui partire
     * @return il numero di occorrenze della serie di p con inizio non
     *         precedente a quello di p, p compresa; 1 se p è singola
     * @pre p != null
     * @post il registro non è modificato
     */
    public int contaOccorrenzeDa(Prenotazione p) {
        assert p != null : "precondizione violata";

        return occorrenzeDa(p).size();
    }

    /**
     * @brief Rimuove un'occorrenza e tutte le successive della stessa serie.
     * @param[in] p occorrenza da cui partire
     * @return le occorrenze rimosse, in ordine cronologico
     * @pre p != null
     * @post p e le occorrenze successive della sua serie non fanno parte del registro
     * @post le occorrenze precedenti a p restano nel registro (FI3.16, FI3.17)
     */
    public List<Prenotazione> rimuoviOccorrenzeDa(Prenotazione p) {
        assert p != null : "precondizione violata";

        List<Prenotazione> daRimuovere = occorrenzeDa(p);
        prenotazioni.removeAll(daRimuovere);
        return daRimuovere;
    }

    /**
     * @brief Reinserisce prenotazioni rimosse in precedenza.
     *
     * Usato da Dipartimento per annullare una cancellazione se il
     * salvataggio fallisce (NF4.2).
     *
     * @param[in] rimosse le prenotazioni restituite da rimuoviOccorrenzeDa
     * @pre rimosse != null
     * @pre le prenotazioni di rimosse non sono in conflitto con quelle del registro
     * @post tutte le prenotazioni di rimosse fanno parte del registro
     */
    public void ripristina(List<Prenotazione> rimosse) {
        assert rimosse != null : "precondizione violata";

        // Nessun controllo dei conflitti: per la precondizione erano già nel registro.
        prenotazioni.addAll(rimosse);
    }

    /**
     * @brief Restituisce tutte le prenotazioni in ordine (FI3.11).
     * @return copia non modificabile delle prenotazioni, ordinate per data,
     *         ora di inizio e codice dell'aula
     */
    public List<Prenotazione> tutteOrdinate() {
        // Si ordina una copia: l'elenco interno non viene esposto né modificato.
        List<Prenotazione> copia = new ArrayList<>(prenotazioni);
        Collections.sort(copia);
        return Collections.unmodifiableList(copia);
    }

    /**
     * @brief Filtra le prenotazioni per aula e/o docente (FI3.12–FI3.14).
     *
     * Applica solo i filtri non nulli: con entrambi i parametri nulli
     * restituisce tutte le prenotazioni.
     *
     * @param[in] codiceAula   codice dell'aula, oppure null per non filtrare per aula
     * @param[in] emailDocente email del docente, oppure null per non filtrare per docente
     * @return copia non modificabile delle prenotazioni che soddisfano i
     *         filtri, nello stesso ordine di tutteOrdinate()
     * @post il registro non è modificato
     */
    public List<Prenotazione> filtra(String codiceAula, String emailDocente) {
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : tutteOrdinate()) {
            boolean aulaOk = codiceAula == null || haAula(p, codiceAula);
            boolean docenteOk = emailDocente == null || haDocente(p, emailDocente);
            if (aulaOk && docenteOk) {
                risultato.add(p);
            }
        }
        return Collections.unmodifiableList(risultato);
    }

    /**
     * @brief Verifica se un'aula è libera in un intervallo di tempo.
     * @param[in] aula   aula da verificare
     * @param[in] data   data dell'intervallo
     * @param[in] inizio ora di inizio
     * @param[in] fine   ora di fine
     * @return true se nessuna prenotazione dell'aula si sovrappone all'intervallo
     * @pre aula, data, inizio e fine non sono null
     * @pre fine è successiva a inizio
     * @post il registro non è modificato
     */
    public boolean aulaLibera(Aula aula, LocalDate data, LocalTime inizio, LocalTime fine) {
        assert aula != null && data != null && inizio != null && fine != null
                : "precondizione violata";

        // Stesso criterio di Prenotazione.siSovrapponeTemporalmente: qui però non c'è
        // una prenotazione da confrontare, ma solo una fascia oraria.
        for (Prenotazione p : prenotazioni) {
            boolean sovrapposta = p.getData().equals(data)
                    && p.getOraInizio().isBefore(fine)
                    && inizio.isBefore(p.getOraFine());
            if (p.getAula().equals(aula) && sovrapposta) {
                return false;
            }
        }
        return true;
    }

    /**
     * @brief Conta le prenotazioni future di un'aula (FI1.6).
     * @param[in] codice codice dell'aula
     * @param[in] adesso momento attuale
     * @return il numero di prenotazioni dell'aula con inizio successivo ad adesso
     * @pre codice != null && adesso != null
     */
    public int contaFuturePerAula(String codice, LocalDateTime adesso) {
        assert codice != null && adesso != null : "precondizione violata";

        int conteggio = 0;
        for (Prenotazione p : prenotazioni) {
            if (haAula(p, codice) && p.isFutura(adesso)) {
                conteggio++;
            }
        }
        return conteggio;
    }

    /**
     * @brief Conta le prenotazioni future di un docente (FI2.6).
     * @param[in] email  email del docente
     * @param[in] adesso momento attuale
     * @return il numero di prenotazioni del docente con inizio successivo ad adesso
     * @pre email != null && adesso != null
     */
    public int contaFuturePerDocente(String email, LocalDateTime adesso) {
        assert email != null && adesso != null : "precondizione violata";

        int conteggio = 0;
        for (Prenotazione p : prenotazioni) {
            if (haDocente(p, email) && p.isFutura(adesso)) {
                conteggio++;
            }
        }
        return conteggio;
    }

    /**
     * Restituisce p e le occorrenze successive della sua serie, in ordine cronologico;
     * solo p se è una prenotazione singola. Usato da contaOccorrenzeDa e
     * rimuoviOccorrenzeDa, così le due operazioni considerano sempre le stesse occorrenze.
     */
    private List<Prenotazione> occorrenzeDa(Prenotazione p) {
        List<Prenotazione> risultato = new ArrayList<>();
        if (!p.faParteDiSerie()) {
            risultato.add(p);
            return risultato;
        }
        for (Prenotazione q : prenotazioni) {
            // Le serie si confrontano per id: dopo il caricamento da file
            // potrebbero non essere più lo stesso oggetto.
            boolean stessaSerie = q.faParteDiSerie()
                    && q.getSerie().getId() == p.getSerie().getId();
            if (stessaSerie && !q.getInizio().isBefore(p.getInizio())) {
                risultato.add(q);
            }
        }
        Collections.sort(risultato);
        return risultato;
    }

    /**
     * Elenca le date delle prenotazioni indicate, per il messaggio di errore (IU5.2).
     */
    private String elencoDate(List<Prenotazione> elenco) {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        StringBuilder testo = new StringBuilder();
        for (Prenotazione p : elenco) {
            if (testo.length() > 0) {
                testo.append(", ");
            }
            testo.append(p.getData().format(formato));
        }
        return testo.toString();
    }

    // Confronti sugli identificativi senza distinguere maiuscole e minuscole
    // (ED1.1, ED2.1); raccolti qui per non ripeterli in filtra e nei conteggi.

    private boolean haAula(Prenotazione p, String codice) {
        return p.getAula().getCodice().equalsIgnoreCase(codice.trim());
    }

    private boolean haDocente(Prenotazione p, String email) {
        return p.getDocente().getEmail().equalsIgnoreCase(email.trim());
    }
}