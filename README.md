# HappiGuest

Application Android native de gestion et de contrôle d’invitations par QR code pour un événement.

HappiGuest utilise et associe des QR codes existants, déjà imprimés sur les invitations. HappiGuest ne génère jamais les QR codes des invitations.

## Architecture

```text
Compose UI → ViewModels → Repository interfaces → FakeRepository (Phase 0)
                                                   → RemoteRepository (Phase 1, non implémenté)
```

`HappiGuestApplication` initialise l’unique `AppContainer`. `AppViewModelFactory` construit les ViewModels avec les interfaces `AuthRepository`, `InvitationRepository`, `CheckInRepository`, `TableRepository`, `AuditRepository`, `StatisticsRepository` et `SettingsRepository`. Aucun écran ni ViewModel n’instancie un fake concret.

## Fonctionnalités

- **Contrôle** : scanner un QR, rechercher l’invitation, vérifier humainement ses informations, sélectionner le nombre de personnes puis confirmer l’entrée. Un scan seul ne consomme jamais une invitation.
- **Préparation** : réservée à l’ADMIN ; scanner un QR existant, associer ses informations si le QR est inconnu, puis scanner l’invitation suivante. Le QR prérempli est immuable.
- **Invitations** : nom/libellé, type `SINGLE`, `COUPLE` ou `GROUP`, capacité, table, invités, téléphone et notes.
- **Historique** : passages, refus et reverse check-in avec motif obligatoire et trace conservée.
- **Sécurité** : blocage/déblocage, annulation d’invitation, audit et permissions par rôle.

La capacité est la source de vérité : `remainingCount = capacity - admittedCount`. Les statuts sont `ACTIVE`, `PARTIALLY_USED`, `USED`, `BLOCKED` et `CANCELLED`.

## QR et confidentialité

Un `qrValue` est opaque, unique, sensible à la casse, immuable après création et conservé exactement tel qu’il est reçu. Exemple de test :

```text
I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4
```

Les comparaisons QR sont exactes ; les champs humains peuvent utiliser une recherche insensible à la casse. Le QR complet n’est pas affiché ni copiable par un AGENT ; l’interface utilise une forme tronquée. Le QR n’est pas transporté dans une route URI Navigation Compose : le flux scanner partage son état ViewModel.

## Rôles

- **AGENT** : scanner, recherche manuelle, contrôle, profil et paramètres utilisateur.
- **SUPERVISOR** : fonctions AGENT, historique, audit, incidents, blocage/déblocage et reverse check-in.
- **ADMIN** : accès complet, préparation, gestion des invitations/tables, annulation et opérations sensibles.

Les permissions sont centralisées dans `UserRole` et appliquées aux boutons, callbacks et destinations.

## Scanner

Le scanner utilise CameraX et ML Kit Barcode Scanning avec `Barcode.FORMAT_QR_CODE`, `STRATEGY_KEEP_ONLY_LATEST`, verrou anti-détection multi-frames, fermeture systématique des `ImageProxy`, libération du scanner/executor et contrôle de torche. La permission caméra distingue demande initiale, refus avec explication et refus définitif avec accès aux paramètres Android de HappiGuest.

## Tests et lancement

Les tests unitaires couvrent les QR exacts et case-sensitive, doublons, QR inconnus, capacités Single/Couple/Group, capacité restante, résultats de contrôle, concurrence, auth, rôles, routes protégées, annulation ADMIN-only, reverse, recherche manuelle, restauration de session et stabilité des Guest IDs.

L’état frontend Phase 0.1 est stabilisé avant tout branchement backend : changement de session sécurisé pour le scanner, destinations sensibles protégées avant composition et propagation des erreurs d’actions vers l’UI.

La validation Android est automatisée par GitHub Actions dans `.github/workflows/android-ci.yml` sur les push et pull requests vers `main`, ainsi qu’à la demande. Elle exécute `clean test`, `lintDebug` et `assembleDebug` avec le Gradle Wrapper et JDK 21.

Prérequis : JDK 21 Android Studio, SDK Android et `ANDROID_HOME` configuré.

```powershell
./gradlew clean test
./gradlew assembleDebug
```

Le fichier `BACKEND_INTEGRATION.md` décrit le contrat futur ; cette Phase 0 ne contient aucun serveur, aucune base PostgreSQL, aucune API distante et aucun `RemoteRepository`.
