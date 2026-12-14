package com.mycompany.classroomflow.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mycompany.classroomflow.model.eccezioni.DatiNonValidiException;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * @brief Test di unità della classe Ricorrenza.
 *
 * I casi di test derivano dal contratto di dateSettimanali e dal flusso
 * alternativo 5a di UC13 (data di termine precedente alla data iniziale).
 *
 * Casi di test UTC5.1–UTC5.6, descritti secondo il modello
 * della lezione 18 (Test items, Input, Oracle).
 *
 * @author Giuseppe La Verghetta
 */
public class RicorrenzaTest {

    /**
     * @brief UTC5.1 Test Ricorrenza – dateSettimanali su tre settimane.
     *
     * Caso normale: tre settimane esatte danno tre date.
     *
     * @par Test items
     * class Ricorrenza, dateSettimanali
     * @par Input
     * Ricorrenza.dateSettimanali(05/01/2026, 19/01/2026)
     * @par Oracle
     * la lista è [05/01/2026, 12/01/2026, 19/01/2026]
     */
    @Test
    public void treSettimaneDannoTreDate() throws DatiNonValidiException {
        List<LocalDate> date = Ricorrenza.dateSettimanali(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 19));

        assertEquals(List.of(
                LocalDate.of(2026, 1, 5),
                LocalDate.of(2026, 1, 12),
                LocalDate.of(2026, 1, 19)), date);
    }

    /**
     * @brief UTC5.2 Test Ricorrenza – dateSettimanali con termine uguale all'inizio.
     *
     * Caso limite: termine uguale all'inizio dà una sola data.
     *
     * @par Test items
     * class Ricorrenza, dateSettimanali
     * @par Input
     * Ricorrenza.dateSettimanali(02/03/2026, 02/03/2026)
     * @par Oracle
     * la lista contiene solo 02/03/2026
     */
    @Test
    public void termineUgualeInizioDaUnaSolaData() throws DatiNonValidiException {
        LocalDate giorno = LocalDate.of(2026, 3, 2);

        List<LocalDate> date = Ricorrenza.dateSettimanali(giorno, giorno);

        assertEquals(List.of(giorno), date);
    }

    /**
     * @brief UTC5.3 Test Ricorrenza – dateSettimanali con termine in un altro giorno della settimana.
     *
     * Il termine non cade sullo stesso giorno della settimana: si
     * ferma all'ultima data che non supera il termine.
     *
     * @par Test items
     * class Ricorrenza, dateSettimanali
     * @par Input
     * Ricorrenza.dateSettimanali(05/01/2026, 25/01/2026)
     * @par Oracle
     * la lista ha 3 date e l'ultima è 19/01/2026
     */
    @Test
    public void nessunaDataSuperaIlTermine() throws DatiNonValidiException {
        List<LocalDate> date = Ricorrenza.dateSettimanali(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 25));

        assertEquals(3, date.size());
        assertEquals(LocalDate.of(2026, 1, 19), date.get(date.size() - 1));
    }

    /**
     * @brief UTC5.4 Test Ricorrenza – dateSettimanali con termine entro 7 giorni.
     *
     * Termine a meno di 7 giorni dall'inizio: solo la prima data.
     *
     * @par Test items
     * class Ricorrenza, dateSettimanali
     * @par Input
     * Ricorrenza.dateSettimanali(05/01/2026, 11/01/2026)
     * @par Oracle
     * la lista contiene solo 05/01/2026
     */
    @Test
    public void termineEntroUnaSettimanaDaUnaSolaData() throws DatiNonValidiException {
        List<LocalDate> date = Ricorrenza.dateSettimanali(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 11));

        assertEquals(List.of(LocalDate.of(2026, 1, 5)), date);
    }

    /**
     * @brief UTC5.5 Test Ricorrenza – dateSettimanali a cavallo di fine anno.
     *
     * Postcondizione: due date consecutive distano sempre 7 giorni,
     * anche a cavallo di fine anno.
     *
     * @par Test items
     * class Ricorrenza, dateSettimanali
     * @par Input
     * Ricorrenza.dateSettimanali(14/12/2026, 25/01/2027)
     * @par Oracle
     * la lista ha 7 date e ogni data è 7 giorni dopo la precedente
     */
    @Test
    public void dateConsecutiveDistanoSetteGiorni() throws DatiNonValidiException {
        List<LocalDate> date = Ricorrenza.dateSettimanali(
                LocalDate.of(2026, 12, 14), LocalDate.of(2027, 1, 25));

        assertEquals(7, date.size());
        for (int i = 1; i < date.size(); i++) {
            assertEquals(date.get(i - 1).plusDays(7), date.get(i));
        }
    }

    /**
     * @brief UTC5.6 Test Ricorrenza – dateSettimanali con termine precedente all'inizio.
     *
     * Flusso alternativo 5a di UC13: termine precedente all'inizio.
     *
     * @par Test items
     * class Ricorrenza, dateSettimanali
     * @par Input
     * Ricorrenza.dateSettimanali(12/01/2026, 05/01/2026)
     * @par Oracle
     * viene sollevata DatiNonValidiException
     */
    @Test
    public void terminePrecedenteSollevaEccezione() {
        assertThrows(DatiNonValidiException.class, () -> Ricorrenza.dateSettimanali(
                LocalDate.of(2026, 1, 12), LocalDate.of(2026, 1, 5)));
    }
}