# SmokeCurve — BBQ-Garzeitplan, Stall-Kurve & Equilibrium-Pökellabor

**SmokeCurve** (`com.northfield.smokecurve`) ist eine hardwareunabhängige Android-Werkbank ohne Akkuverbrauch für BBQ-Pitmaster und Wurstmacher. Plane rückwärts von der Servierzeit mit einer interaktiven zweiachsigen thermischen Stall- & Einwickelkurve, bestimme USDA-sichere Equilibrium-Pökelungen und kombiniere Rauchhölzer sauber – ganz ohne Bluetooth-Thermometer-Aussetzer.

## Hauptmerkmale
- **Rückwärts geplanter BBQ-Zeitplan**: Gib Fleischgewicht, Smoker-Typ (Offset, Pellet, Kamado, Kugelgrill/WSM), Pit-Temperatur (`225°F–300°F`), Einwickelmethode (Metzgerpapier, Alufolie, unverpackt) und Servierziel ein, um Glutbett, Fleisch-auf-Rost, Stall-Eintritt, Einwickeln, Herausnehmen und Nachgar-Ruhezeit zu berechnen.
- **Interaktive zweiachsige thermische Kurvenleinwand**: Ziehe Pit-Temperatur- und Einwickelpunkt-Regler direkt auf der Kurve (mit haptischem Feedback) und beobachte, wie sich Stall-Dauer und Aufheiz-ETA in Echtzeit verschieben.
- **Equilibrium-Pökellabor**: Berechne Koschersalz %, Zucker %, Pökelsalz Nr. 1 / Nr. 2 (`Gewicht_g * 0,0025` für die USDA-Sicherheitsgrenze von 156 ppm Natriumnitrit) sowie die Pökeldauer nach Fleischdicke.
- **Rauchholz-Paarungsmatrix**: Filtere Eiche, Hickory, Mesquite, Pekannuss, Kirsche, Apfel und Erle nach Proteinen mit Intensitätsbewertungen und Mischungsverhältnissen.
- **Native Android-Superkräfte**: Dauerhafte Garphasen-Benachrichtigung (`Jetzt einwickeln`, `Fühler protokollieren`, `Ruhephase starten` Inline-Aktionen) und Jetpack Glance Dinner-ETA-Countdown-Widget.
- **Pro Pitmaster Lab (Google Play Billing v8)**:
  - **KI-Krusten- & Stall-Berater** (`gemini-2.5-flash` über Firebase AI Logic) für Krusten-/Etikettenfoto + Live-Temperatur-Diagnostik.
  - **Multi-Device Cloud-Sync** über optionale Google Credential Manager + mandantenisolierte Firebase Auth & Cloud Firestore.
  - **Markenbezogener PDF-Garprotokoll-Bericht** mit eingebetteter Temperaturkurve und Pökelcharge.

## Datenschutz- & Local-First-Garantie
Die Kernplanung, Kurvenmodellierung, Equilibrium-Pökelmathematik, Holzpaarung und CSV/JSON-Exporte funktionieren **100 % offline ohne obligatorische Anmeldung und ohne Werbung**. Cloud-Sync und KI-Krustenanalyse sind streng optional. Siehe [PRIVACY_POLICY.de.md](PRIVACY_POLICY.de.md).

## Aus Quellcode bauen
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```