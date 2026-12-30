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

## Le site et le guide

`site/` est publié sur GitHub Pages par `pages.yml` à chaque changement sur `main`. L'anglais est à la racine, les autres langues dans leur dossier. Ses images d'écran viennent de `src/app/build/screens/<langue>/`, dessinées par `TranslatedScreensTest` : après un changement visible, les convertir en WebP (`ffmpeg -i home.png -c:v libwebp -quality 86 fr-home.webp`) dans `site/assets/`.

La CI vérifie le guide. En local, depuis ce dépôt : `perl ../CI-Tools/actions/guide-check/check_guide.pl . docs/guide`.

## Après chaque clone

`git config core.hooksPath .githooks` active les hooks Git communs.
