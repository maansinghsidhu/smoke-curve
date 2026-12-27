# SmokeCurve — BBQ Cook Timeline, Stall-Wrap Curve & Equilibrium Cure Lab

**SmokeCurve** (`com.northfield.smokecurve`) is a hardware-independent, zero-battery-drain Android workbench for BBQ pitmasters and charcuterie makers. Plan backward from dinner serving time with an interactive dual-axis thermal stall & wrap curve, dial in USDA-safe equilibrium cures, and pair smoking woods cleanly without Bluetooth thermometer dropouts.

## Key Features
- **Backward-Planned BBQ Timeline**: Enter cut weight, smoker type (Offset, Pellet, Kamado, Kettle/WSM), pit temperature (`225°F–300°F`), wrap method (Butcher Paper, Foil Crutch, Unwrapped), and dinner serving target to compute Fire Pit, Meat On, Stall Entry, Wrap, Pull, and Carryover Rest milestones.
- **Interactive Dual-Axis Thermal Curve Canvas**: Drag Pit Temperature and Wrap Point handles directly on the curve (with haptic ticks) and watch stall duration and fire-up ETA shift in real time.
- **Equilibrium Cure Lab**: Calculate Kosher salt %, sugar %, Cure #1 / Cure #2 (`Weight_g * 0.0025` for USDA 156 ppm sodium nitrite safety ceiling), and cure duration by cut thickness.
- **Smoke-Wood Pairing Matrix**: Filter oak, hickory, mesquite, pecan, cherry, apple, and alder by protein with intensity ratings and blend ratios.
- **Native Android Superpowers**: Persistent Cook-Stage Notification (`Wrap Now`, `Log Probe`, `Start Rest` inline actions) and Jetpack Glance Dinner-ETA Countdown Widget.
- **Pro Pitmaster Lab (Google Play Billing v8)**:
  - **AI Bark & Stall Advisor** (`gemini-2.5-flash` via Firebase AI Logic) for bark/label photo + live temp diagnostics.
  - **Multi-Device Cloud Sync** via optional Google Credential Manager + tenant-isolated Firebase Auth & Cloud Firestore.
  - **Branded PDF Cook-Log Report** with embedded temperature curve and cure batch record.

## Privacy & Local-First Guarantee
Core timeline planning, curve modeling, equilibrium cure math, wood pairing, and CSV/JSON exports work **100% offline with zero mandatory sign-up and zero ads**. Cloud sync and AI bark analysis are strictly optional. See [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

## Build from Source
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
