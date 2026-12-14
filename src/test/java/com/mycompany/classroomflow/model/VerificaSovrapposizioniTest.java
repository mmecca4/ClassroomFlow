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
 *
 * Casi di test UTC13.1–UTC13.7, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Giuseppe La Verghetta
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
     * @brief UTC13.1 Test VerificaSovrapposizioni – trovaConflitti senza prenotazioni esistenti.
     *
     * Senza prenotazioni esistenti non ci sono conflitti.
     *
     * @par Test items
     * class VerificaSovrapposizioni, trovaConflitti
     * @par Input
     * - candidata: aula F1, Rossi, 12/01/2026 10-12
     * - esistenti: lista vuota
     * @par Oracle
     * la lista dei conflitti è vuota
     */
    @Test
    public void nessunaPrenotazioneEsistenteNessunConflitto() throws DatiNonValidiException {
        Prenotazione candidata = prenotazione(aulaF1, rossi, LUNEDI, 10, 12);

        assertTrue(verifica.trovaConflitti(candidata, List.of()).isEmpty());
    }

    /**
     * @brief UTC13.2 Test VerificaSovrapposizioni – trovaConflitti, stessa aula.
     *
     * Stessa aula e orari sovrapposti: conflitto (FI3.7).
     *
     * @par Test items
     * class VerificaSovrapposizioni, trovaConflitti
     * @par Input
     * - esistente: aula F1, Bianchi, 12/01/2026 9-11
     * - candidata: aula F1, Rossi, 12/01/2026 10-12
     * @par Oracle
     * i conflitti sono [esistente]
     */
    @Test
    public void stessaAulaOrariSovrappostiConflitto() throws DatiNonValidiException {
        Prenotazione esistente = prenotazione(aulaF1, bianchi, LUNEDI, 9, 11);
        Prenotazione candidata = prenotazione(aulaF1, rossi, LUNEDI, 10, 12);

        assertEquals(List.of(esistente),
                verifica.trovaConflitti(candidata, List.of(esistente)));
    }

    /**
     * @brief UTC13.3 Test VerificaSovrapposizioni – trovaConflitti, stesso docente.
     *
     * Stesso docente in un'altra aula, orari sovrapposti: conflitto (FI3.8).
     *
     * @par Test items
     * class VerificaSovrapposizioni, trovaConflitti
     * @par Input
     * - esistente: aula F2, Rossi, 12/01/2026 11-13
     * - candidata: aula F1, Rossi, 12/01/2026 10-12
     * @par Oracle
     * i conflitti sono [esistente]
     */
    @Test
    public void stessoDocenteOrariSovrappostiConflitto() throws DatiNonValidiException {
        Prenotazione esistente = prenotazione(aulaF2, rossi, LUNEDI, 11, 13);
        Prenotazione candidata = prenotazione(aulaF1, rossi, LUNEDI, 10, 12);

        assertEquals(List.of(esistente),
                verifica.trovaConflitti(candidata, List.of(esistente)));
    }

    /**
     * @brief UTC13.4 Test VerificaSovrapposizioni – trovaConflitti, risorse diverse.
     *
     * Orari sovrapposti ma aula e docente diversi: nessun conflitto.
     *
     * @par Test items
     * class VerificaSovrapposizioni, trovaConflitti
     * @par Input
     * - esistente: aula F2, Bianchi, 12/01/2026 10-12
     * - candidata: aula F1, Rossi, 12/01/2026 10-12
     * @par Oracle
     * la lista dei conflitti è vuota
     */
    @Test
    public void risorseDiverseNessunConflitto() throws DatiNonValidiException {
        Prenotazione esistente = prenotazione(aulaF2, bianchi, LUNEDI, 10, 12);
        Prenotazione candidata = prenotazione(aulaF1, rossi, LUNEDI, 10, 12);

        assertTrue(verifica.trovaConflitti(candidata, List.of(esistente)).isEmpty());
    }

    /**
     * @brief UTC13.5 Test VerificaSovrapposizioni – trovaConflitti, prenotazioni consecutive (valore limite).
     *
     * Caso limite: prenotazioni consecutive (la prima finisce quando
     * inizia la seconda) non sono in conflitto.
     *
     * @par Test items
     * class VerificaSovrapposizioni, trovaConflitti
     * @par Input
     * - esistente: aula F1, Rossi, 12/01/2026 10-12
     * - candidata: aula F1, Rossi, 12/01/2026 12-14
     * @par Oracle
     * la lista dei conflitti è vuota
     */
    @Test
    public void prenotazioniConsecutiveNessunConflitto() throws DatiNonValidiException {
        Prenotazione esistente = prenotazione(aulaF1, rossi, LUNEDI, 10, 12);
        Prenotazione candidata = prenotazione(aulaF1, rossi, LUNEDI, 12, 14);

        assertTrue(verifica.trovaConflitti(candidata, List.of(esistente)).isEmpty());
    }

    /**
     * @brief UTC13.6 Test VerificaSovrapposizioni – trovaConflitti, data diversa.
     *
     * Stessa aula e stesso orario ma in un altro giorno: nessun conflitto.
     *
     * @par Test items
     * class VerificaSovrapposizioni, trovaConflitti
     * @par Input
     * - esistente: aula F1, Rossi, 12/01/2026 10-12
     * - candidata: aula F1, Rossi, 13/01/2026 10-12
     * @par Oracle
     * la lista dei conflitti è vuota
     */
    @Test
    public void dataDiversaNessunConflitto() throws DatiNonValidiException {
        Prenotazione esistente = prenotazione(aulaF1, rossi, LUNEDI, 10, 12);
        Prenotazione candidata = prenotazione(aulaF1, rossi, LUNEDI.plusDays(1), 10, 12);

        assertTrue(verifica.trovaConflitti(candidata, List.of(esistente)).isEmpty());
    }

    /**
     * @brief UTC13.7 Test VerificaSovrapposizioni – trovaConflitti con più prenotazioni.
     *
     * Con più prenotazioni esistenti restituisce solo quelle in
     * conflitto, e la lista di partenza non viene modificata.
     *
     * @par Test items
     * class VerificaSovrapposizioni, trovaConflitti
     * @par Input
     * - candidata: aula F1, Rossi, 12/01/2026 10-12
     * - esistenti: [aula F1 Bianchi 9-11, aula F2 Bianchi 10-12, aula F2 Rossi 11-13]
     * @par Oracle
     * - i conflitti sono [aula F1 Bianchi 9-11, aula F2 Rossi 11-13]
     * - la lista esistenti non è modificata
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