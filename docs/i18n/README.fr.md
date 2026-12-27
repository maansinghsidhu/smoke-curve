# SmokeCurve — Chronologie de BBQ, Courbe de Plateau & Lab de Salaison par Équilibre

**SmokeCurve** (`com.northfield.smokecurve`) est un établi Android indépendant du matériel et sans consommation de batterie pour les maîtres du barbecue et les spécialistes de la charcuterie. Planifiez à rebours depuis l'heure du dîner avec une courbe thermique interactive à double axe, calculez des saumures sécurisées par l'USDA et associez les bois de fumage sans coupure Bluetooth.

## Caractéristiques Clés
- **Chronologie de BBQ Planifiée** : Entrez le poids du morceau, le type de fumoir (Offset, Pellet, Kamado, Kettle/WSM), la température du pit (`225°F–300°F`), la méthode d'emballage et la cible du dîner pour calculer le foyer, la viande sur grille, le plateau, l'emballage, la sortie et le repos.
- **Courbe Thermique Interactive** : Glissez les poignées de température et d'emballage directement sur la courbe pour voir le temps de plateau se mettre à jour en temps réel.
- **Lab de Salaison par Équilibre** : Calculez le % de sel Kasher, % de sucre, Sel de Curing #1 / #2 (`Poids_g * 0.0025` pour le plafond USDA de 156 ppm de nitrites) et les jours d'équilibre.
- **Matrice d'Association des Bois** : Filtrez chêne, hickory, mesquite, pacane, cerisier, pommier et aulne par protéine avec des notes d'intensité.
- **Superpouvoirs Natifs Android** : Notification persistante de l'étape de cuisson et widget Jetpack Glance de compte à rebours.
- **Pro Pitmaster Lab (Google Play Billing v8)** :
  - **Conseiller IA Croûte & Plateau** (`gemini-2.5-flash` via Firebase AI Logic) pour les diagnostics photo de croûte et température.
  - **Synchronisation Cloud Multi-Appareil** via Google Credential Manager et Firebase Auth / Cloud Firestore.
  - **Rapport PDF de Cuisson** avec courbe thermique intégrée.

## Confidentialité et Garantie Local-First
La planification de base, les calculs de courbes, de salaison et les exports CSV/JSON fonctionnent **100% hors-ligne sans inscription obligatoire ni publicité**. La synchronisation cloud et l'IA sont strictement optionnelles. Voir [PRIVACY_POLICY.fr.md](PRIVACY_POLICY.fr.md).
