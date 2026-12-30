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

## Releases

### Publier une version

1. Dans une PR, passer la section `## [Unreleased]` du `CHANGELOG.md` sous le numéro de la version. Pour la première, mettre aussi à jour la page « Installation » du guide, le site et `README.md`, qui disent que l'application n'est pas publiée.
2. Sur GitHub : **Actions › Release › Run workflow**, branche `main`, type **Majeur**, **Mineur** ou **Patch**. Sans tag, la première version est `v0.1.0` en Mineur.
3. Le workflow lance les tests, compile l'APK signée, vérifie sa signature, puis crée le tag et la release avec l'APK et les notes tirées des PR fusionnées.

Pour essayer sans rien publier : décocher **Publier**. L'APK reste dans les artefacts du run, et une autre branche que `main` est permise.

### Clé de signature

Android n'installe une mise à jour que si elle a la même clé que la version installée. Celle de Trombine est dans les secrets du dépôt (`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`), jamais dans le code. GitHub ne permet pas de relire un secret : garder aussi le fichier et son mot de passe hors du PC.

`release.yml` contient l'empreinte publique de la clé et refuse une APK signée autrement.

Une compilation locale est signée avec la clé de débogage du PC. Pour passer un téléphone de cette version à une release : enregistrer une sauvegarde dans Réglages, désinstaller, installer la release, reprendre la sauvegarde.

## Après chaque clone

`git config core.hooksPath .githooks` active les hooks Git communs.
