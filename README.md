# Classroom Flow

Applicazione desktop per la gestione delle **aule**, dei **docenti** e delle **prenotazioni** del Dipartimento di Ingegneria dell'Informazione ed Elettrica e Matematica Applicata.

Progetto del corso di **Ingegneria del Software** — Gruppo 3.

## Componenti del gruppo

- Michele Manganiello
- Maria Mecca
- Dario Zinno
- Giuseppe La Verghetta

## Funzionalità

**Aule**
- Inserimento, modifica ed eliminazione di un'aula
- Ricerca per nome, per codice e per capienza minima

**Docenti**
- Inserimento, modifica ed eliminazione di un docente
- Elenco ordinato per cognome e ricerca per cognome o email

**Prenotazioni**
- Prenotazione singola di un'aula per un docente e un'attività
- Prenotazione ricorrente settimanale fino a una data di termine
- Controllo automatico delle sovrapposizioni per aula e per docente
- Elenco di tutte le prenotazioni con filtri per aula e per docente
- Cancellazione di una singola occorrenza o di un'occorrenza e di tutte le successive della serie
- Ricerca delle aule libere in una fascia oraria

I dati sono salvati automaticamente dopo ogni modifica nel file `classroomflow.dat`, nella cartella home dell'utente.

## Requisiti

- Java 11 o superiore
- Maven
- JavaFX 17 (scaricato automaticamente da Maven)

## Avvio

**Da NetBeans:** aprire il progetto e premere *Run Project* (F6).

**Da terminale**, nella cartella del progetto:

    mvn clean javafx:run

## Test

I test di unità sono scritti con JUnit 5 e coprono tutte le classi del modello e della persistenza (l'interfaccia grafica non è testata con JUnit).

**Da NetBeans:** *Clean and Build* oppure *Test Project* (Ctrl+F6).

**Da terminale:**

    mvn test

## Struttura del progetto

    src/main/java/com/mycompany/classroomflow/
    ├── model/          classi del dominio (Aula, Docente, Prenotazione, Serie, ...),
    │                   registri, Dipartimento e verifica delle sovrapposizioni
    │   └── eccezioni/  eccezioni controllate dell'applicazione
    ├── persistence/    salvataggio e caricamento dell'archivio su file
    └── ui/             avvio dell'applicazione, Navigatore, controller e messaggi

    src/main/resources/com/mycompany/classroomflow/ui/
                        viste FXML delle schermate e foglio di stile (stile.css)

    src/test/java/      test JUnit, con la stessa struttura dei package

    documenti/          Documento di Specifica dei Requisiti e Documento di Design

## Architettura

L'applicazione è divisa in tre package:

- **ui**: gestisce l'interazione con l'Operatore. Ogni schermata è composta da una vista FXML, che ne descrive la struttura grafica, e da un controller, che ne gestisce gli eventi.
- **model**: contiene i dati e le regole del dominio. I controller comunicano con il modello solo tramite la classe `Dipartimento`.
- **persistence**: salva e carica i dati tramite l'interfaccia `Archivio`, implementata da `ArchivioFile`.

## Documentazione

Il codice è commentato con tag Doxygen (`@brief`, `@pre`, `@post`, `@invariant`, ...). Per generare la documentazione, nella cartella del progetto:

    doxygen Doxyfile

Il Documento di Specifica dei Requisiti e il Documento di Design si trovano nella cartella `documenti/`.
