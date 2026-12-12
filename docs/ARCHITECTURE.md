# Architettura

App Android single-module, Kotlin e Jetpack Compose. `MainViewModel` espone lo stato Room tramite `StateFlow`; `TherapyRepository` applica transazioni e regole di dominio; DAO Room conserva dati locali.

`AlarmManager` genera promemoria esatti. `BootReceiver` ricostruisce gli allarmi dopo riavvio, cambio ora o fuso. `PdfExporter` crea report locali condivisi tramite `FileProvider`.

La sincronizzazione usa eventi append-only, coda outbox e Google Drive REST v3. `AuthorizationClient` concede token limitati allo scope `drive.file`. WorkManager gestisce retry vincolati alla rete con backoff esponenziale.

I confini principali:

- UI: Compose, permessi e consenso esplicito.
- Dominio: calendari, stati dose, quantita' `BigDecimal`, merge eventi.
- Dati: Room, transazioni e indici univoci.
- Integrazioni: notifiche, PDF, cifratura e Drive.

## Decisioni strutturali

- Locale prima del cloud: Room resta operativo senza rete.
- Eventi append-only: correzioni e audit non cancellano la storia.
- `BigDecimal`: dosi e scorte evitano arrotondamenti binari.
- `AlarmManager`: gli orari esatti hanno diagnostica esplicita dei permessi.
- `drive.file`: accesso ai soli file creati o scelti tramite MiaTerapia.
- Drive REST v3: sostituisce l'SDK Android Drive dismesso.
- Chiave per paziente: condivisione e revoca restano isolate per profilo.

## Inizializzazione e archiviazione

Una nuova installazione parte vuota. In un database esistente, l'inizializzazione conserva profili, farmaci, piani, fasi, dosi, movimenti di scorta ed eventi. Conserva anche i frammenti orfani. Gli identificativi e i metadati storici non permettono di accertarne la provenienza.

All'avvio, `initializeLocalData()` richiama `cleanupArchivedReminders()`. Nella transazione Room il repository seleziona le occorrenze associate a un farmaco archiviato e ne ripulisce i promemoria. L'operazione e' ripetibile e protegge le altre dosi dalle collisioni dei codici precedenti. L'avvio conserva le assegnazioni delle sveglie e i promemoria associati ai farmaci attivi. Possono rimanere vecchi record, allarmi o notifiche privi di riferimenti verificabili.

Archiviazione e conferma continuano a usare transazioni Room. Lo schema resta alla versione 2.
