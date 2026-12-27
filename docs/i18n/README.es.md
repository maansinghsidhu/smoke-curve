# SmokeCurve — Cronograma de BBQ, Curva de Estancamiento y Lab de Curado por Equilibrio

**SmokeCurve** (`com.northfield.smokecurve`) es un banco de trabajo Android independiente de hardware, sin consumo de batería, diseñado para maestros del asado y fabricantes de charcutería. Planifica hacia atrás desde la hora de cenar con una curva térmica interactiva de doble eje, calcula curas por equilibrio seguras según USDA y empareja maderas de ahumado sin interrupciones de Bluetooth.

## Características Principales
- **Cronograma de BBQ Planificado**: Ingresa el peso del corte, tipo de ahumador (Offset, Pellet, Kamado, Kettle/WSM), temperatura del pit (`225°F–300°F`), método de envoltura y objetivo de cena para calcular hitos de fogón, carne en parrilla, estancamiento, envoltura, retiro y reposo.
- **Lienzo de Curva Térmica Interactiva**: Arrastra los tiradores de temperatura del pit y punto de envoltura directamente en la curva y observa cómo cambia el tiempo de estancamiento en tiempo real.
- **Lab de Curado por Equilibrio**: Calcula % de sal Kosher, % de azúcar, Cura #1 / Cura #2 (`Peso_g * 0.0025` para el límite de seguridad USDA de 156 ppm de nitrito de sodio) y días de curado según el espesor.
- **Matriz de Emparejamiento de Maderas**: Filtra roble, nogal, mezquite, pacana, cerezo, manzano y aliso por proteína con calificaciones de intensidad.
- **Superpoderes Nativos Android**: Notificación persistente de etapa de cocción y widget Jetpack Glance de cuenta regresiva.
- **Pro Pitmaster Lab (Google Play Billing v8)**:
  - **Asesor IA de Costra y Estancamiento** (`gemini-2.5-flash` mediante Firebase AI Logic) para diagnósticos fotográficos de costra y temperatura.
  - **Sincronización Cloud Multi-Dispositivo** mediante Google Credential Manager y Firebase Auth / Cloud Firestore.
  - **Reporte PDF de Cocción** con curva de temperatura integrada.

## Privacidad y Garantía Local-First
La planificación principal, las matemáticas de curvas, el curado y las exportaciones CSV/JSON funcionan **100% offline sin registro obligatorio ni anuncios**. La sincronización y el análisis de IA son estrictamente opcionales. Consulta [PRIVACY_POLICY.es.md](PRIVACY_POLICY.es.md).
