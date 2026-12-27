# Datenschutzerklärung — SmokeCurve

**Gültig ab:** 27. Dezember 2026  
**Herausgeber:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Support-Kontakt:** maanindersinghsidhu@gmail.com  
**Online-Richtlinien-URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#smoke-curve

## 1. Local-First-Kernarchitektur
SmokeCurve arbeitet standardmäßig offline. Deine Garpläne, Fühler-Checkpoints, Pökelchargen und Smoker-Profile werden lokal auf deinem Gerät mittels Android Room und DataStore Preferences gespeichert. Es ist kein Konto oder Internetanschluss erforderlich, um die Kernfunktionen für BBQ-Zeitplan, thermische Kurve, Holzpaarung oder Pökelberechnung zu nutzen.

## 2. Optionaler Cloud-Sync & Authentifizierung (Pro)
Wenn du dich in den Einstellungen optional mit Google anmeldest, um den Pro-Multi-Device-Sync zu aktivieren:
- Die Authentifizierung erfolgt über Google Credential Manager und eine mandantenisolierte Firebase-Authentifizierungsinstanz (`smoke-curve-ainer`).
- Deine synchronisierten Garprotokolle, Pökelchargen und Smoker-Profile werden unter deiner privaten Benutzer-ID (`/users/{uid}/...`) in Cloud Firestore (`smoke-curve`) gespeichert und können von anderen Nutzern nicht gelesen werden.
- Du kannst dich jederzeit abmelden oder die Löschung deines Kontos/Daten über unsere veröffentlichte Löschseite anfordern (`https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html`).

## 3. Optionale KI-Krusten- & Stall-Analyse (Pro)
Wenn du explizit auf **Stall & Kruste analysieren** tippst, sendet SmokeCurve deine eingegebenen Temperatur-/Zeit-Telemetriedaten sowie ein von dir manuell über den Android Photo Picker ausgewähltes Foto an Google Gemini (`gemini-2.5-flash`) über Firebase AI Logic, um ausschließlich deine Gar-Empfehlung zurückzugeben. Fotos werden niemals im Hintergrund gescannt.

## 4. Berechtigungen & Abrechnung
- `POST_NOTIFICATIONS`: Wird nur angefordert, wenn du die dauerhafte Live-Garphasen-Benachrichtigung aktivierst.
- `INTERNET`: Wird ausschließlich für optionales Google Play Billing, optionalen Cloud-Sync und die optionale KI-Krustenanalyse verwendet.
- Zahlungen werden sicher über Google Play Billing abgewickelt; Northfield Software LTD erhält oder speichert niemals Kreditkartennummern.

## 5. Kontakt
Fragen oder Anfragen zur Datenlöschung: **maanindersinghsidhu@gmail.com**