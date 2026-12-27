# Politique de Confidentialité — SmokeCurve

**Date d'entrée en vigueur :** 27 décembre 2026  
**Éditeur :** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contact du Support :** maanindersinghsidhu@gmail.com  
**URL de la Politique en Ligne :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#smoke-curve

## 1. Architecture Local-First
SmokeCurve fonctionne hors-ligne par défaut. Vos plans de cuisson, points de contrôle de sonde, lots de salaison et profils de fumoir sont stockés localement sur votre appareil via Android Room et DataStore Preferences. Aucun compte ni connexion internet n'est requis.

## 2. Synchronisation Cloud et Authentification Optionnelle (Pro)
Si vous choisissez de vous connecter avec Google dans les Paramètres pour activer la synchro Pro :
- L'authentification utilise Google Credential Manager et une instance isolée de Firebase Authentication (`smoke-curve-ainer`).
- Vos journaux de cuisson et lots de salaison enregistrés sont stockés sous votre identifiant utilisateur privé (`/users/{uid}/...`) dans Cloud Firestore et ne peuvent pas être lus par d'autres utilisateurs.
- Vous pouvez vous déconnecter à tout moment ou demander la suppression des données via notre page de suppression (`https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html`).

## 3. Analyse IA Croûte & Plateau Optionnelle (Pro)
Lorsque vous appuyez explicitement sur **Analyser Plateau & Croûte**, SmokeCurve envoie les données de télémétrie saisies et toute photo sélectionnée via le Sélecteur de Photos Android à Google Gemini (`gemini-2.5-flash`) via Firebase AI Logic uniquement pour renvoyer votre recommandation de cuisson. Les photos ne sont jamais analysées en arrière-plan.

## 4. Autorisations et Facturation
- `POST_NOTIFICATIONS` : Demandé uniquement lorsque vous activez la notification persistante de cuisson en direct.
- `INTERNET` : Utilisé exclusivement pour Google Play Billing optionnel, la synchronisation cloud optionnelle et l'analyse IA optionnelle.
- Les paiements sont traités de manière sécurisée par Google Play Billing ; Northfield Software LTD ne reçoit ni ne stocke jamais de numéros de carte de crédit.

## 5. Contact
Questions ou demandes de suppression de données : **maanindersinghsidhu@gmail.com**
