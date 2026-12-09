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
 */
public class RicorrenzaTest {

    /**
     * @brief Caso normale: tre settimane esatte danno tre date.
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
     * @brief Caso limite: termine uguale all'inizio dà una sola data.
     */
    @Test
    public void termineUgualeInizioDaUnaSolaData() throws DatiNonValidiException {
        LocalDate giorno = LocalDate.of(2026, 3, 2);

        List<LocalDate> date = Ricorrenza.dateSettimanali(giorno, giorno);

        assertEquals(List.of(giorno), date);
    }

    /**
     * @brief Il termine non cade sullo stesso giorno della settimana: si
     *        ferma all'ultima data che non supera il termine.
     */
    @Test
    public void nessunaDataSuperaIlTermine() throws DatiNonValidiException {
        List<LocalDate> date = Ricorrenza.dateSettimanali(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 25));

        assertEquals(3, date.size());
        assertEquals(LocalDate.of(2026, 1, 19), date.get(date.size() - 1));
    }

    /**
     * @brief Termine a meno di 7 giorni dall'inizio: solo la prima data.
     */
    @Test
    public void termineEntroUnaSettimanaDaUnaSolaData() throws DatiNonValidiException {
        List<LocalDate> date = Ricorrenza.dateSettimanali(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 11));

        assertEquals(List.of(LocalDate.of(2026, 1, 5)), date);
    }

    /**
     * @brief Postcondizione: due date consecutive distano sempre 7 giorni,
     *        anche a cavallo di fine anno.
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
     * @brief Flusso alternativo 5a di UC13: termine precedente all'inizio.
     */
    @Test
    public void terminePrecedenteSollevaEccezione() {
        assertThrows(DatiNonValidiException.class, () -> Ricorrenza.dateSettimanali(
                LocalDate.of(2026, 1, 12), LocalDate.of(2026, 1, 5)));
    }
}