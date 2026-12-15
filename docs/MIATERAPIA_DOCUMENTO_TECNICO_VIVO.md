# MiaTerapia — Documento tecnico vivo

Versione 0.1.2 · 15 dicembre 2026 · DOC-01 · Per la revisione del referente

## Indice

1. [Identificazione e revisioni](#sec-1)
2. [Finalita', perimetro e destinatari](#sec-2)
3. [Requisiti consolidati](#sec-3)
4. [Architettura applicativa](#sec-4)
5. [Modello dati e persistenza Room](#sec-5)
6. [Profili umani e animali](#sec-6)
7. [Terapie, frequenze e calendario](#sec-7)
8. [Dosi, assunzioni e scorte](#sec-8)
9. [Programmazione temporale e continuita'](#sec-9)
10. [Sveglie e notifiche coordinate](#sec-10)
11. [Stati e transizioni della dose](#sec-11)
12. [Ciclo di vita della terapia](#sec-12)
13. [Oggi, Terapie, Scorte, Registro e Altro](#sec-13)
14. [Report ed esportazioni PDF](#sec-14)
15. [Account, ruoli e sincronizzazione](#sec-15)
16. [Sicurezza, riservatezza e cifratura](#sec-16)
17. [Codex Cloud, GitHub e pipeline](#sec-17)
18. [Strategia di test e collaudo](#sec-18)
19. [Stato delle implementazioni](#sec-19)
20. [Registro delle anomalie e dei rischi](#sec-20)
21. [Roadmap, dipendenze e accettazione](#sec-21)
22. [Decisioni aperte e informazioni mancanti](#sec-22)
23. [Documentazione specialistica e manutenzione](#sec-23)

<a id="sec-1"></a>

## 1. Identificazione e revisioni

| Voce | Riferimento |
|---|---|
| Progetto | MiaTerapia, repository [StitchMl/mia-terapia-android](https://github.com/StitchMl/mia-terapia-android) |
| Documento | DOC-01, versione **0.1.2**, in attesa di approvazione del referente |
| Versione applicativa | Alpha Android `0.1.2`, versionCode 3, minSdk 29, targetSdk 37. [Configurazione Android](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/build.gradle.kts) |
| Audit iniziale del 2 dicembre | [`208b0bc5e84edf8c784278191866f14216e65382`](https://github.com/StitchMl/mia-terapia-android/commit/208b0bc5e84edf8c784278191866f14216e65382), testa storica della PR #1. Le prove dell'audit restano riferite a questo codice. |
| Build storica | [Quality #23](https://github.com/StitchMl/mia-terapia-android/actions/runs/44356130035), artefatto `MiaTerapia-debug`. Installazione sul telefono riferita dal collaudatore. |
| Riallineamento DOC-02 | [`49f87bb7520821838d0f33e75175c9e8f4730248`](https://github.com/StitchMl/mia-terapia-android/commit/49f87bb7520821838d0f33e75175c9e8f4730248) integra `main` nel branch applicativo, prima della revisione legacy. |
| Baseline applicativa del 15 dicembre | `fix/archiviazione-farmaci-allarmi`, [`2cd035b5f3923a7d63973f7131d8af67c3b96d29`](https://github.com/StitchMl/mia-terapia-android/commit/2cd035b5f3923a7d63973f7131d8af67c3b96d29), albero `1d545757dd333340101343280a52797409a1e15d`. DOC-02.LEGACY pubblicato su questo branch. [PR #1](https://github.com/StitchMl/mia-terapia-android/pull/1) aperta in Draft, senza conflitti rilevati alla verifica. |
| Build di collaudo | [Quality #26](https://github.com/StitchMl/mia-terapia-android/actions/runs/48952310032) riuscita. Installazione pulita riferita il 12 dicembre. Perimetro e limiti in §18. |

| Versione documento | Data | Modifica | Stato |
|---|---|---|---|
| 0.1.0 | 2026-12-02 | Prima baseline. Acquisisce audit post-collaudo, requisiti consolidati, anomalie e proposta di roadmap. | Predisposta nel checkout isolato. Pubblicazione subordinata alla revisione. |
| 0.1.1 | 2026-12-02 | Precisati perimetro familiare, consegna Web, firme degli APK, condizioni per l'uso effettivo e manutenzione del documento. Baseline applicativa `208b0bc`. | Versione per revisione finale. Pubblicazione subordinata all'approvazione del referente. |
| 0.1.2 | 2026-12-15 | Consolidati DOC-02, 01-C.DIAG, collaudo del 12 dicembre e verifiche V1–V4 del 15 dicembre. Aggiornati riferimenti, anomalie e roadmap. | Revisione locale. Approvazione e pubblicazione in sospeso. |

Aggiornare il registro al termine di ogni intervento significativo secondo §23. Conservare gli identificativi delle sezioni e delle anomalie. Per chiudere una voce riportare commit correttivo, prova superata e limiti residui.

<a id="sec-2"></a>

## 2. Finalita', perimetro e destinatari

Guida per referente, sviluppatori, collaudatori e successive sessioni Codex Cloud. MiaTerapia e' destinata prevalentemente all'uso privato e familiare e gestisce profili umani e animali. Si privilegiano soluzioni prive di costi ricorrenti. La distribuzione avviene privatamente tramite APK.

L'uso attuale e' esclusivamente sperimentale, con dati terapeutici fittizi. Il passaggio all'utilizzo effettivo richiede i riscontri di §21 e l'approvazione esplicita del referente. All'avvio di un nuovo task leggere §§1, 17, 20–23, verificare gli SHA e acquisire l'autorizzazione specifica prima di intervenire.

**Interpretazione delle evidenze.** Un requisito consolidato esprime il comportamento richiesto. Una decisione documentata identifica una scelta gia' assunta nel progetto. Una proposta richiede approvazione. Nel registro, **codice** indica analisi statica della baseline, **telefono** indica il resoconto del collaudatore, **JVM** e **SQL** identificano le prove distinte per fase in §18. **Storico** indica prove precedenti con il proprio perimetro. Una prova verde di dominio non misura la consegna di Android. Il database del telefono e una traccia temporale correlata non erano disponibili. Le sezioni tecniche descrivono `2cd035b` salvo diversa indicazione. Le evidenze del 12 e 15 dicembre e i risultati diagnostici provengono dal resoconto del referente. Il rapporto separato 01-C.DIAG e gli screenshot V2–V4 non erano allegati alla copia del mandato disponibile per questa revisione.

<a id="sec-3"></a>

## 3. Requisiti consolidati

| Decisione o requisito | Conseguenza verificabile | Stato |
|---|---|---|
| Operativita' locale, identificativi persistenti, eventi append-only e quantita' decimali | La conferma locale aggiorna dose e ledger in una transazione. Una rettifica lascia traccia. | Scelte documentate negli ADR. Attuazione parziale del tracciamento delle rettifiche. |
| Vera sveglia sonora e schermata dedicata | Ogni superficie usa lo stesso ID. Preso, rinvio e silenziamento hanno effetti distinti. | Essenziale, da sviluppare secondo §10. |
| Continuita' per tutto il periodo della terapia | Giorno 15 e giorni successivi coperti anche senza aperture periodiche. | Requisito acquisito. Meccanismo da decidere. |
| Rappresentazione fedele delle indicazioni ricevute | Inserimento esplicito di forma, quantita', unita', calendario e fasi. Nessuna prescrizione dedotta dal nome del prodotto. | Requisito, parzialmente coperto. |
| Limiti concordati | Massimo 30 farmaci attivi per paziente e cinque orari giornalieri per farmaco. | Verifiche attuali su attivazione e lista di orari. Nuove ricorrenze da valutare. |
| Identificazione e controllo delle azioni | Paziente e farmaco riconoscibili in UI, storico e PDF. Conferma esplicita di registrazioni sensibili e rettifiche. | Requisito, lacune in §20. |
| Gestione familiare autorizzata | Per me, Gestore, Entrambi. Invito e concessione verificata per associare un dispositivo personale. | Requisito. Ruoli locali disponibili. |
| Qualita' e riservatezza | Ripristino, accessibilita', protezione del blocco schermo, minimo privilegio, diagnosi redatta, collaudo ripetibile. | Trasversale a tutti gli interventi. |

<a id="sec-4"></a>

## 4. Architettura applicativa

Un modulo Kotlin/Android. Compose in `MainActivity` legge lo `StateFlow` di `MainViewModel`. `TherapyRepository` coordina DAO e servizi locali. Room e' la fonte operativa. `ScheduleEngine` calcola gli appuntamenti, `ReminderEligibility` verifica la corrispondenza con assegnazione, farmaco, piano, fase e istante originario. `ReminderDelivery` separa gli effetti Android e permette di sostituirli nelle prove. PDF, sicurezza e Drive sono componenti distinti. [Architettura](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/docs/ARCHITECTURE.md) · [Repository Kotlin](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/data/TherapyRepository.kt)

Oggi la conferma da UI e quella da notifica seguono percorsi diversi di pulizia. Room, AlarmManager e NotificationManager non condividono una transazione. Un ingresso unico per i comandi e un registro durevole degli effetti da riconciliare sono proposte da valutare con prove di interruzione e retry.

<a id="sec-5"></a>

## 5. Modello dati e persistenza Room

Versione Room **2**, migrazione esplicita 1→2. `PatientEntity` identifica il profilo, `MedicationEntity` appartiene al paziente, `TreatmentPlanEntity` definisce periodo e fuso e `SchedulePhaseEntity` dose, giorni e orari. `DoseOccurrenceEntity` conserva ID, paziente/farmaco, istanti originale ed effettivo, dose, stato e conferma. La fase e' ricostruita tramite ID deterministico e istante originario. `DoseEventEntity` registra eventi, `StockMovementEntity` registra movimenti con indice univoco su `(causeOccurrenceId,type)`. Sono presenti anche richieste di rinnovo, outbox, dispositivi e grant. [Entita'](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/data/Models.kt) · [Database e migrazione](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/data/AppDatabase.kt)

**Evoluzioni candidate.** Origine programmata/al bisogno, riferimento alla revisione, versione dell'attivazione, effetti da riprendere, metadati storici, confezioni e rapporti specifici di conversione. Per ciascuna migrazione servono motivazione, progetto, approvazione e prove su v1/v2 con storico, rinvii, archiviati, rettifiche e demo ambigui. Confrontare ID, stati, istanti, conteggi, saldi per unita' e scatti ripristinabili. Conservare decimali e nomi degli enum persistiti. Un'origine ignota resta ignota. Una TABLET legacy associata a una forma liquida richiede revisione esplicita. Il difetto PDF puo' essere affrontato sullo schema corrente.

**DOC-02.LEGACY.** Al momento dell'audit mancava gia' il popolamento demo su installazione pulita. Allora il classificatore poteva eliminare campioni riconosciuti come inutilizzati. Da `2cd035b`, `initializeLocalData()` richiama solo `cleanupArchivedReminders()`. Identificativi e metadati storici non provano la provenienza dei dati. Si conservano anche campioni completi e record tecnici orfani, insieme a profili, terapie, piani, fasi, dosi, storico, scorte e assegnazioni delle sveglie. Schema Room e migrazione restano invariati.

La pulizia indipendente riguarda i promemoria dei farmaci archiviati (§12). Possono persistere record, allarmi o notifiche senza riferimenti certi. L'analisi statica e le verifiche SQLite isolate supportano la revisione conservativa nel rispettivo perimetro. Resta da confrontare su Android il contenuto prima e dopo un aggiornamento in situ, comprese installazioni con campioni, frammenti orfani, dati modificati e rinvii.

<a id="sec-6"></a>

## 6. Profili umani e animali

Oggi un profilo ha UUID, alias, tipo HUMAN/ANIMAL e stato attivo. L'assegnazione delle sveglie e' una preferenza del dispositivo per ID paziente. Creare un profilo non assegna automaticamente lo smartphone. Distinguere il destinatario della terapia dall'utente che la amministra. Per una persona con telefono personale prevedere invito, accettazione e grant. Animali e persone senza dispositivo possono essere gestiti da un referente autorizzato senza un proprio account. La destinazione delle sveglie va resa esplicita per ogni profilo. [Impostazioni del dispositivo](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/settings/DeviceSettings.kt)

<a id="sec-7"></a>

## 7. Terapie, frequenze e calendario

**Oggi.** La UI raccoglie nome, forma libera, testo “Dosaggio confezione”, dose e lista di orari. Il repository crea una fase giornaliera con inizio odierno, fine aperta e fuso del dispositivo. Il dominio conosce anche giorno della settimana, limiti di data e fuso. [Generazione e limiti](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/domain/TherapyRules.kt)

**Requisito.** Distinguere nome, forma, dosaggio o concentrazione, contenuto per confezione e relativa unita', numero di confezioni, quantita' e unita' per assunzione, giacenza iniziale, inizio/fine, istruzioni e fasi. Esempio sintetico: concentrazione di 10 mg per unita', confezione da 30 unita', mezza unita' per assunzione sono tre dati indipendenti.

**Proposta 03.** Selezionare la forma farmaceutica e presentare campi coerenti con l'unita'. Distinguere il dosaggio dalla concentrazione, il contenuto della confezione dalla dose prescritta e la disponibilita' effettiva da entrambe. Sostituire l'inserimento testuale separato da virgole con selettori multipli, con aggiunta, modifica, rimozione e controllo dei duplicati prima del salvataggio.

| Calendario richiesto | Parametri e casi da risolvere |
|---|---|
| Ogni giorno, una o piu' volte | Orari locali e fuso del piano, massimo cinque orari. |
| Settimanale | Qualunque singolo giorno o piu' giorni liberamente selezionati. |
| Ogni N giorni / ogni N ore | Data locale di partenza per i giorni. Per intervalli trascorsi in ore serve un istante di ancoraggio. Distinguere dagli orari locali fissi durante i cambi DST. |
| Mensile | Giorno del mese, ultimo giorno o ricorrenza ordinale. Anteprima di 29/30/31, mesi corti e bisestili. Concordare il comportamento per una data assente. |
| Durata limitata e cicli | Fasi con decorrenza e fine, pause e riprese esplicite. Segnalare le sovrapposizioni. |
| Al bisogno e mista | Parametri di dose configurati, registrazione solo su scelta esplicita. |

Se un intervallo o una combinazione di fasi supera il limite giornaliero, presentare l'incompatibilita' e chiedere una decisione sulla configurazione. Nessun troncamento o spostamento automatico. I riferimenti [FHIR Timing](https://hl7.org/fhir/R4/datatypes.html#Timing) e [RFC 5545](https://www.rfc-editor.org/rfc/rfc5545.txt) aiutano a descrivere le regole, senza determinare una prescrizione.

<a id="sec-8"></a>

## 8. Dosi, assunzioni e scorte

Il saldo e' la somma dei movimenti per farmaco e unita'. `BigDecimal` e testo decimale preservano le frazioni. Le unita' attuali sono TABLET, CAPSULE, MILLILITER, DROP, DOSE, PUFF, GRAM, MANUAL. Prevedere campi adattivi per compresse/capsule, gocce, liquidi/sciroppi, polveri/bustine, iniezioni/penne, inalatori e creme. Mg, bustine e misure manuali descritte sono estensioni da progettare. Una conversione richiede rapporto documentato per prodotto, unita' di origine e arrivo. Non assumere rapporti generici mg/ml o gocce/ml.

Distinguere scorta non configurata, disponibile, esaurita e negativa da verificare. Una giacenza inattendibile non deve impedire di registrare un'assunzione avvenuta. Per l'al bisogno mostrare il comando solo nella modalita' configurata, riepilogare profilo, quantita', unita', ora e dose programmata correlata, chiedere conferma, impedire il reinvio accidentale e mostrare l'esito. Una rettifica conserva evento, motivo, autore, collegamento all'originale e movimento compensativo.

**Caso riferito sul telefono.** Un tap al bisogno alle 11:38 e la conferma di una dose rinviata alle 11:43 hanno accompagnato un saldo di -2 compresse. Il codice assegna all'al bisogno un UUID nuovo. L'indice permette un TAKE per ciascun ID. La prova SQL ha verificato il vincolo con due ID sintetici. Il contenuto effettivo del database del telefono resta sconosciuto.

**Omonimie e scorte.** Ogni aggiunta crea una nuova anagrafica. Due nomi uguali possono quindi avere saldi distinti per `medicationId` e unita'. Quando l'ID del movimento manca nella mappa dei farmaci attivi, la UI mostra "Farmaco". Il codice conferma questo comportamento in assenza di una corrispondenza. Per identificare la riga osservata in V4 servirebbero l'associazione effettiva e i movimenti corrispondenti.

**Proposta 03.** Per lo stesso profilo consentire la scelta esplicita tra riutilizzare un'anagrafica compatibile e crearne una distinta. Mostrare forma, dosaggio e riferimento univoco nella scelta della scorta. Evitare fusioni per solo nome. Prevedere un rifornimento iniziale facoltativo e distinguere la mancata configurazione dal saldo zero.

<a id="sec-9"></a>

## 9. Programmazione temporale e continuita'

### Percorso dei promemoria verificato sul codice (01-C.DIAG)

1. `MainActivity` trasmette gli orari a `MainViewModel`. In una transazione Room, `TherapyRepository.addMedication()` crea farmaco, piano e fase. `ScheduleEngine.generate()` materializza 14 giorni. Il repository salva ciascuna occorrenza con ID deterministico e istante programmato.
2. Per programmare una dose futura, [ReminderEligibility](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/domain/ReminderEligibility.kt) verifica assegnazione al dispositivo, stato operativo, farmaco attivo, coerenza del profilo, piano, fase e corrispondenza con l'istante originario. Il rinvio conserva l'originale e sposta la scadenza effettiva.
3. [AndroidReminderDelivery](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/notifications/ReminderDelivery.kt) delega ad [AlarmScheduler](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/notifications/AlarmScheduler.kt). Con accesso esatto, `setExactAndAllowWhileIdle(RTC_WAKEUP,...)` usa un `PendingIntent` distinto per dose e azione. Senza accesso, `schedule()` restituisce `false`. Creazione, ripristino e rinvio ignorano il risultato. Una dose puo' quindi restare persistita senza scatto programmato.
4. [DoseAlarmReceiver](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/notifications/DoseAlarmReceiver.kt) legge ID e azione e usa `goAsync()`. In `handleReminder()` il repository rilegge la dose, verifica di nuovo l'eleggibilita' e respinge lo scatto anticipato. Per lo scatto valido aggiorna stato ed evento a `NOTIFIED` prima di invocare `show()` nella stessa transazione.
5. Se manca `POST_NOTIFICATIONS`, `NotificationHelper.show()` puo' terminare senza pubblicare e la transazione puo' concludersi con `NOTIFIED`. Anche quando invoca `notify()`, il codice non rileva se il destinatario ha visto o udito l'avviso. Le azioni della notifica tornano al receiver. Il rinvio tenta una nuova programmazione e nasconde la notifica precedente anche se `schedule()` restituisce `false`.

**Permessi e recupero.** La UI memorizza il permesso notifiche e legge l'accesso esatto in composizione. Manca una rilettura sistematica al rientro dalle impostazioni. La concessione non innesca di per se' il recupero degli allarmi. La modifica dell'assegnazione richiama il ripristino per profilo. [BootReceiver](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/notifications/BootReceiver.kt) lo richiama al riavvio, al cambio dell'ora o del fuso. Dopo la pulizia degli archiviati, `restoreAlarms()` esamina solo righe operative esistenti di farmaci attivi da adesso ai successivi 31 giorni. Le dosi gia' scadute restano fuori. L'avvio della UI esegue la sola pulizia di §5. Nessun percorso genera il giorno 15.

**Limite della diagnosi.** Questi difetti hanno condizioni determinabili dal codice. Il telefono non fornisce una sequenza correlata che mostri dove si sono fermate le due occorrenze del 12 dicembre. La prova manuale V2 chiama direttamente `NotificationHelper.show(context, "test")` e salta persistenza, eleggibilita', AlarmManager e ricezione del broadcast.

### 01-C.TRACE — proposta da validare

**Altro > Diagnostica promemoria.** Traccia locale opt-in di collaudo con chiave di correlazione opaca. Rilevare (1) ora nominale, fuso e istante risolto, (2) momento della programmazione, trigger richiesto ed esito, (3) ingresso nel broadcast prima della coroutine, (4) fine validazione Room ed esito, (5) richiesta di pubblicazione ed esito osservabile, (6) avvio effettivo del player o motivo del mancato avvio. Separare tempo civile e durata monotona nello stesso boot. Confrontare con registrazione di sistema e osservazione fisica di banner e suono. Misurare a caldo/freddo, con/senza apertura, schermo bloccato e idle. L'avvio del player sara' misurabile solo con 02. Il ritardo storico riferito di circa un minuto e alcuni secondi ha causa aperta.

Prevedere l'attivazione esplicita nelle sole build di collaudo. Correlare anche generazione, scrittura, commit o rollback, esito di eleggibilita' e motivo di ogni scarto. Conservare gli errori localmente anche se la transazione applicativa viene annullata. Limitare il costo sul percorso critico e misurarlo con la traccia attiva e disattiva. Prima fase senza modifiche allo schema Room.

Filtrare per intervallo e occorrenze. Si propongono 72 ore e al massimo 2.000 eventi, eliminando i piu' vecchi al raggiungimento del primo limite. Esportazione minimizzata su richiesta, cancellazione separata dai dati applicativi, nessuna telemetria o sincronizzazione Drive. Le soglie proposte di 10 e 20 secondi e l'esito negativo della prova oltre un minuto richiedono validazione del referente. Android non garantisce tali tempi.

### 01-C.CONT — copertura temporale

**Continuita' richiesta.** Valutare finestra mobile, riconciliazione dopo scatto/boot/concessione permesso e lavoro periodico senza rete con margine. WorkManager e la dimensione delle finestre restano alternative da approvare. Separare numero di occorrenze persistite da numero di allarmi OS. Al massimo teorico un solo profilo produce 2.100 slot in 14 giorni. Preservare esiti e rinvii nelle rigenerazioni. Decidere il trattamento degli arretrati dopo spegnimento o arresto forzato.

**DST gia' corretto.** L'ID usa fase, data e ora nominali e fuso. Nel salto primaverile una 02:30 risolta alle 03:30 e una 03:30 esplicita mantengono ID distinti. Nel ritorno autunnale si usa il primo offset. La validazione considera salti a cavallo della mezzanotte. Conservare queste prove nelle future evoluzioni. [Test DST](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/test/java/it/miaterapia/family/ReminderDaylightSavingDiagnosticTest.kt)

<a id="sec-10"></a>

## 10. Sveglie e notifiche coordinate

La matrice seguente e' un **requisito funzionale**. Oggi esistono un canale ad alta importanza, testo generico e azioni di notifica. Nel collaudo storico il telefono ha ricevuto notifiche, consentito il rinvio di 5 minuti e la conferma Preso. Il codice gestisce anche 15 e 30 minuti. Il 12 dicembre il referente non ha ricevuto i due avvisi programmati negli intervalli osservati (§18). Mancano modalita' sonora gestita, durata, schermata dedicata e coordinamento completo. [Notifica attuale](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/notifications/NotificationHelper.kt)

| Evento | Sveglia | Notifica | Dose e scorte |
|---|---|---|---|
| Scatto programmato | Avvia suono, vibrazione e vista ove consentiti | Operativa | Un'attivazione dello stesso ID |
| Preso dalla sveglia | Arresta | Rimuovi | Conferma, un TAKE |
| Preso dalla notifica | Arresta se attiva | Rimuovi | Stessa conferma |
| Rinvio dalla sveglia | Arresta, riprogramma | Informativa con nuovo orario, senza vecchi comandi | Stesso ID, conserva l'originale |
| Rinvio dalla notifica | Arresta, riprogramma | Stesso aggiornamento | Stesso effetto sullo stato |
| Nuovo scatto | Riattiva | Ripristina azioni operative correnti | Nuova attivazione dello stesso ID |
| Silenzia | Arresta suono e vibrazione | Resta operativa | Nessuna conferma |
| Timeout | Arresta alla durata massima | Resta operativa | Nessun TAKE |
| Conferma dall'app | Arresta se attiva, annulla scatto residuo | Rimuovi | Un solo TAKE anche con tap concorrenti |
| Archiviazione / sospensione applicabile | Arresta e annulla | Rimuovi | Invalida solo le dosi interessate |

La schermata dedicata identifica profilo, prodotto, quantita', unita', orario originario e posposto. Prevedere Preso, 5/15/30 minuti e Silenzia. Durante il rinvio mostrare ad esempio “Prossima sveglia posticipata alle ore 12:35”. Suoneria e durata configurabili. Per piu' dosi simultanee ogni interazione conserva il proprio destinatario.

**Soluzioni candidate.** Valutare `setAlarmClock()` per una sveglia visibile richiesta dall'utente, confrontandola con `setExactAndAllowWhileIdle()` e i limiti in Doze. Controllare accesso esatto su API 31+, notifiche su 33+, full-screen intent con permesso dedicato e verifica su 34+. Fallback operativo tramite notifica e apertura manuale quando il sistema limita il full-screen. Rispettare canali, volume, Non disturbare e scelte del dispositivo. Per suono in background valutare FGS di tipo idoneo, audio focus e USAGE_ALARM, inclusi vincoli Android 17 sul target 37. Al boot riprogrammare; validare separatamente il primo sblocco. Un APK privato resta soggetto alle regole OS. [AlarmManager](https://developer.android.com/develop/background-work/services/alarms) · [Full-screen intent](https://source.android.com/docs/core/permissions/fsi-limits) · [Audio in background](https://developer.android.com/about/versions/17/changes/bg-audio)

<a id="sec-11"></a>

## 11. Stati e transizioni della dose

| Origine | Comando o evento | Destinazione / condizione |
|---|---|---|
| PLANNED | Scatto eleggibile e dovuto | NOTIFIED. Attualmente la pubblicazione puo' fallire dopo il cambio stato. |
| NOTIFIED | Rinvio | SNOOZED, nuova scadenza, stesso ID |
| SNOOZED | Nuovo scatto dovuto | NOTIFIED |
| PLANNED / NOTIFIED / SNOOZED | Preso valido | TAKEN con data, evento e movimento unico |
| Stato operativo | Salta / archiviazione | SKIPPED per azione prevista o CANCELLED per dose annullata |
| TAKEN | Rettifica | UNCONFIRMED, evento CORRECTION e movimento REVERSAL |
| NOTIFIED | Silenzia / timeout (requisito) | Resta da gestire. Cambia la presentazione sonora. |

Il modello di dominio e le guardie nei chiamanti/DAO non sono completamente allineati. Ad esempio il DAO accetta NOTIFIED ripetuto e la UI mostra Preso per UNCONFIRMED, che la transazione respinge. L'al bisogno crea e conferma un'occorrenza distinta. Per l'evoluzione, decidere revisione delle rettifiche, conferma anticipata ed esito di comandi obsoleti. Conservare la protezione dai broadcast anticipati e dai record archiviati. [Stati e indice](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/data/Models.kt) · [Transazioni DAO](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/data/Dao.kt)

**Proposta 01-C.FIX.** Separare lo stato della dose dall'esito tecnico del recapito. Distinguere almeno eleggibilita', tentativo di programmazione, rifiuto, broadcast ricevuto e pubblicazione richiesta o omessa. Lasciare ignota la ricezione effettiva in assenza di prova. Il solo stato tecnico non autorizza conferme o movimenti di scorta.

<a id="sec-12"></a>

## 12. Ciclo di vita della terapia

**Presente.** Archiviazione confermata con dialogo. La transazione disattiva farmaco e piani, annulla PLANNED/NOTIFIED/SNOOZED anche arretrate e conserva storico e movimenti. La pulizia Android e' ripetibile, comprende i rinvii e protegge le collisioni legacy. Un identificativo legacy ambiguo puo' restare nel sistema per proteggere altre dosi. [Verbale e invarianti](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/docs/INTERVENTO_01_ARCHIVIAZIONE.md)

**Da progettare.** Menu contestuale con modifica a decorrenza, sospensione temporanea, archiviazione, ripristino e cancellazione definitiva controllata. Per ogni modifica mostrare anteprima delle dosi interessate, comprese quelle gia' avvisate o rinviate. Conservare ID degli appuntamenti invariati e riferimenti per quelli sostituiti. Sospendere deve fermare tutti gli effetti delle sole dosi coinvolte. Ripristinare con decorrenza, limiti e assegnazioni verificate. L'eventuale cancellazione di schede con riferimenti storici richiede una politica esplicita. Nessuna modifica retroattiva di eventi o saldi. Per la riattivazione verificare anche gli effetti gia' annullati. Valutare un azzeramento esplicito dei dati riservato alle build di collaudo, separato dall'eliminazione selettiva.

<a id="sec-13"></a>

## 13. Oggi, Terapie, Scorte, Registro e Altro

| Vista | Baseline | Obiettivo acquisito |
|---|---|---|
| Oggi | Intera lista DAO salvo CANCELLED, ordinata per scadenza. Ora senza data e nessun profilo indicato. | Prossime in testa in ordine di vicinanza, arretrate da verificare ben visibili, concluse oggi espandibili. Filtro profilo, giorno nel fuso scelto, stati e azioni coerenti, originario e rinvio. |
| Terapie | Elenco attivi, inserimento, archiviazione, al bisogno immediato. | Identita' paziente/farmaco, configurazione strutturata e operazioni controllate dei §§7–8,12. |
| Scorte | Totali per farmaco/unita' dai movimenti. | Mostrare anche scorta sconosciuta, esaurita o negativa, con paziente e nome degli archiviati. |
| Registro | Sottoinsieme TAKEN ordinato per scadenza. Rettifica diretta. | Cronologia per giorno dell'evento, piu' recente in testa, filtri per paziente/farmaco/periodo/stato. Mostrare origine, programmato ed effettivo, rettifiche e storico degli archiviati. |
| Altro | Profili, assegnazioni, richieste, export, permessi, Drive e recupero. | Rendere riconoscibili profilo selezionato, copertura allarmi e stato reale dell'autorizzazione. |

**Proposta 04.** Raggruppare Oggi per data, imminenza e stato, lasciando la cronologia nel Registro separato. Per entrambe le viste prevedere sezioni richiudibili e comandi Apri tutti/Chiudi tutti ove utili. Proporre proiezioni separate per anagrafica attiva e consultazione storica, con paginazione del Registro. Verificare anche omonimie, TalkBack e caratteri ingranditi. [Schermate](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/MainActivity.kt)

<a id="sec-14"></a>

## 14. Report ed esportazioni PDF

Il report aderenza usa il mese corrente e due blocchi di giorni, ma l'indicatore percentuale usa l'intero snapshot. Il PDF di rinnovo prende la prima richiesta READY. Una selezione vuota ammette tutti i farmaci attivi nello snapshot e, se manca la richiesta, si ricade sul primo profilo. L'audit ha riprodotto il testo con profili sintetici A/B prima del rendering. Nessuna condivisione reale e' stata verificata. [Generatore](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/reports/PdfExporter.kt#L49)

**Correzione prioritaria 01-A.** Richiesta selezionata esplicitamente, paziente risolto per ID, convalida di ciascuna voce al punto di generazione. Una richiesta di sola nota deve produrre esclusivamente la nota. Gestire piu' richieste, paziente mancante, farmaco estraneo o archiviato con esito esplicito. Per aderenza, far coincidere profilo, periodo e popolazione del calendario con il denominatore approvato. Usare nomi storici e distinguere al bisogno e rettificate. Tutte le modifiche richiedono un task autorizzato.

<a id="sec-15"></a>

## 15. Account, ruoli e sincronizzazione

**Implementato in parte.** Ruoli SELF/CAREGIVER/BOTH salvati localmente. OAuth `drive.file`, client REST, upload cifrato di prova e recupero chiavi. Il modello include device, grant e outbox. Worker di invio con retry e funzione di merge per eventId. Il percorso clinico non alimenta e avvia l'intera sincronizzazione; manca una catena dimostrata di download, validazione e applicazione transazionale. Il ruolo non verifica l'autorizzazione di un account sul paziente. [Worker](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/sync/DriveSyncWorker.kt) · [Protocollo](SYNC_PROTOCOL.md)

**Requisito.** Per me accede ai propri profili autorizzati; Gestore amministra quelli concessi; Entrambi combina le capacita'. L'account autenticato identifica l'attore, il profilo la terapia, il dispositivo l'installazione e il grant le operazioni consentite. L'indirizzo di invito da solo non concede accesso. Prevedere scadenza/accettazione dell'invito, revoca e assegnazione delle sveglie. Rendere distinguibili consenso, accesso alla cartella, chiave, scrittura, rilettura e ultimo esito di sync. Offline concorrente: un effetto contabile per dose a convergenza e conflitto visibile per esiti incompatibili. Scelta dell'autorita' dei grant, distribuzione chiavi e architettura Drive aperte.

<a id="sec-16"></a>

## 16. Sicurezza, riservatezza e cifratura

Backup Android disabilitato e traffico in chiaro escluso. I payload remoti usano AES-256-GCM per profilo, con patientId autenticato. Le chiavi sono protette mediante Android Keystore. Il pacchetto di recupero ha protezione separata. Room conserva dati nel database locale dell'app; la cifratura del payload Drive non dimostra cifratura applicativa del database. [Sicurezza specialistica](SECURITY.md)

Proposta di privacy: anteprima generica sul blocco, contenuto dettagliato su scelta esplicita e identificazione completa dopo sblocco. Applicare la stessa preferenza a notifica, gruppi e Activity sveglia. Valutare autenticazione per Preso e accesso immediato a Silenzia. Diagnostica privata, temporanea, disattivata per default, esportabile solo con scelta esplicita. Usare dati sintetici nei test e nei documenti. Escludere dati personali, identificativi fisici del telefono, credenziali e contenuti terapeutici privati. Una revoca futura richiede una politica anche per le copie gia' ottenute.

**Decisioni DOC-02.** Referente e titolare mantengono pubblico il repository e accettano il rischio residuo delle esposizioni storiche gia' individuate. La cronologia Git resta invariata. L'accettazione riguarda solo il passato. Nei documenti e nelle fixture correnti usare dati sintetici o segnaposto per gli identificativi non necessari. Controllare anche allegati, esportazioni, diff e metadati prima di ogni pubblicazione.

Il verbale `docs/TEST_RESULTS.md` usa segnaposto per dispositivo, seriale e account nelle tre versioni verificate su [main](https://github.com/StitchMl/mia-terapia-android/blob/509a2ae0b441e4d4254cd17775fe50c2aadcada9/docs/TEST_RESULTS.md), [fix/archiviazione-farmaci-allarmi](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/docs/TEST_RESULTS.md) e [ci/apk-debug-artifact](https://github.com/StitchMl/mia-terapia-android/blob/ce01e5577d4e567f903ed405370a7ff85b8fa7bd/docs/TEST_RESULTS.md). La minimizzazione dei file correnti lascia accessibili le revisioni precedenti.

<a id="sec-17"></a>

## 17. Codex Cloud, GitHub e pipeline

La configurazione pubblicata dell'ambiente Cloud definisce gli strumenti disponibili ai task. Il checkout di un task ha una propria HEAD, un indice e file locali. Una modifica in quel checkout richiede una distinta operazione Git per entrare nella storia condivisa. La PR confronta due riferimenti remoti. GitHub Actions esegue il workflow sul riferimento dell'evento e pubblica l'APK come artefatto della run.

| Oggetto verificato | Identita' e significato |
|---|---|
| Checkout principale del task, branch locale `work` | `227ed5e72ad600cfa28813b0fb82b7ae1e0d9562`. Anche il riferimento locale `origin/main` e' rimasto qui. Era la base di main all'audit. Ospita la copia di revisione. |
| Checkout isolato DOC-01 | HEAD detached a `208b0bc5e84edf8c784278191866f14216e65382`. Il riferimento locale del branch applicativo e' ancora quello dell'audit. Qui si aggiorna l'originale DOC-01. |
| `main` remoto | `509a2ae0b441e4d4254cd17775fe50c2aadcada9`. Verbale minimizzato. Non contiene DOC-02.LEGACY. |
| `ci/apk-debug-artifact` remoto | `ce01e5577d4e567f903ed405370a7ff85b8fa7bd`. Verbale minimizzato anche su questo ramo. |
| Branch applicativo remoto e PR #1 | Da `208b0bc` alla minimizzazione, poi `49f87bb` integra `509a2ae`. Il successivo `2cd035b` pubblica la revisione conservativa (§1). |
| Quality #23 | Checkout del merge tecnico `bc88a22a7f1711a90e5fcec1cd5f32872dbfafd7`. Nell'audit, albero del merge e della testa identici: `3da108b33133fcdb58d65cf1228befb4f8b68556`. |
| APK #23 | `MiaTerapia-debug` associato alla run. La provenienza dell'installazione e' riferita dal collaudatore; manca un confronto dei byte installati. |
| Quality #26 | Run 48952310032 associata alla testa `2cd035b`. Job `build-test-lint` riuscito, incluso il caricamento dell'APK debug. Manca il confronto con il binario installato. |

**Identita' Git e minimizzazione.** DOC-02 riporta la configurazione del referente per la riservatezza dell'indirizzo su GitHub Web e la scelta dell'indirizzo noreply per i commit in GitHub Desktop. Le impostazioni personali non sono state ispezionate in questa revisione. In Codex Cloud verificare separatamente le identita' effettive di author e committer. Nei due checkout la configurazione corrente non restituisce automaticamente il noreply GitHub del referente.

Per un commit autorizzato usare l'identita' concordata e l'indirizzo noreply dell'account con opzioni `git -c user.name=... -c user.email=...` limitate al singolo comando. Prima del commit controllare `git var GIT_AUTHOR_IDENT` e `git var GIT_COMMITTER_IDENT` con le stesse opzioni, considerando eventuali variabili d'ambiente prevalenti. Prima del push verificare localmente i metadati effettivi di ogni nuovo commit, ad esempio con `git show -s --format=fuller`, senza riprodurli nei report. Sospendere la pubblicazione in caso di difformita'. Per `49f87bb` e `2cd035b` entrambi i campi pubblicati usano noreply.

**Consegna degli elaborati per la revisione.** Rendere il file disponibile, ove possibile, nel checkout principale monitorato dal task. Un checkout secondario, un repository Git annidato o una directory isolata puo' essere fuori dal diff principale. Verificare che il file risulti consultabile nell'interfaccia Web. Se necessario e autorizzato, predisporre una copia fedele nel checkout principale e verificare che compaia fra le modifiche da revisionare.

Controllare nome, dimensione in byte, numero di righe, codifica e SHA-256 dell'originale e dell'eventuale copia. La verifica interna attesta l'integrita' dei file. L'effettiva acquisizione va confermata dal referente. Per DOC-01 v0.1.0 il referente ha verificato il documento acquisito confrontandone lo SHA-256 con quello dell'originale.

Privilegiare le funzionalita' Web di Codex e gli strumenti gia' disponibili e autorizzati. L'introduzione di Codex CLI, SSH, SCP, SFTP o altri strumenti locali richiede autorizzazione preventiva. La consegna richiede un accesso utilizzabile dal referente. Un percorso interno al workspace, da solo, e' insufficiente.

**Strategia Git proposta per dopo la revisione.** Conservare la versione precedente fuori dai checkout e mantenere una copia di revisione nel checkout principale. Prima di dismettere il checkout isolato salvaguardare il documento locale. Ricontrollare la testa remota di main, la PR #1 e le destinazioni dei link. Previa autorizzazione, creare `docs/documento-tecnico-vivo` da main aggiornata e trasferire solo questo file. Presentare al referente il diff completo prima di commit e PR documentale separata. Dopo l'integrazione, se il branch applicativo e' ancora aperto e richiede allineamento, proporre un merge di main in quel branch senza riscrivere la storia. Confrontare eventuali versioni concorrenti prima di risolvere conflitti e verificare che le correzioni applicative restino intatte.

Il job Quality esegue `testDebugUnitTest`, `jacocoTestReport`, `assembleDebug` e `lintDebug`. In Quality #26 mancano sia una richiesta esplicita di `assembleDebugAndroidTest` sia l'esecuzione dei test strumentali. Il job #23 segnala deprecazione setup-java v4 e runtime Node 20 per checkout/setup-java/setup-gradle v4. L'upload artefatto e' gia' v7.0.2. Manutenzione separata con prova di download dell'APK e ripetizione dei controlli. [Workflow](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/.github/workflows/quality.yml) · [Log Quality #23](https://github.com/StitchMl/mia-terapia-android/actions/runs/44356130035/job/134984595391)

**Firma degli APK e aggiornamento.** Runner GitHub Actions e altri ambienti di compilazione possono usare chiavi debug differenti se ciascuno genera o usa un proprio keystore. Due APK debug possono quindi risultare incompatibili come aggiornamento. Prima di distribuire un aggiornamento destinato a preservare i dati, verificare l'identificativo dell'app, il versionCode e la compatibilita' del firmatario tra APK installato e nuovo APK. Collaudare su un dispositivo di prova l'installazione in aggiornamento e il mantenimento dei dati. La strategia stabile di firma e distribuzione privata degli APK e' una decisione aperta in §22. [Firma Android](https://developer.android.com/studio/publish/app-signing)

**CI-02, proposta da validare.** Firmare in modo stabile le future build di collaudo. Custodire chiave e credenziali con accesso ristretto, senza chiavi private nel repository. Verificare i certificati di almeno due build successive, installare la prima con dati sintetici e aggiornare alla seconda senza disinstallare. Confrontare profili, storico, scorte e assegnazioni prima e dopo. Verificare a parte l'eventuale compatibilita' con l'APK gia' installato.

<a id="sec-18"></a>

## 18. Strategia di test e collaudo

| Provenienza | Risultato acquisito | Perimetro |
|---|---|---|
| Verbale storico di main | 21 test JVM e 5 strumentali riportati, prove di installazione, migrazione e spike OAuth su dispositivo. | Conservare data e versione del verbale. Il verbale del 16 novembre documenta invece un tentativo bloccato all'avvio Gradle. |
| Quality #23 | Job build-test-lint completato, APK debug pubblicato. | Nessuna esecuzione connectedDebugAndroidTest nel workflow. |
| Audit 2 dicembre, `208b0bc` | 57 JVM superati, 0 errori/fallimenti/saltati, offline con Gradle 9.6.0 e JDK 25. Inclusi 6 DST, 9 eleggibilita' e 5 identita'. | Verifiche di dominio e suite JVM. |
| Diagnostica aggiuntiva dell'audit | Query DAO su SQLite desktop con DDL Room. TAKE su ID sintetici A,B,B produce due righe e saldo -2. Generatore Kotlin di rinnovo eseguito fino alle righe da renderizzare su JVM. | Conferma query, indice e contenuto preparato. Nessuna lettura del telefono o prova grafica PDF. |
| Collaudo manuale storico | Consegna promemoria, ritardo osservato, rinvio 5 minuti, conferma dalla notifica, registrazione accidentale al bisogno e saldo negativo. | Nessuna misura della causa del ritardo. Nessun nuovo test Android strumentale nell'audit o in DOC-01. |
| Prima di DOC-02.LEGACY | 57 test JVM superati prima della revisione legacy, come documentato nell'audit. Dismessi i 12 test del classificatore legacy insieme alla logica di riconoscimento e cancellazione. | La nuova invariante e' la conservazione anche dei campioni intatti. Le prove Android di conservazione richiedono esecuzione. |
| DOC-02.LEGACY, `2cd035b` | Cinque verifiche Gradle locali riuscite in Codex Cloud. Suite completa di 45 test JVM superata. Lint con 0 errori e 13 avvisi. | Il conteggio dei metodi di test JVM concorda con il risultato riferito. Gli avvisi restano da valutare. |
| Strumentali DOC-02.LEGACY | 47 test compilati mediante `assembleDebugAndroidTest` in Codex Cloud, **0 eseguiti**. | Il codice contiene 47 test Android. La compilazione non verifica aggiornamento o comportamento sul dispositivo. |
| Quality #26 | Job e caricamento APK riusciti (§17). | Controlli del workflow distinti dalle cinque verifiche locali. Nessuna prova strumentale eseguita. |
| 01-C.DIAG su `2cd035b` | 35 test JVM mirati eseguiti separatamente. Simulazioni supplementari su 604 fusi, 16.912 occorrenze e 50.736 controlli negativi. | Non sommare i 35 ai 45. Le simulazioni riguardano il dominio e non misurano il recapito Android. Il mandato non dettaglia gli esiti per singolo caso. |
| SQLite isolato | Riportate verifiche separate su dati di prova per la conservazione e la diagnosi. | Riscontri sulle operazioni simulate. Mancano il database del dispositivo e una traccia degli eventi reali. |

### Collaudo del 12 dicembre 2026 — Quality #26

| Fase | Riscontro riferito | Limite |
|---|---|---|
| Installazione | Aggiornamento fallito con "App non installata". Dopo disinstallazione, installazione pulita riuscita. | Firme debug incompatibili possibili, causa non accertata. Manca una prova di aggiornamento conservativo. |
| 15:38 | Nessun profilo, terapia, dose, scorta o evento visibile. | Riscontro della UI iniziale. Nessuna ispezione del database. |
| Entro le 15:51 | Creato `PAZIENTE_TEST_01`, modalita' "Entrambi". Alle 15:51 notifiche e sveglie esatte risultavano concesse e il profilo assegnato alle sveglie. Persisteva il mancato aggiornamento della UI al rientro dalle impostazioni Android. | Lo stato rilevato non documenta ogni passaggio della programmazione. |
| 16:00 e 16:10 | Due terapie omonime `FARMACO_TEST_01`. Primo promemoria non ricevuto per almeno dieci minuti. Secondo assente all'orario previsto. | Per il secondo manca un intervallo di osservazione successivo. La vera sveglia sonora e' assente e ancora da implementare. |
| Uso delle viste | Occorrenze future mostrate insieme senza data, difficolta' nell'impostare piu' orari, scorte indipendenti per le due anagrafiche omonime e voce "Farmaco" a zero. | Verificare il collegamento fra movimenti e anagrafiche prima di attribuire la voce a una causa. |

### Verifiche preliminari del 15 dicembre 2026

| Verifica | Evidenza acquisita dal referente | Che cosa resta da verificare |
|---|---|---|
| V1 — Oggi | Nessuna occorrenza visibile come "Notificata". Presenti dosi con stato "Prevista" e una con stato "Non confermata", attribuita dal referente a un precedente errore di inserimento. | Senza date non si identificano con certezza le due dosi del 12 dicembre. La vista non ricostruisce le transizioni passate. |
| V2 — Altro > Invia notifica di prova | Notifica visibile dopo circa un secondo, documentata dal referente con screenshot. Nessuna azione Preso o Rinvio eseguita. | Suono e vibrazione non documentati. Percorso diretto di §9, senza verifica di AlarmManager o del receiver. |
| V3 — Impostazioni Android | Secondo lo screenshot descritto dal referente, notifiche consentite, modalita' silenziosa disattivata, banner, schermata di blocco, squillo e vibrazione abilitati. Categoria "Promemoria terapia" presente. Eccezione a Non disturbare disabilitata. | Stato effettivo di Non disturbare e restrizioni energetiche ignoti. Le impostazioni osservate il 15 non provano lo stato del 12. |
| V4 — Scorte | Lo screenshot descritto dal referente mostra `FARMACO_TEST_01` a 10 compresse e "Farmaco" a 0. La voce generica persiste da giorni. Il referente esclude di aver inserito volontariamente quel nome. | Origine ignota. I saldi visualizzati non provano la correttezza delle decurtazioni. |

**Esito complessivo.** Collaudo funzionale ancora aperto. Non e' accertato il punto di interruzione del recapito del 12 dicembre. Mancano evidenze per attribuirlo ai permessi, ad AlarmManager, alla gestione energetica o a una regressione diretta di DOC-02.LEGACY.

**Prove da organizzare per build.** JVM con orologio iniettabile per ricorrenze, DST, idempotenza e report. Strumentali Room su DB isolati per migrazioni, rollback, rettifiche, azioni concorrenti e recupero dopo interruzione. Verificare le precondizioni e contare test saltati. Su telefoni di prova coprire API 29–30, 31–32, 33, 34+ e target 37, modelli differenti, blocco/sblocco, processo freddo, Doze, DND, volume e uscite audio. Eseguire ogni riga di §10 da tutte le superfici, incluso boot con rinvio, timeout, perdita di permesso, due profili simultanei e attraversamento del giorno 15 senza aprire l'app. Registrare tempi, scostamenti, mancate consegne, versione e configurazione senza identificativi personali. Su due dispositivi verificare inviti, revoca, perdita chiave e conferme offline. Le soglie temporali richiedono approvazione prima delle prove.

<a id="sec-19"></a>

## 19. Stato delle implementazioni

| Disponibilita' alla baseline | Componenti e limite della dichiarazione |
|---|---|
| Implementati | Inizializzazione conservativa, profili locali, creazione di farmaco/piano/fase, generazione iniziale, ID deterministici, controllo di eleggibilita', transazione TAKE, storno, archiviazione con pulizia, notifiche e rinvii, PDF locali, primitive crittografiche. Le anomalie di §20 precisano i limiti dei percorsi effettivi. |
| Parziali | Ripristino allarmi da boot e assegnazione su sole righe esistenti, persistenza del rinvio, permessi, scorte e unita', schermate storiche, al bisogno, Drive e outbox. |
| Richiesti da sviluppare | Sveglia sonora coordinata, continuita' oltre la finestra, configurazione completa delle terapie, modifica/sospensione/ripristino controllati, inviti e applicazione dei grant. |
| Ipotesi tecniche | WorkManager per estensione, numero di allarmi OS, setAlarmClock per la modalita' sonora, FGS, token di attivazione, registro effetti, nuove migrazioni. |

DOC-02 e' operativamente concluso per minimizzazione, implementazione, pubblicazione e revisione statica sul branch applicativo. Restano aperti il collaudo Android, la verifica dell'aggiornamento conservativo e l'integrazione in `main`. L'analisi 01-C.DIAG e' conclusa. Le verifiche V1–V4 integrano la diagnosi con i limiti di §18.

<a id="sec-20"></a>

## 20. Registro delle anomalie e dei rischi

AN-001–AN-027 provengono dall'audit su alpha 0.1.2 a `208b0bc`. Il registro aggiorna i riferimenti a `2cd035b` e distingue i riscontri storici dalle verifiche del 12 e 15 dicembre (§18). AN-028–AN-031 e le rispettive classificazioni sono proposte per la revisione del referente. La gravita' esprime l'impatto funzionale. La priorita' esprime l'urgenza della correzione (P0 massima, P1 alta, P2 pianificabile). Il blocco riguarda l'idoneita' all'uso nel perimetro indicato e va validato dal referente. Lo stato della verifica indica quali evidenze sono disponibili. La risoluzione richiede una correzione e la relativa prova di accettazione.

AN-004 resta critica e P0 anche se la sequenza proposta in §21 anticipa firma e diagnostica. Per l'uso effettivo restano essenziali continuita' oltre il giorno 14, affidabilita' temporale, sveglia sonora, integrita' delle conferme e delle rettifiche, riservatezza fra profili e corretta gestione di quantita' e unita'.

I riferimenti citano righe di `2cd035b` in `app/src/main/java/it/miaterapia/family/`: R = [TherapyRepository](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/data/TherapyRepository.kt), D = [Dao](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/data/Dao.kt), M = [Models](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/data/Models.kt), T = [TherapyRules](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/domain/TherapyRules.kt), U = [MainActivity](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/MainActivity.kt), V = [MainViewModel](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/MainViewModel.kt), DS = [DeviceSettings](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/settings/DeviceSettings.kt), P = [PdfExporter](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/reports/PdfExporter.kt), A = [AlarmScheduler](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/notifications/AlarmScheduler.kt), B = [DoseAlarmReceiver](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/notifications/DoseAlarmReceiver.kt), I = [ReminderIdentity](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/notifications/ReminderIdentity.kt), N = [NotificationHelper](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/notifications/NotificationHelper.kt), W = [DriveSyncWorker](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/sync/DriveSyncWorker.kt), S = [SyncProtocol](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/main/java/it/miaterapia/family/sync/SyncProtocol.kt).

| ID e impatto funzionale | Evidenza e riferimento | Stato della verifica | Risoluzione | Gravita' | Priorita' | Bloccante per | Intervento | Accettazione | Test necessario |
|---|---|---|---|---|---|---|---|---|---|
| **AN-001** Oltre il giorno 14 cessano le occorrenze | Codice R:58–65,97–107 e T:49–76. Ripristino su righe esistenti (§9) | Riscontro nel codice | Aperta | Alta | P1 | Locale e multidispositivo | 01-C.CONT | Occorrenze univoche e scatti ai giorni 15 e 30 | Calendario simulato e telefono senza aperture, incluso boot |
| **AN-002** Ritardi e mancato recapito dei promemoria | Ritardo storico ricorrente di circa un minuto e alcuni secondi. Il 12/12 primo avviso assente per almeno 10 minuti, secondo assente alle 16:10. A:13–17, B:12–21 | Telefono, V1–V3 e diagnosi. Causa aperta | Aperta | Alta | P1 | Locale e multidispositivo, fino alla verifica di affidabilita' | 01-C.TRACE, 01-C.FIX | Scarto localizzato con tempi correlati e soglia concordata. Verificare il recapito per entrambe le dosi | Ripetizioni a freddo/caldo, idle e con/senza apertura. Ripetere con e senza traccia, confrontare con V2 |
| **AN-003** Manca suoneria gestita e schermata sveglia; avviso generico | Telefono e codice N:18–35, manifest:3–36. Il 12/12 manca la sveglia. V2 mostra il solo avviso di prova | Funzione assente nel codice. V3 indica impostazioni audio, senza prova sonora | Aperta | Alta | P1 | Locale e multidispositivo | 02 | Suono, vibrazione, dettagli consentiti e fallback della matrice | Blocco/sblocco, audio focus, timeout, DND, OEM |
| **AN-004** Rinnovo di A include farmaci di B con sola nota; senza READY usa primo paziente | JVM prima del rendering, P:49–65, U:202–207 | Riprodotto su JVM prima del rendering | Aperta | Critica | P0 | Locale e multidispositivo, con esportazione attiva | 01-A | Solo richiesta e voci autorizzate per il paziente; esito esplicito senza richiesta | A/B omonimi, piu' READY, sola nota, assente, archiviato, PDF Android |
| **AN-005** Un tap al bisogno crea e conferma una nuova dose senza riepilogo | Telefono e codice U:98, R:150–161. SQL sul vincolo M:39 | Osservato sul telefono. Codice e vincolo SQL verificati | Aperta | Alta | P1 | Locale e multidispositivo | 01-B/03 | Comando configurato, esplicito e idempotente per singola intenzione | Ripetere 11:38/11:43, annulla, doppio tap e due registrazioni intenzionali |
| **AN-006** Vecchia azione puo' valere dopo rinvio; doppio scatto puo' ripetere NOTIFIED | Codice I:4–19, R:109–148, D:84–99. Frequenza reale ignota | Riscontro nel codice. Frequenza reale ignota | Aperta | Alta | P1 | Locale e multidispositivo | 01-B/02 | Rigettare vecchia attivazione e duplicato senza nuovi eventi | Interleaving di scatto, Preso, rinvio e archiviazione |
| **AN-007** Dopo rinvio scompare la notifica; da Oggi resta quella pubblicata; apertura generica | Codice R:136–143, V:27, N:38–50, U:51–70 | Riscontro nel codice | Aperta | Alta | P1 | Locale e multidispositivo, per il coordinamento | 01-B/02 | Notifica informativa fino al nuovo scatto, pulizia e apertura della dose giusta | Confrontare tag, URI e superfici dopo ciascuna azione |
| **AN-008** Permesso esatto obsoleto al rientro e mancato ripristino alla concessione | UI obsoleta ancora il 12/12. U:125–128,164–165, V:24–26,37–41, manifest:31–36 | Codice e telefono. V3 non verifica il recupero automatico | Aperta | Alta | P1 | Da valutare nel collaudo dei permessi | 01-C.FIX | UI riletta al ritorno e allarmi validi ripristinati | Concessione/revoca senza riaprire manualmente la vista. Controllare anche le dosi create prima della concessione |
| **AN-009** Esito `schedule()` ignorato. NOTIFIED registrabile senza pubblicazione | A:13–17, R:64,104,118–119,142–143, N:22–35. Notifica nascosta dopo il rinvio anche con esito negativo | Percorsi deterministici in §9. Nessuna prova del nesso con il 12/12 | Aperta | Alta | P1 | Locale e multidispositivo | 01-C.TRACE, 01-C.FIX e 02 | Distinguere dose dovuta, richiesta accettata, scarto e mancata pubblicazione | Permesso esatto negato, notifiche/canale spenti, revoca durante rinvio. Simulare `false` e uscita anticipata di `show()` |
| **AN-010** Oggi include passato e intera finestra futura, mancano data e paziente | SQL storico e codice D:13–19, R:21–27, U:76–91. Finestra indistinta il 12/12 e V1 | Confermato da query, codice e telefono | Aperta | Alta | P1 | Da valutare per l'identificazione della dose | 04 | Prossime ordinate, arretrate accessibili e concluse del giorno. Data e profilo sempre identificabili | Mezzanotte, fuso, arretrati e profili distinti |
| **AN-011** Preso su dosi future o su stati che il DAO respinge, anche dopo rettifica | Codice U:87, D:65–69, M:11–12 | Riscontro nel codice | Aperta | Alta | P1 | Locale e multidispositivo | 01-B/04 | Azione ed esito coerenti, anticipo esplicito secondo politica approvata | Provare ogni stato e futuro remoto da Oggi |
| **AN-012** Rettifica diretta senza conferma, evento sorgente non collegato e riga scompare | Codice U:119, D:101–115, M:74–83 | Riscontro nel codice | Aperta | Alta | P1 | Locale e multidispositivo | 01-B/04 | Una rettifica confermata e collegata, saldo corretto e storia visibile | Annullamento, doppio tap, rettifica e revisione successiva |
| **AN-013** TABLET imposto in terapia, al bisogno e rifornimento; forma e confezione ambigue | U:98,220–229, M:13,23–24. V4 visualizza compresse | Vincolo nel codice. V4 non convalida le unita' per altre forme | Aperta | Alta | P1 | Locale e multidispositivo | 03 | Unita' pertinente e campi distinti in tutti i percorsi. Separare dose, contenuto, concentrazione e disponibilita' | Liquido, penna, bustina, dose frazionaria e dato legacy ambiguo |
| **AN-014** Scorta assente senza movimenti e negativo privo di contesto | U:111–116, R:68–72. Saldo storico negativo, il 12/12 voce a zero, V4 mostra 10 e 0 compresse | UI riferita. Movimenti e decurtazione da verificare | Aperta | Media | P2 | Da valutare nel perimetro scorte | 03/04 | Quattro stati distinguibili, assunzione effettiva sempre registrabile | Nessun movimento, zero, positivo e negativo. Confrontare ogni movimento con dose, ID e unita' |
| **AN-015** Anagrafica solo attiva rende anonime dosi, scorte e report archiviati | SQL storico, D:13–17, U:77–86,111–115, P:34–38. "Farmaco" a zero il 12/12 e in V4 | Ripiego su nome generico confermato nel codice. Origine della riga aperta | Aperta | Alta | P1 | Da valutare per l'attribuzione dei dati storici | 04 | Nome e profilo storici recuperabili, archivio segnalato | Confermare, archiviare e rileggere UI/PDF. Distinguere ID archiviato, mancante e nome esplicito |
| **AN-016** Registro privo di identita', origine, eventi e ordine effettivo inverso | SQL per ordine; codice U:119, D:15, M:26–37 | Ordine verificato con SQL. Altri limiti riscontrati nel codice | Aperta | Alta | P1 | Da valutare per l'integrita' del registro | 04/03 | Eventi per giorno, filtri e origine attendibile o ignota | Conferme fuori ordine, al bisogno e rettificate |
| **AN-017** Percentuale aderenza fuori periodo, nomi/riferimenti incompleti | Codice P:25–45 | Riscontro nel codice | Aperta | Alta | P1 | Da valutare nel perimetro dei report attivi | 04 | Calendario e percentuale sullo stesso profilo/periodo, regola esplicita | Due mesi, due pazienti, archiviato e rettifica |
| **AN-018** Disassegnazione puo' lasciare notifica scaduta; ruolo locale non applica grant | Codice V:36–41, R:97–107, DS:8–19 | Riscontro nel codice | Aperta | Alta | P1 | Multidispositivo per i grant. Verificare anche la disassegnazione locale | 01-C.FIX/05 | Pulizia delle presentazioni e verifica autorizzazione per operazione | Disassegnare dopo scatto e cambiare ruolo con due profili |
| **AN-019** Drive prova il primo profilo e conserva stato volatile | Codice U:128–149,175–177,184–195; spike storico | Riscontro nel codice e spike storico | Aperta | Media | P2 | Da valutare nel perimetro Drive | 05 | Diagnosi riferita a profilo e account selezionati con esito verificabile | Consenso annullato, revoca, rientro in UI, due profili |
| **AN-020** Outbox e merge incompleti; UPLOADING interrotto puo' restare escluso dal retry | Codice W:27–54, D:43–44, S:18–30, D:80. Autore locale generico | Riscontro nel codice | Aperta | Alta | P1 | Multidispositivo | 05 | Outbox recuperabile, conflitti visibili, un TAKE per dose a convergenza | Interrompere prima/dopo upload, due TAKE offline con eventId diversi |
| **AN-021** Differenza tra stati del dominio e guardie del DAO | Codice T:103–115, D:84–99 | Riscontro nel codice | Aperta | Media | P2 | Da valutare nel collaudo dell'integrita' delle azioni | 01-B | Stessa tabella di transizione in tutti gli ingressi | Test di ogni coppia stato/comando, incluse ripetizioni |
| **AN-022** Lista globale composta in un unico elemento lazy; rischio di lentezza | U:73–92, R:21–27. Lista estesa osservata il 12/12 e in V1 | Struttura verificata. Nessuna misura di lentezza sul telefono | Aperta | Media | P2 | Da valutare con storico esteso | 04 | Costo della vista proporzionato alle righe visualizzate | Storico sintetico esteso, tempi di composizione e memoria. Confrontare gruppi chiusi e aperti |
| **AN-023** Test transazionale strumentale usa il DB applicativo | [DoseTransactionTest](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/app/src/androidTest/java/it/miaterapia/family/DoseTransactionTest.kt#L19):19–32 puo' lasciare dati di prova. La prova legacy a riga 38 usa Room in memoria | Rischio di collaudo riscontrato nel codice | Aperta | Media | P2 | Nessun blocco operativo individuato | 06 | Suite ripetibile su dati isolati | Due esecuzioni su installazione di prova e confronto dati |
| **AN-024** Avvisi Actions deprecate e opzioni AGP/Kotlin; export schema Room senza destinazione | Log Quality #23, build JVM audit, AppDatabase.kt:11–14 | Avvisi verificati nei log di build | Aperta | Media | P2 | Nessun blocco operativo individuato nella baseline | CI/03 | Job supportato e schema verificabile prima di migrare | Confrontare log, APK, report, schema esportato e fixture migrazione |
| **AN-025** Ripristino limitato a dosi future; dopo boot le dosi scadute richiedono gestione esplicita | Codice D:19, R:97–107. Boot e cambi ora/fuso non includono arretrati | Riscontro nel codice. Impatto su telefono da provare | Aperta | Alta | P1 | Da valutare nel collaudo della continuita' | 01-C.FIX, 01-C.CONT | Arretrati visibili senza raffiche o conferme automatiche | Spegnimento oltre scadenza, rinvio scaduto, primo sblocco |
| **AN-026** Effetti Android e Room non atomici; possibili residui legacy ambigui | Codice R:29–35,74–107, I:11–19. Pulizia limitata agli archiviati, collisioni protette | Rischio residuo documentato dal codice | Aperta | Media | P2 | Da valutare nelle prove di recupero | 01-B/02 | Retry conserva altre dosi e recupera effetti pendenti | Interruzione tra commit e pulizia; collisioni e azioni residue |
| **AN-027** Azioni di notifica eccedono i tre pulsanti visibili; opzioni non sempre raggiungibili | Codice N:24–33; resa dipendente dal dispositivo | Riscontro nel codice. Resa su dispositivo da provare | Aperta | Media | P2 | Da valutare nel collaudo delle notifiche | 02 | Tutte le azioni previste raggiungibili anche con spazio limitato | Notifica compatta/espansa, lockscreen, dimensioni testo maggiorate |
| **AN-028** Omonimi con scorte indipendenti difficili da distinguere | Il 12/12 due anagrafiche omonime. R:44–56, U:111–116,227–229 | Telefono e codice. Nessuna prova di saldo errato | Aperta | Alta | P1 | Da valutare per attribuzione della scorta | 03 | Scelta esplicita di riuso o creazione, movimenti sul solo ID scelto | Due omonimi nello stesso profilo e in profili diversi, rifornimento e TAKE distinti |
| **AN-029** Configurazione di piu' orari poco intuitiva | Il 12/12 difficolta' con campo unico e virgole. U:220–224, R:48 | Usabilita' riferita, parsing verificato | Aperta | Media | P2 | Da valutare per inserimento di terapie con piu' orari | 03 | Creare e modificare da uno a cinque orari distinti con riepilogo verificabile | Provare due orari nella stessa terapia, duplicati e sesto orario |
| **AN-030** Mancano modifica ed eliminazione controllata dei dati di terapia | U:95–108, V:27–35, R:74–79. Disponibile archiviazione | Lacuna funzionale da codice | Aperta | Alta | P1 | Da valutare per correzioni e storico | 03 | Anteprima, conferma e vincoli sui riferimenti, storico e saldo preservati | Modifica, sospensione, riattivazione, cancellazione ammessa o rifiutata con dosi pendenti e confermate |
| **AN-031** Aggiornamento APK non riuscito | Il 12/12 "App non installata". Installazione pulita riuscita (§18) | Telefono. Incompatibilita' delle firme da accertare | Aperta | Alta | P1 | Aggiornamento conservativo e passaggio all'uso effettivo | CI-02 | Due build successive con firma verificata e dati conservati | Confrontare certificati e versionCode, aggiornare senza disinstallare, confrontare i dati |

**Criterio di distinzione.** AN-002 raccoglie ritardo e mancato recapito come esiti osservati, senza ipotizzare una causa comune. AN-009 riguarda i difetti tecnici accertati. AN-014 distingue i saldi e AN-015 l'identificazione storica. AN-028 riguarda la scelta fra anagrafiche omonime. AN-029 riguarda la configurazione degli orari, distinta dalle unita' di AN-013. AN-030 riguarda il ciclo di vita della terapia, distinto dalla rettifica di una dose (AN-012). AN-031 riguarda l'aggiornamento sul telefono, separato dagli avvisi di build AN-024.

<a id="sec-21"></a>

## 21. Roadmap, dipendenze e accettazione

Sequenza operativa proposta al referente. Le prime quattro righe registrano le attivita' gia' svolte o in revisione. Da CI-02 in poi ogni intervento richiede autorizzazione separata. L'ordine non cambia la gravita' delle anomalie. La criticita' multiprofilo dei PDF richiede una correzione prioritaria indipendente dalla diagnosi degli allarmi. Il collaudo accompagna ogni incremento. Per una variazione di sequenza presentare al referente motivazione, dipendenze, rischio e prova di accettazione.

| Intervento e stato | Dipendenze e perimetro | Criterio di accettazione |
|---|---|---|
| DOC-02 — pubblicato sul branch applicativo | Minimizzazione e revisione legacy concluse nel perimetro di §19. | Restano prove Android su dati preesistenti, aggiornamento conservativo e integrazione in main. |
| 01-C.DIAG — concluso | Analisi in sola lettura dei percorsi di §9 e verifiche mirate di §18. | Difetti deterministici distinti dalla causa aperta dei mancati avvisi. |
| V1–V4 — acquisite | Riscontri preliminari del 15 dicembre (§18). | Evidenza parziale. Mancano cronologia correlata e riconciliazione delle scorte. |
| DOC-01 — in revisione | Audit e baseline verificati. Documento vivo aggiornato nel checkout isolato e copia fedele per revisione nel checkout principale. | Referente acquisisce e rivede il documento, le evidenze, il registro e la roadmap prima della pubblicazione. |
| CI-02 | Definire firma stabile e custodia per le build di collaudo (§17). | Due build successive con aggiornamento conservativo verificato. Trattare separatamente l'APK esistente. |
| 01-C.TRACE | Diagnostica locale di §9, attivazione esplicita, senza modifica Room. | Ricostruire il percorso di una dose, inclusi scarto e rollback. Verificare limiti, cancellazione, minimizzazione e costo. |
| 01-A | Dopo revisione DOC-01 e autorizzazione. Isolare i PDF di rinnovo, senza dipendenze da nuove frequenze o migrazioni. | Nessun farmaco estraneo con richiesta solo nota, omonimie, richieste multiple o ID incoerenti. Anteprima e PDF coerenti. |
| 01-C.FIX | Usare i riscontri di DIAG e TRACE per correggere gestione degli esiti, permessi, ripristino e pubblicazione. | Concessione e revoca osservabili, recupero verificato, rifiuti distinti dagli avvisi pubblicati e scarti misurati. |
| 01-C.CONT | Preservare ID ed eleggibilita' con rinnovo autonomo e politica degli arretrati concordata. | Giorni 15 e 30 coperti senza aprire l'app, anche con riavvio, senza duplicati. |
| 01-B | Protezioni PR #1. Comandi per dose, difesa da tap accidentali/obsoleti e rettifica controllata. Coordinare l'origine al bisogno con 03. | Un TAKE per dose, correzione auditabile, pulizia coerente, nessun effetto di vecchie azioni. |
| 02 | Vera sveglia sonora coordinata con le notifiche. Richiede semantica dei comandi 01-B e ripristino 01-C.FIX. | Matrice §10 verificata su telefono, comprese simultaneita', privacy, timeout e fallback. |
| 03 | Concordare prima con 01-B e 01-C i contratti di identita', origine e revisione. Evolvere terapie, frequenze, anagrafiche, scorte e migrazioni approvate. | Unita' coerenti, anteprima calendario, limiti rispettati, storico e saldo conservati. |
| 04 | Query e miglioramenti di lettura possono essere progettati su v2. Nuove origini e cicli dipendono da 03. | Oggi, Registro e report identificano la dose, concordano su periodo/profilo e mostrano arretrati e rettifiche. |
| 05 | Gestione familiare, profili e sincronizzazione. Richiede identita' ed eventi stabili, politiche di grant e conflitto approvate. | Due dispositivi, invito e revoca, recupero chiave e conferme offline superano prove end-to-end. |
| 06 | Stabilizzazione complessiva. Integra le evidenze di ciascun intervento. | Regressioni su installazione/aggiornamento, OEM, DST, accessibilita', audio, export e sync con verbale per build. |

**Manutenzione CI trasversale.** Trattare separatamente gli avvisi Actions di AN-024, conservando i controlli e verificando APK e report.

### Passaggio all'utilizzo effettivo

**Primo utilizzo locale.** Il referente approva esplicitamente l'avvio dopo aver verificato tutte le condizioni seguenti nel perimetro locale concordato.

- Nessuna anomalia bloccante aperta. Limiti residui documentati e valutati, con evidenze riferite alla build destinata all'uso.
- Continuita' della programmazione verificata oltre il giorno 14 e dopo riavvio. Affidabilita' temporale documentata rispetto a soglie concordate.
- Sveglia sonora e notifiche coordinate collaudate su dispositivi reali, compresi rinvio, ripristino e condizioni di permesso previste.
- Terapie, quantita' e unita' rappresentate correttamente. Conferme, rinvii e rettifiche preservano l'integrita' di dosi, storico e scorte.
- Nessuna commistione non autorizzata dei dati fra profili in UI, notifiche, report ed esportazioni attivi.
- Firma e aggiornamento APK verificati in una prova che conservi i dati dell'applicazione.

**Utilizzo multidispositivo.** Richiede anche gestione autorizzata di inviti, associazioni e revoche, isolamento e cifratura per profilo, recupero delle chiavi e sincronizzazione collaudata end-to-end con almeno due account e due dispositivi di prova. Verificare conferme concorrenti, retry offline, conflitti, un solo effetto contabile per dose a convergenza e assenza di accessi fra profili privi di grant. Documentare i limiti residui e ottenere l'approvazione del referente per questo perimetro. La sincronizzazione della baseline e' parziale (§15).

<a id="sec-22"></a>

## 22. Decisioni aperte e informazioni mancanti

| Decisione aperta | Rischio da risolvere | Evidenza richiesta al referente o al collaudo |
|---|---|---|
| Puntualita' e 01-C.TRACE | Ritardi e mancato recapito senza causa accertata. Soglie e limiti di conservazione proposti in §9. | Validare punti di misura, criteri per 10 e 20 secondi e oltre un minuto, costo e contenuto dell'esportazione. |
| Strategia per orizzonte e scatti | Finestre, periodicita', aggregazione simultanei e arretrati incidono su affidabilita' e consumo. | Confronto tecnico sul carico massimo, retry, riavvio e assenza di rete/UI. |
| Presentazione della sveglia | API AlarmClock, servizio/audio, durata, default lockscreen, sblocco per Preso e rinvio personalizzato. | Prova comparativa su versioni OEM e scelta esplicita di privacy/usabilita'. |
| Comandi, rettifiche e modifica | Revisione dell'attivazione, effetti durevoli, conferme anticipate, destino delle dosi attive e possibile nuova decisione dopo REVERSAL. | Matrici stato/comando e test di concorrenza con criterio contabile approvato. |
| Calendario, unita' e storico | Giorni mensili mancanti, fuso in viaggio, limite giornaliero con intervalli, migrazione di unita' o origine ambigue. | Anteprima validata e fixture storiche; nessuna correzione implicita. |
| Anagrafiche e scorte | Riuso, omonimie, saldo iniziale facoltativo e origine della voce generica in V4. | Validare selezione per ID e confrontare anagrafiche, movimenti e saldi su dati sintetici. |
| Report | Scelta della richiesta, casi archiviati, denominatore aderenza, visibilita' multiprofilo. | Esempi sintetici approvati, PDF finale verificato. |
| Famiglia e Drive | Autorita' di identita', inviti, revoca, rotazione, device perso e concorrenza offline. | Verifica autorizzazioni e recupero su due account e due dispositivi di prova. |
| Firma e distribuzione privata degli APK | Scelta della chiave stabile, custodia, accesso dai runner, eventuale transizione dalle firme debug e preservazione dei dati. | Identita' del firmatario documentata e aggiornamento di un'installazione esistente verificato su dispositivo di prova. |
| Operativita' | Mancano DB e timeline del telefono, hash del binario installato e prove complete della matrice Android sulla baseline. | Acquisire solo dati di prova minimizzati. Registrare esiti per SHA, build, livello/API e condizioni. |

**Disallineamenti da conservare come storia.** Gli ADR e la sicurezza radice descrivono Drive disattivato nel prototipo; il verbale successivo documenta lo spike cifrato. Il protocollo descrive flussi che non risultano collegati interamente ai comandi clinici. Il modello descrive correzioni collegate, mentre reverseDose non imposta supersedesEventId. I verbali di novembre documentano checkout e attrezzature diversi da Quality #23 e dal successivo audit. Il piano T01–T25 elenca anche risultati attesi. README indica JDK 25; il job #23 configura Java 17 e l'audit ha usato JDK 25. Manca una matrice degli ambienti ufficialmente supportati. Le discrepanze vanno riconciliate senza cancellare date e contesto originari.

**Aggiornamenti specialistici separati.** Nel branch applicativo README e architettura specialistica descrivono l'avvio conservativo. La diagnostica dei permessi e il recupero descritti in architettura vanno precisati alla luce di §9. Il rilascio specialistico indica ancora DOC-02.LEGACY "in revisione" e la nota al verbale di archiviazione parla di revisione locale. Distinguere pubblicazione sul branch, PR aperta e collaudo residuo. Mantenere datate le descrizioni del classificatore dismesso. Il verbale test minimizzato resta storico e non certifica Quality #26 o le prove del 12 e 15 dicembre.

<a id="sec-23"></a>

## 23. Documentazione specialistica e manutenzione

I permalink di codice e dei documenti specifici del branch applicativo fissano `2cd035b`. I collegamenti relativi rimasti identificano file comuni a tale revisione e a `main` (`509a2ae`). Per una nuova baseline ricontrollare sia il file sia le righe citate.

| Documento di riferimento | Uso e aggiornamento successivo proposto |
|---|---|
| [README](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/README.md) | Punto di ingresso. Collegare il documento vivo e distinguere stato alpha, build e limiti. |
| [Decisioni radice](../DECISIONS.md) | Conservare ADR storici, aggiungere stato e collegamenti alle eventuali decisioni sostitutive. |
| [Architettura radice](../ARCHITECTURE.md) e [architettura specialistica](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/docs/ARCHITECTURE.md) | Conservare il flusso storico. Allineare implementazione, proposte e contratti dopo approvazione. |
| [Modello dati](DATA_MODEL.md) | Precisare relazioni effettive, origine ignota, rettifiche, versioni e piano di migrazione. |
| [Intervento 01 archiviazione](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/docs/INTERVENTO_01_ARCHIVIAZIONE.md) | Conservare come verbale storico di integrazione. Collegare le successive evidenze senza sovrascriverne le conclusioni datate. |
| [Protocollo sync](SYNC_PROTOCOL.md) | Distinguere protocollo previsto, worker e flusso effettivamente integrato; documentare grant e convergenza approvati. |
| [Sicurezza radice](../SECURITY.md) e [sicurezza specialistica](SECURITY.md) | Datare lo stato del prototipo, chiarire privacy del blocco, chiavi, revoca e diagnostica. |
| [Piano test radice](../TEST_PLAN.md) e [piano T01–T25](TEST_PLAN.md) | Collegare requisiti, AN, casi di regressione e matrice Android, distinguendo test pianificati ed eseguiti. |
| [Risultati test](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/docs/TEST_RESULTS.md) | Verbale minimizzato nei tre branch (§16). Aggiungere separatamente prove per SHA e livello, mantenendo i segnaposto. |
| [Rilascio radice](../RELEASE.md) e [rilascio specialistico](https://github.com/StitchMl/mia-terapia-android/blob/2cd035b5f3923a7d63973f7131d8af67c3b96d29/docs/RELEASE.md) | Esplicitare procedura APK, attribuzione run/SHA, firma e collaudi ancora necessari. |

**Manutenzione del documento vivo.** Al termine di ogni intervento significativo aggiornare DOC-01 e il registro delle revisioni. Registrare versione, data, commit di riferimento, anomalie interessate, decisioni assunte, funzionalita' implementate, test realmente eseguiti con esito, limiti residui e stato della roadmap. Preservare gli identificativi esistenti e usare le evidenze di test per aggiornare lo stato delle anomalie.

Aggiornare i documenti specialistici quando necessario, nel perimetro autorizzato, preservando date, contesto e conclusioni dei verbali storici. Nei testi tecnici usare vocali con apostrofo semplice secondo la convenzione di progetto. Nelle stringhe UI mantenere l'ortografia italiana. Per il codice futuro usare nomi significativi e commenti proporzionati che spieghino le invarianti.
