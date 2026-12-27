# Política de Privacidad — SmokeCurve

**Fecha de vigencia:** 27 de diciembre de 2026  
**Editor:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contacto de Soporte:** maanindersinghsidhu@gmail.com  
**URL de la Política:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#smoke-curve

## 1. Arquitectura Local-First
SmokeCurve opera offline por defecto. Tus planes de cocción, puntos de control de sonda, lotes de cura y perfiles de ahumador se almacenan localmente en tu dispositivo mediante Android Room y DataStore Preferences. No se requiere cuenta ni conexión a internet.

## 2. Sincronización Cloud y Autenticación Opcional (Pro)
Si decides iniciar sesión con Google en Configuración para activar la sincronización Pro:
- La autenticación utiliza Google Credential Manager y una instancia aislada de Firebase Authentication (`smoke-curve-ainer`).
- Tus registros de cocción y lotes de cura se almacenan bajo tu ID de usuario privado (`/users/{uid}/...`) en Cloud Firestore y no pueden ser leídos por otros usuarios.
- Puedes cerrar sesión en cualquier momento o solicitar la eliminación de datos mediante nuestra página de eliminación (`https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html`).

## 3. Análisis IA de Costra y Estancamiento Opcional (Pro)
Cuando tocas explícitamente **Analizar Estancamiento y Costra**, SmokeCurve envía los datos de telemetría introducidos y cualquier foto seleccionada mediante el Selector de Fotos de Android a Google Gemini (`gemini-2.5-flash`) a través de Firebase AI Logic únicamente para devolver tu recomendación de cocción. Las fotos nunca se escanean en segundo plano.

## 4. Permisos y Facturación
- `POST_NOTIFICATIONS`: Solicitado solo cuando habilitas la notificación persistente en vivo.
- `INTERNET`: Utilizado exclusivamente para Google Play Billing opcional, sincronización en la nube opcional y análisis de IA opcional.
- Los pagos son procesados de forma segura por Google Play Billing; Northfield Software LTD nunca recibe ni almacena números de tarjetas de crédito.

## 5. Contacto
Preguntas o solicitudes de eliminación de datos: **maanindersinghsidhu@gmail.com**
