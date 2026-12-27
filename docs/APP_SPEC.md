# SmokeCurve (`smoke-curve`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #56 of 150 (Wave 2 · Position #26/30)
- **Package ID:** `com.northfield.smokecurve`
- **Google Play Title (`<= 30` chars):** `SmokeCurve: BBQ Cook Timeline`
- **Cluster & Pillar:** `C3` — Specialty Beverage, Fermentation, Pizza, BBQ & Precision Culinary Labs (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **92/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `smoke-curve-ainer`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `smoke-curve`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#smoke-curve`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** BBQ cook timeline, stall-wrap curve, wood pairing & equilibrium cure lab
- **Competitor Gap Verified:** BBQ thermometer companion apps (TempPro, Inkbird, CloudBBQ, Meater) suffer waves of 1-star Play reviews for Bluetooth dropouts, aggressive background battery drain, rigid scroll-wheel temperature pickers, and lack of cook-timeline planning. Pitmasters want a hardware-independent, zero-drain cook planner, stall-wrap predictor, wood-pairing guide, and equilibrium bacon/pastrami cure calculator.
- **Primary ASO Keyword:** `bbq smoking timeline calculator`
- **Secondary ASO Keywords:** `brisket stall wrap calculator`, `equilibrium cure calculator`, `smoker wood pairing guide`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Scrolling Cook-Timeline & Dual-Axis Curve**
- **Design Archetype:** Tactile Instrument
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FAF5F0` · Dark Surface: `#14100E`
  - Primary Accent: `#B83B1D` · Secondary Accent: `#3D5A6C`
- **Typography Pairing:** Bitter (Slab Display) + JetBrains Mono (Tabular Temps & Cure PPM) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Dual-Axis Thermal Stall & Wrap Curve Canvas with draggable pit-temp/wrap-point handles and live dinner-ETA shift
- **Native Android Superpower:** Rich Persistent Cook-Stage Notification (Wrap / Probe / Rest inline actions) and Jetpack Glance Dinner-ETA Countdown Widget
- **Permissions Policy:** `android.permission.POST_NOTIFICATIONS`

## 3. Core Pure-Kotlin Domain Engine
Backward-planned BBQ cook timeline engine factoring cut weight, smoker pit temp (225-300F), evaporative stall plateau (150-175F), butcher-paper/foil wrap recovery slope, carryover rest window, and serving target time; equilibrium cure calculator (salt%, sugar%, Cure #1 sodium nitrite ppm = Weight_g * 0.0025 for 156 ppm safety limit, Cure #2 for dry-cure); and smoke-wood intensity/protein pairing matrix.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline ad-free BBQ cook timeline planner working backward from dinner serving time with zero Bluetooth battery drain
- Interactive temperature-vs-time stall & wrap curve with manual probe log checkpoints
- Equilibrium cure calculator (Cure #1/#2 ppm safety guardrails) and wood-to-protein smoke pairing matrix
- Shareable plain-text/CSV cook schedule and rub/cure weight breakdown

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`smokecurve_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`smokecurve_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`smokecurve_pro_lifetime`): `$49.99`
- **Pro Features:**
- AI meat-cut label & bark/stall advisor via Firebase AI Logic (gemini-2.5-flash)
- Multi-device smoker profile & cook-journal sync via Firebase Auth and Cloud Firestore
- Branded pitmaster cook-log PDF report with temperature curve chart and cure batch record
- Unlimited cook history analytics, multi-smoker comparison matrix, and custom rub/injection presets
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Butcher-label or brisket/bark photo & manual temperature-log analyzer via gemini-2.5-flash that estimates remaining stall duration, wrap timing, and rub/spritz adjustments from meat cut weight and pit type.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`smoke_cooks`, `cure_batches`, `pit_profiles`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `backend-resilience`
- `android-qa-testing`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-brisket-backward-cook-timeline.yaml`
- `.maestro/02-equilibrium-cure-ppm-calculator.yaml`
- `.maestro/03-pro-bark-photo-ai-and-cook-sync.yaml`
