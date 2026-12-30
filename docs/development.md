# Développement

## Outils

- **JDK 21**, demandé par les modules (`jvmToolchain(21)`). S'il n'est pas trouvé, indiquer son dossier dans le `gradle.properties` **de l'utilisateur** (`org.gradle.java.installations.paths=…`), jamais dans le dépôt.
- **SDK Android 37.1**, dont le dossier est dans `local.properties` (non commité).
- Pour les maquettes seulement : Chrome, ffmpeg et PowerShell 7.

## Commandes

| But | Commande |
|---|---|
| Tout contrôler (tests et lint) | `./gradlew check` |
| Règles et fichiers seulement, en quelques secondes | `./gradlew :domain:test :data:test` |
| APK de test | `./gradlew :app:assembleDebug` |
| Installer sur un téléphone branché | `./gradlew :app:installDebug` |

## Voir les écrans sans téléphone

`./gradlew :app:testDebugUnitTest` dessine chaque écran dans `src/app/build/screens/`, à comparer aux images de [`design/mockups`](design/mockups/README.md). `JourneyTest` rejoue de vrais gestes jusqu'à l'enregistrement.

Un champ de texte dans une fenêtre `AlertDialog` bloque ces tests : utiliser `BottomPanel`.

## Après chaque clone

`git config core.hooksPath .githooks` active les hooks Git communs.
