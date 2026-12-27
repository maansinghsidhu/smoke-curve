# SmokeCurve — Design Identity (`Tactile Instrument`)

## 1. Visual Archetype & Mood
- **Archetype:** **Tactile Instrument** — inspired by calibrated analog-digital pit controllers, cast-iron thermometer dials, and smoked-parchment butcher notebooks.
- **UX Navigation Paradigm:** **Scrolling Cook-Timeline & Dual-Axis Curve** — no generic bottom-bar clone. A pinned telemetry header locks Dinner Target ETA and active cook stage at the top while a 4-mode segmented instrument rail (`Timeline`, `Cure Lab`, `Wood & AI`, `History`) switches the precision workbench below.

## 2. Color System (`>= 4.5:1` WCAG AA Verified Contrast)
Material You dynamic color is exposed as an optional toggle in Settings (`useDynamicColor = false` by default) so SmokeCurve's signature smoked-parchment and hickory-ember identity renders unmistakably on first launch.

### Light Palette (Smoked Parchment & Hickory Ember)
- `Background / Surface`: `#FAF5F0` (Warm Smoked Parchment)
- `SurfaceContainerLow`: `#F4ECE4` · `SurfaceContainer`: `#EDE3D8` · `SurfaceContainerHigh`: `#E4D7C9`
- `OnSurface / OnBackground`: `#1E1714` (Charcoal Bark, `> 14:1` on `#FAF5F0`)
- `OnSurfaceVariant`: `#574A43` (`> 7.0:1` on `#FAF5F0`)
- `Primary`: `#B83B1D` (Hickory Ember) · `OnPrimary`: `#FFFFFF` (`5.33:1`)
- `PrimaryContainer`: `#FADCD4` · `OnPrimaryContainer`: `#5C1807` (`> 8.0:1`)
- `Secondary`: `#3D5A6C` (Smokehouse Slate) · `OnSecondary`: `#FFFFFF` (`7.10:1`)
- `SecondaryContainer`: `#D9E6EE` · `OnSecondaryContainer`: `#182A35` (`> 10.0:1`)
- `Tertiary`: `#6B5324` (Oak Amber) · `OnTertiary`: `#FFFFFF` (`6.90:1`)
- `Outline`: `#7A6B63` · `OutlineVariant`: `#D4C6BC`

### Dark Palette (Pit Coal & Glowing Ember)
- `Background / Surface`: `#14100E` (Pit Coal)
- `SurfaceContainerLow`: `#1B1613` · `SurfaceContainer`: `#221C18` · `SurfaceContainerHigh`: `#2C241F`
- `OnSurface / OnBackground`: `#F5ECE4` (`> 14:1` on `#14100E`)
- `OnSurfaceVariant`: `#CBBDB3` (`> 8.5:1` on `#14100E`)
- `Primary`: `#F28B72` (Glowing Coal) · `OnPrimary`: `#3D0D03` (`7.20:1`)
- `PrimaryContainer`: `#8A260E` · `OnPrimaryContainer`: `#FFE2DA` (`> 7.0:1`)
- `Secondary`: `#8FB3C9` (Cool Steel) · `OnSecondary`: `#11222D` (`7.60:1`)
- `SecondaryContainer`: `#263E4D` · `OnSecondaryContainer`: `#D9E6EE`
- `Tertiary`: `#DFB96E` (Warm Bark Amber) · `OnTertiary`: `#2B1F06` (`9.10:1`)
- `Outline`: `#96867C` · `OutlineVariant`: `#3F342E`

## 3. Expressive Typography Pairing
- **Display & Headings:** `Bitter` (Slab Display, bundled variable TTF `res/font/bitter_regular.ttf` with weights 500, 600, 700).
- **Body Copy:** `Bitter` 400 / clean Sans-Serif body with comfortable `1.45` line-height supporting `150%` `fontScale` without clipping.
- **Telemetry & Precision Readouts:** `JetBrains Mono` (bundled variable TTF `res/font/jetbrains_mono_regular.ttf`) with `fontFeatureSettings = "tnum"` on ALL temperatures, clock ETAs, stall durations, cure weights, and sodium nitrite PPM metrics.

## 4. Signature Interactive Control & Haptics
- **Dual-Axis Thermal Stall & Wrap Curve Canvas (`ThermalCurveCanvas`):**
  - Left Y-axis: Internal meat temperature (`40°F–210°F` / `4°C–99°C`) with shaded Evaporative Stall Plateau (`150°F–175°F`), Wrap Inflection Node, Target Pull Line (`203°F`), and Carryover Rest Zone.
  - Right Y-axis: Pit temperature (`225°F–300°F`).
  - **Two draggable instrument handles** on the Canvas (Pit Temp handle & Wrap Point handle) trigger `HapticFeedbackType.TextHandleMove` ticks on step changes and dynamically recompute the backward-planned **Fire-Up Time**, **Wrap Clock Time**, and **Dinner ETA Shift** in real time. Accessible `+/-` instrument steppers sit directly underneath for screen-reader and precision single-tap adjustments.

## 5. Native Android Superpowers
1. **Rich Persistent Cook-Stage Notification (`CookNotificationManager` + `CookStageActionReceiver`):** Live cook-stage progress with inline `Wrap Now`, `Probe +5°`, and `Start Rest` actions that mutate persisted cook state without opening the app.
2. **Jetpack Glance Dinner-ETA Countdown Widget (`SmokeCurveGlanceWidget`):** Theme-aware home-screen widget showing cut name, active cook stage, pit target, and Dinner ETA countdown.

## 6. Accessibility & Edge-to-Edge Contract
- `enableEdgeToEdge()` with `statusBarsPadding()` on the pinned instrument header and `navigationBarsPadding()` / `imePadding()` on scrollable sheets.
- Minimum `48.dp` touch targets on every stepper, chip, action pill, and canvas handle hit zone.
- `150%` system font scale resilience via `FlowRow`, adaptive vertical stacks, and `Modifier.widthIn` / `maxLines` expansion rather than clipped fixed-height boxes.
