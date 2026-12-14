<p align="center">
  <img src="src/main/resources/com/mycompany/classroomflow/ui/logo.png" alt="Logo di ClassroomFlow" width="360">
</p>

<h1 align="center">ClassroomFlow</h1>

<p align="center">
  <b>Gestione di aule, docenti e prenotazioni per un dipartimento universitario</b><br>
  Progetto di Ingegneria del Software – Gruppo 3<br>
  Università degli Studi di Salerno – DIEM
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-11%2B-orange" alt="Java 11+">
  <img src="https://img.shields.io/badge/JavaFX-17-blue" alt="JavaFX 17">
  <img src="https://img.shields.io/badge/Maven-build-red" alt="Maven">
  <img src="https://img.shields.io/badge/JUnit-5-green" alt="JUnit 5">
  <img src="https://img.shields.io/badge/test-222%20superati-brightgreen" alt="222 test superati">
</p>

---

## Indice

1. [Panoramica](#panoramica)
2. [Schermate](#schermate)
3. [Funzionalità](#funzionalità)
4. [Requisiti tecnici](#requisiti-tecnici)
5. [Installazione e avvio](#installazione-e-avvio)
6. [Salvataggio dei dati](#salvataggio-dei-dati)
7. [Architettura](#architettura)
8. [Struttura del progetto](#struttura-del-progetto)
9. [Test automatici](#test-automatici)
10. [Documentazione](#documentazione)
11. [Autori](#autori)

---

## Panoramica

**ClassroomFlow** è un'applicazione desktop in Java e JavaFX che permette all'**Operatore di segreteria** del Dipartimento di Ingegneria dell'Informazione ed Elettrica e Matematica Applicata (DIEM) di gestire in un unico strumento:

- l'anagrafica delle **aule** e dei **docenti**;
- le **prenotazioni** delle aule, singole o ricorrenti ogni settimana;
- la **ricerca delle aule libere** in una data e in una fascia oraria.

L'applicazione è **monoutente** e funziona **senza connessione di rete**. Tutti i dati sono salvati automaticamente su un file locale dopo ogni modifica, e il sistema **impedisce i conflitti**: la stessa aula o lo stesso docente non possono avere due prenotazioni sovrapposte.

---

## Schermate

*Le schermate mostrano dati di esempio.*

<p align="center">
  <img src="immagini/home.png" alt="Home Page" width="720"><br>
  <em>Home Page: da qui si accede alle tre aree dell'applicazione</em>
</p>

<p align="center">
  <img src="immagini/prenotazioni.png" alt="Elenco delle prenotazioni" width="720"><br>
  <em>Elenco delle prenotazioni in ordine di data e ora, con filtri per aula e per docente. Il segno ✓ indica le prenotazioni ricorrenti</em>
</p>

<table>
  <tr>
    <td align="center" width="50%">
      <img src="immagini/nuova-prenotazione.png" alt="Nuova prenotazione"><br>
      <em>Nuova prenotazione ricorrente</em>
    </td>
    <td align="center" width="50%">
      <img src="immagini/conflitto.png" alt="Prenotazione rifiutata per conflitto"><br>
      <em>La serie è in conflitto con le lezioni di Ingegneria del software in aula A1: non viene inserita e sono elencate tutte le date in conflitto</em>
    </td>
  </tr>
</table>

<p align="center">
  <img src="immagini/aule-libere.png" alt="Ricerca delle aule libere" width="620"><br>
  <em>Ricerca delle aule libere il 21/12/2026 dalle 9:00 alle 11:00 con almeno 50 posti: l'aula A1 è esclusa perché occupata, LAB1 e SEM perché troppo piccole</em>
</p>

<table>
  <tr>
    <td align="center" width="50%">
      <img src="immagini/aule.png" alt="Gestione delle aule"><br>
      <em>Gestione delle aule</em>
    </td>
    <td align="center" width="50%">
      <img src="immagini/docenti.png" alt="Gestione dei docenti"><br>
      <em>Gestione dei docenti, in ordine di cognome</em>
    </td>
  </tr>
</table>

---

## Funzionalità

### Aule
- Inserimento di un'aula con **codice univoco**, nome, edificio, piano e capienza.
- Modifica dei dati (il codice non si può modificare).
- Eliminazione con richiesta di conferma, **impedita se l'aula ha prenotazioni future**. Le prenotazioni passate restano nello storico.
- Ricerca per **nome** (anche parziale), per **codice** o per **capienza minima**.

### Docenti
- Inserimento di un docente con **email univoca** (controllata nel formato), nome e cognome.
- Modifica di nome e cognome (l'email non si può modificare).
- Eliminazione con richiesta di conferma, **impedita se il docente ha prenotazioni future**.
- Elenco **ordinato per cognome e nome**, con ricerca per cognome o per email.

### Prenotazioni
- **Prenotazione singola**: aula, docente, tipo di attività (*Lezione*, *Esame*, *Seminario*, *Altro*), denominazione, data e orario.
- **Prenotazione ricorrente settimanale** fino a una data di termine inclusa.
- **Controllo automatico delle sovrapposizioni** per aula e per docente. Due prenotazioni consecutive (ad esempio 9:00–11:00 e 11:00–13:00) non sono in conflitto.
- Per una serie ricorrente vale la regola **"tutto o niente"**: se anche una sola occorrenza è in conflitto, la serie non viene inserita e sono mostrate **tutte le date in conflitto**.
- **Elenco di tutte le prenotazioni**, comprese le passate, in ordine di data e ora, con **filtri combinati per aula e per docente**.
- **Cancellazione** di una prenotazione singola oppure, per una serie, di *solo questa occorrenza* o di *questa e tutte le successive*.

### Ricerca delle aule libere
- Elenco delle aule libere in una **data** e in una **fascia oraria**, con filtro facoltativo sulla **capienza minima**.

### Comodità d'uso
- Menu **Aula** e **Docente** con **ricerca**: scrivendo, ad esempio, *"ma"* il menu mostra solo le voci che lo contengono.
- **Date** scelte dal calendario o scritte da tastiera (`9/2/26`, `9.2.2026`, `090226`, …).
- **Orari** scritti in modo libero: `9` diventa `9:00`, e `9.30` diventa `9:30`.
- Messaggi d'errore chiari, che indicano il campo da correggere.

---

## Requisiti tecnici

| Componente | Versione |
|---|---|
| JDK | 11 o superiore |
| Apache Maven | 3.x |
| JavaFX | 17 (scaricato automaticamente da Maven) |
| JUnit | 5 (scaricato automaticamente da Maven) |

Non servono database, server o connessione a Internet.

---

## Installazione e avvio

**1. Scaricare il progetto**

```bash
git clone https://github.com/mmecca4/ClassroomFlow.git
cd ClassroomFlow
```

**2. Avviare l'applicazione**

- **Da NetBeans:** *File → Open Project*, scegliere la cartella `ClassroomFlow` e premere **Run Project** (F6).
- **Da terminale:**

```bash
mvn clean javafx:run
```

**Altri comandi utili**

```bash
mvn compile    # compila il progetto
mvn test       # esegue tutti i test automatici
```

---

## Salvataggio dei dati

I dati sono salvati nel file **`classroomflow.dat`**, nella cartella home dell'utente:

| Sistema | Percorso |
|---|---|
| macOS / Linux | `~/classroomflow.dat` |
| Windows | `C:\Users\<nome utente>\classroomflow.dat` |

- Il file è creato alla prima modifica. Al primo avvio l'applicazione parte vuota.
- Il salvataggio è **sicuro**: i dati vengono scritti prima su un file temporaneo, che poi sostituisce quello vecchio in un solo passaggio. Un'interruzione a metà quindi non rovina l'archivio.
- Se il salvataggio non riesce, **la modifica viene annullata** anche in memoria e l'Operatore viene avvisato.
- Se all'avvio il file risulta danneggiato, l'applicazione mostra un messaggio e **non lo modifica**.
- Per fare una copia di sicurezza basta copiare il file. Per ripartire da zero basta eliminarlo, ad applicazione chiusa.

---

## Architettura

L'applicazione segue lo schema **Model-View-Controller** ed è divisa in tre package:

| Package | Responsabilità |
|---|---|
| `ui` | Interfaccia grafica: viste FXML, controller, navigazione tra le schermate e messaggi all'Operatore |
| `model` | Dominio: aule, docenti, prenotazioni, serie, registri e regole (unicità, sovrapposizioni, ricorrenza) |
| `model.eccezioni` | Gerarchia di eccezioni controllate, con radice `ClassroomFlowException` |
| `persistence` | Salvataggio e caricamento dell'archivio su file |

**Scelte di progetto principali**

- **Facade:** i controller comunicano con il modello solo tramite la classe `Dipartimento`, che coordina i registri e salva l'archivio dopo ogni modifica.
- **Singola responsabilità:** ogni classe ha un solo compito. Per esempio, la regola di conflitto è isolata in `VerificaSovrapposizioni` e il calcolo delle date di una serie in `Ricorrenza`.
- **Inversione delle dipendenze:** `Dipartimento` dipende dall'interfaccia `Archivio`, non dal file. Nei test si usa un archivio in memoria, e in futuro si potrebbe passare a un database senza modificare il modello.
- **Programmazione per contratto:** precondizioni, postcondizioni e invarianti sono documentati con i tag `@pre`, `@post` e `@invariant`.
- **Dati sempre validi:** ogni classe del dominio controlla i propri dati nel costruttore. Il tipo di attività è un `enum`, quindi non può assumere valori non previsti.

---

## Struttura del progetto

```
ClassroomFlow/
├── src/main/java/
│   ├── module-info.java
│   └── com/mycompany/classroomflow/
│       ├── model/          Aula, Docente, Prenotazione, Serie, TipoAttivita,
│       │   │               registri, Dipartimento, Ricorrenza, VerificaSovrapposizioni
│       │   └── eccezioni/  eccezioni controllate dell'applicazione
│       ├── persistence/    ArchivioFile (salvataggio su file)
│       └── ui/             App, Navigatore, controller, Messaggi, CampoData
├── src/main/resources/com/mycompany/classroomflow/ui/
│                           viste FXML, foglio di stile (stile.css) e logo
├── src/test/java/          test JUnit, con la stessa struttura dei package
├── documenti/              Documento di Specifica dei Requisiti e Documento di Design
├── immagini/               schermate dell'applicazione usate in questo README
├── Doxyfile                configurazione di Doxygen
└── pom.xml                 configurazione di Maven
```

---

## Test automatici

Il progetto contiene **222 test JUnit 5**, distribuiti in **21 classi di test**, che coprono tutte le classi del modello, la persistenza e la lettura delle date. Come previsto dal corso, l'interfaccia grafica non è testata con JUnit.

```bash
mvn test
```

Da NetBeans: **Test Project** (Ctrl+F6).

**Come sono scritti i test**

- Ogni caso di test segue il **modello della lezione 18**: ha un identificativo e le sezioni **Test items**, **Input** e **Oracle**.
- I test di unità sono numerati **dal basso verso l'alto**: si parte dalle classi che non dipendono da nessun'altra (`TipoAttivita` è **UTC1**) fino a `Dipartimento` (**UTC19**) e `CampoData` (**UTC20**).
- Il test di integrazione tra `Dipartimento` e `ArchivioFile` è **ITC1**: verifica che i dati si conservino tra un avvio e l'altro.
- I test di `Dipartimento` usano un **test stub** (`ArchivioInMemoria`) al posto del file e un **orologio fermo**, così i risultati non dipendono dal giorno in cui si eseguono.
- I test sui file lavorano in una **cartella temporanea**, cancellata alla fine, e non toccano mai l'archivio vero.

Esempio:

```java
/**
 * @brief UTC16.28 Test RegistroPrenotazioni – inserisciSerie con un conflitto.
 *
 * @par Test items
 * class RegistroPrenotazioni, inserisci, inserisciSerie
 * @par Input
 * - esistente: aula A1, Bianchi, 28/12/2026 11-12
 * - serie di 4 occorrenze settimanali in aula A1 con Rossi, 10-12, dal 14/12/2026
 * @par Oracle
 * SovrapposizioneException con la sola occorrenza del 28/12; il registro contiene solo esistente
 */
```

---

## Documentazione

**Documentazione del codice (Doxygen)**

Tutte le classi sono commentate con tag Doxygen (`@brief`, `@param`, `@return`, `@pre`, `@post`, `@invariant`, `@throws`, `@author`). Con Doxygen installato, dalla cartella del progetto:

```bash
doxygen Doxyfile
```

La documentazione HTML viene generata in `target/doxygen/html/index.html`.

**Documenti di progetto** (cartella [`documenti/`](documenti/))

- Documento di Specifica dei Requisiti, con casi d'uso e matrice di tracciabilità
- Documento di Design, con diagrammi delle classi e di sequenza

---

## Autori

**Gruppo 3** – Ingegneria del Software, Università degli Studi di Salerno

| Componente | Contributo principale |
|---|---|
| **Michele Manganiello** | Aule e docenti nel modello (`Aula`, `Docente`, `RegistroAule`, `RegistroDocenti`) e gerarchia delle eccezioni |
| **Maria Mecca** | Prenotazioni nel modello (`Prenotazione`, `Serie`, `TipoAttivita`, `RegistroPrenotazioni`, `SovrapposizioneException`) e schermate delle prenotazioni |
| **Dario Zinno** | Configurazione di Maven e Doxygen, facade `Dipartimento` e persistenza (`Archivio`, `DatiArchivio`, `ArchivioFile`) |
| **Giuseppe La Verghetta** | Interfaccia grafica (`Navigatore`, schermate di aule, docenti e aule libere, `Messaggi`, `CampoData`), `Ricorrenza` e `VerificaSovrapposizioni` |

L'autore di ogni classe è indicato con il tag `@author` nel suo commento Doxygen.
