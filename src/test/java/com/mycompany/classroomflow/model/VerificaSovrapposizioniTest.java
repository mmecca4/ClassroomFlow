package com.mycompany.classroomflow.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @brief Test di unità della classe VerificaSovrapposizioni.
 *
 * I casi di test derivano dalla regola di conflitto (FI3.7, FI3.8) e da
 * UC18: c'è conflitto solo se le prenotazioni si sovrappongono nel tempo
 * e usano la stessa aula o lo stesso docente.
 */
public class VerificaSovrapposizioniTest {

    private static final LocalDate LUNEDI = LocalDate.of(2026, 1, 12);

    private VerificaSovrapposizioni verifica;
    private Aula aulaF1;
    private Aula aulaF2;
    private Docente rossi;
    private Docente bianchi;

    /**
     * @brief Prepara aule, docenti e l'oggetto da testare prima di ogni test.
     */
    @BeforeEach
    public void preparaDati() throws DatiNonValidiException {
        verifica = new VerificaSovrapposizioni();
        aulaF1 = new Aula("F1", "Aula F1", "F", 0, 100);
        aulaF2 = new Aula("F2", "Aula F2", "F", 1, 80);
        rossi = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        bianchi = new Docente("l.bianchi@unisa.it", "Laura", "Bianchi");
    }

    /**
     * @brief Crea una prenotazione singola (senza serie) per i test.
     */
    private Prenotazione prenotazione(Aula aula, Docente docente, LocalDate data,
                                      int oraInizio, int oraFine) throws DatiNonValidiException {
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                data, LocalTime.of(oraInizio, 0), LocalTime.of(oraFine, 0), null);
    }

    /**
     * @brief Senza prenotazioni esistenti non ci sono conflitti.
     */
    @Test
    public void nessunaPrenotazioneEsistenteNessunConflitto() throws DatiNonValidiException {
        Prenotazione candidata = prenotazione(aulaF1, rossi, LUNEDI, 10, 12);

        assertTrue(verifica.trovaConflitti(candidata, List.of()).isEmpty());
    }

    /**
     * @brief Stessa aula e orari sovrapposti: conflitto (FI3.7).
     */
    @Test
    public void stessaAulaOrariSovrappostiConflitto() throws DatiNonValidiException {
        Prenotazione esistente = prenotazione(aulaF1, bianchi, LUNEDI, 9, 11);
        Prenotazione candidata = prenotazione(aulaF1, rossi, LUNEDI, 10, 12);

        assertEquals(List.of(esistente),
                verifica.trovaConflitti(candidata, List.of(esistente)));
    }

    /**
     * @brief Stesso docente in un'altra aula, orari sovrapposti: conflitto (FI3.8).
     */
    @Test
    public void stessoDocenteOrariSovrappostiConflitto() throws DatiNonValidiException {
        Prenotazione esistente = prenotazione(aulaF2, rossi, LUNEDI, 11, 13);
        Prenotazione candidata = prenotazione(aulaF1, rossi, LUNEDI, 10, 12);

        assertEquals(List.of(esistente),
                verifica.trovaConflitti(candidata, List.of(esistente)));
    }

    /**
     * @brief Orari sovrapposti ma aula e docente diversi: nessun conflitto.
     */
    @Test
    public void risorseDiverseNessunConflitto() throws DatiNonValidiException {
        Prenotazione esistente = prenotazione(aulaF2, bianchi, LUNEDI, 10, 12);
        Prenotazione candidata = prenotazione(aulaF1, rossi, LUNEDI, 10, 12);

        assertTrue(verifica.trovaConflitti(candidata, List.of(esistente)).isEmpty());
    }

    /**
     * @brief Caso limite: prenotazioni consecutive (la prima finisce quando
     *        inizia la seconda) non sono in conflitto.
     */
    @Test
    public void prenotazioniConsecutiveNessunConflitto() throws DatiNonValidiException {
        Prenotazione esistente = prenotazione(aulaF1, rossi, LUNEDI, 10, 12);
        Prenotazione candidata = prenotazione(aulaF1, rossi, LUNEDI, 12, 14);

        assertTrue(verifica.trovaConflitti(candidata, List.of(esistente)).isEmpty());
    }

    /**
     * @brief Stessa aula e stesso orario ma in un altro giorno: nessun conflitto.
     */
    @Test
    public void dataDiversaNessunConflitto() throws DatiNonValidiException {
        Prenotazione esistente = prenotazione(aulaF1, rossi, LUNEDI, 10, 12);
        Prenotazione candidata = prenotazione(aulaF1, rossi, LUNEDI.plusDays(1), 10, 12);

        assertTrue(verifica.trovaConflitti(candidata, List.of(esistente)).isEmpty());
    }

    /**
     * @brief Con più prenotazioni esistenti restituisce solo quelle in
     *        conflitto, e la lista di partenza non viene modificata.
     */
    @Test
    public void restituisceSoloIConflittiENonModificaLaLista() throws DatiNonValidiException {
        Prenotazione conflittoAula = prenotazione(aulaF1, bianchi, LUNEDI, 9, 11);
        Prenotazione conflittoDocente = prenotazione(aulaF2, rossi, LUNEDI, 11, 13);
        Prenotazione nessunConflitto = prenotazione(aulaF2, bianchi, LUNEDI, 10, 12);
        Prenotazione candidata = prenotazione(aulaF1, rossi, LUNEDI, 10, 12);

        List<Prenotazione> esistenti = new ArrayList<>(
                List.of(conflittoAula, nessunConflitto, conflittoDocente));
        List<Prenotazione> copia = new ArrayList<>(esistenti);

        List<Prenotazione> conflitti = verifica.trovaConflitti(candidata, esistenti);

        assertEquals(List.of(conflittoAula, conflittoDocente), conflitti);
        assertEquals(copia, esistenti);
    }
}