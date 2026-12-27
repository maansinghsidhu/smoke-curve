# SmokeCurve — Timeline BBQ, Curva Stall & Lab Salagione d\'Equilibrio

**SmokeCurve** (`com.northfield.smokecurve`) è un banco di lavoro Android indipendente dall'hardware e senza consumo di batteria per pitmaster di BBQ e salumieri. Pianifica a ritroso dall'orario di servizio della cena con una curva termica interattiva a doppio asse, calcola salagioni d'equilibrio sicure secondo USDA e abbina i legni da fumo senza interruzioni Bluetooth.

## Caratteristiche Principali
- **Timeline BBQ a Ritroso**: Inserisci peso del taglio, tipo di smoker (Offset, Pellet, Kamado, Kettle/WSM), temperatura del pit (`225°F–300°F`), metodo di avvolgimento (carta da macellaio, alluminio, senza) e target di servizio per calcolare accensione brace, carne in griglia, ingresso nello stallo, avvolgimento, rimozione e riposo post-cottura.
- **Canvas Termico Interattivo a Doppio Asse**: Trascina i cursori della temperatura del Pit e del punto di avvolgimento direttamente sulla curva (con feedback aptico) per vedere la durata dello stallo e l'ETA aggiornarsi in tempo reale.
- **Laboratorio di Salagione d'Equilibrio**: Calcola % di sale Kosher, % di zucchero, Cure #1 / Cure #2 (`Peso_g * 0.0025` per il tetto di sicurezza USDA di 156 ppm di nitrito di sodio) e durata della salagione in base allo spessore del taglio.
- **Matrice di Abbinamento Legno & Fumo**: Filtra quercia, hickory, mesquite, pecan, ciliegio, melo e ontano per proteina con valutazioni di intensità e rapporti di miscelazione.
- **Superpoteri Android Nativi**: Notifica persistente della fase di cottura (azioni rapide `Avvolgi Ora`, `Registra Sonda`, `Avvia Riposo`) e widget conto alla rovescia Dinner-ETA Jetpack Glance.
- **Pro Pitmaster Lab (Google Play Billing v8)**:
  - **Consulente IA Bark & Stall** (`gemini-2.5-flash` tramite Firebase AI Logic) per foto bark/etichetta + diagnostica temp live.
  - **Sync Cloud Multi-Dispositivo** tramite Google Credential Manager opzionale + Firebase Auth isolato e Cloud Firestore.
  - **Report PDF Registro Cottura** brandizzato con curva di temperatura incorporata e record del lotto di salagione.

## Garanzia Privacy & Local-First
La pianificazione principale, la modellazione delle curve, la matematica della salagione, l'abbinamento dei legni e gli export CSV/JSON funzionano al **100% offline senza registrazione obbligatoria e senza pubblicità**. Il cloud sync e l'analisi IA del bark sono rigorosamente opzionali. Vedi [PRIVACY_POLICY.it.md](PRIVACY_POLICY.it.md).

## Compilazione da Sorgente
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```