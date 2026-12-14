package com.mycompany.classroomflow.ui;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.scene.control.DatePicker;
import javafx.util.StringConverter;

/**
 * @brief Inserimento della data da calendario o da tastiera (IU4.1, IU4.2).
 *
 * Rende scrivibili i DatePicker delle finestre Nuova prenotazione e Cerca
 * aule libere e interpreta le date scritte nei formati più comuni:
 * giorno e mese con una o due cifre, anno con due o quattro cifre,
 * separati da "/", "-", "." o spazio ("9/2/26", "09-02-2026"), oppure le
 * sole cifre nella forma ggmmaa o ggmmaaaa ("090226", "09022026").
 * L'anno a due cifre è inteso tra il 2000 e il 2099.
 *
 * Classe di utilità senza stato, usata da più controller: il codice di
 * lettura delle date è scritto una sola volta (DRY).
 *
 * @author Giuseppe La Verghetta
 */
final class CampoData {

    /** Formato con cui la data scelta viene mostrata nel campo. */
    private static final DateTimeFormatter FORMATO_MOSTRATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * @brief Costruttore privato: la classe contiene solo metodi statici.
     */
    private CampoData() {
    }

    /**
     * @brief Rende il calendario scrivibile da tastiera.
     * @param[in] campo calendario da configurare
     * @pre campo != null
     * @post Il campo accetta la scrittura da tastiera nei formati descritti
     *       sopra e mostra la data scelta come gg/mm/aaaa.
     */
    static void configura(DatePicker campo) {
        campo.setEditable(true);
        campo.setPromptText("es. 9/2/26");
        campo.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate data) {
                return data == null ? "" : data.format(FORMATO_MOSTRATO);
            }

            @Override
            public LocalDate fromString(String testo) {
                // Una data non valida diventa "nessuna data": il campo si
                // svuota e il controller mostra il messaggio d'errore,
                // invece di tenere senza avvisare la data precedente.
                return interpreta(testo);
            }
        });
    }

    /**
     * @brief Conferma la data scritta nel campo prima di usarla.
     *
     * Serve quando l'Operatore scrive la data e preme subito Cerca o
     * Conferma: legge il testo del campo e lo trasforma in data.
     *
     * @param[in] campo calendario da leggere
     * @param[in] nome nome del campo, usato nel messaggio d'errore
     * @return true se il campo è vuoto o contiene una data valida (che
     *         diventa il valore del campo); false se il testo non è una
     *         data valida, dopo aver mostrato il messaggio d'errore (IU5.1)
     */
    static boolean confermaTesto(DatePicker campo, String nome) {
        String testo = campo.getEditor().getText();
        if (testo == null || testo.isBlank()) {
            campo.setValue(null);
            return true;
        }
        LocalDate data = interpreta(testo);
        if (data == null) {
            Messaggi.errore(nome + ": scrivi una data valida, ad esempio 9/2/26, "
                    + "09/02/2026 o 090226, oppure sceglila dal calendario.");
            return false;
        }
        campo.setValue(data);
        return true;
    }

    /**
     * @brief Trasforma un testo in data.
     * @param[in] testo testo scritto dall'Operatore
     * @return la data corrispondente; null se il testo è vuoto, non è in
     *         uno dei formati accettati o indica una data inesistente
     *         (ad esempio 31/2/26)
     */
    static LocalDate interpreta(String testo) {
        if (testo == null || testo.isBlank()) {
            return null;
        }
        String t = testo.strip();
        String giorno;
        String mese;
        String anno;

        if (t.matches("\\d{6}|\\d{8}")) {
            // Solo cifre: ggmmaa oppure ggmmaaaa.
            giorno = t.substring(0, 2);
            mese = t.substring(2, 4);
            anno = t.substring(4);
        } else {
            // Giorno, mese e anno separati da "/", "-", "." o spazi.
            String[] parti = t.split("[/.\\-\\s]+");
            if (parti.length != 3) {
                return null;
            }
            giorno = parti[0];
            mese = parti[1];
            anno = parti[2];
            if (!giorno.matches("\\d{1,2}") || !mese.matches("\\d{1,2}")
                    || !anno.matches("\\d{2}|\\d{4}")) {
                return null;
            }
        }

        int a = Integer.parseInt(anno);
        if (anno.length() == 2) {
            a += 2000;
        }
        try {
            return LocalDate.of(a, Integer.parseInt(mese), Integer.parseInt(giorno));
        } catch (DateTimeException e) {
            return null;   // data inesistente, ad esempio 31/2 o mese 13
        }
    }
}