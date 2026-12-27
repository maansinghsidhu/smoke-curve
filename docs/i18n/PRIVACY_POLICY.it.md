# Informativa sulla Privacy — SmokeCurve

**Data di Efficacia:** 27 dicembre 2026  
**Editore:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contatto Supporto:** maanindersinghsidhu@gmail.com  
**URL Informativa Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#smoke-curve

## 1. Architettura Core Local-First
SmokeCurve opera offline per impostazione predefinita. I tuoi piani di cottura, checkpoint delle sonde, lotti di salagione e profili smoker sono memorizzati localmente sul tuo dispositivo tramite Android Room e DataStore Preferences. Nessun account o connessione internet è richiesto per utilizzare le funzioni principali di timeline BBQ, curva termica, abbinamento legni o calcolo della salagione.

## 2. Sincronizzazione Cloud Facoltativa & Autenticazione (Pro)
Se scegli di accedere con Google nelle Impostazioni per abilitare la sincronizzazione multi-dispositivo Pro:
- L'autenticazione utilizza Google Credential Manager e un'istanza Firebase Authentication isolata per tenant (`smoke-curve-ainer`).
- I registri di cottura, i lotti di salagione e i profili smoker sincronizzati sono memorizzati sotto il tuo ID utente privato (`/users/{uid}/...`) in Cloud Firestore (`smoke-curve`) e non possono essere letti da altri utenti.
- Puoi disconnetterti in qualsiasi momento o richiedere l'eliminazione dell'account/dati tramite la nostra pagina di eliminazione pubblicata (`https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html`).

## 3. Analisi IA Facoltativa Bark & Stall (Pro)
Quando tocchi esplicitamente **Analizza Stall & Bark**, SmokeCurve invia la telemetria di temperatura/tempo inserita e qualsiasi foto selezionata manualmente tramite Android Photo Picker a Google Gemini (`gemini-2.5-flash`) tramite Firebase AI Logic al solo scopo di restituire il consiglio di cottura. Le foto non vengono mai scansionate in background.

## 4. Permessi e Fatturazione
- `POST_NOTIFICATIONS`: Richiesto solo quando abiliti la notifica persistente live della fase di cottura.
- `INTERNET`: Utilizzato esclusivamente per Google Play Billing facoltativo, Cloud Sync opzionale e analisi IA del bark opzionale.
- I pagamenti sono elaborati in modo sicuro da Google Play Billing; Northfield Software LTD non riceve né memorizza mai i numeri di carta di credito.

## 5. Contatti
Domande o richieste di cancellazione dati: **maanindersinghsidhu@gmail.com**