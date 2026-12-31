# Consignes de Trombine

Les skills et agents communs lisent ici ce qui est propre au projet.

## Projet

Trombine est une application Android pour dessiner ses amis avec un éditeur de personnage et noter ce qu'il faut retenir sur eux : allergies, goûts, tailles, passe-temps, idées cadeaux. Les animaux aussi : chien, chat, lapin, hamster, cochon d'Inde.

Décisions du 30/12/2026 :

- **Aucun compte à créer** : les fiches restent sur le téléphone. Internet ne sert qu'à chercher une mise à jour, quand l'utilisateur la demande (décision du 31/12/2026, `docs/adr/0003-internet-for-updates-only.md`).
- **Android seulement** : pas de version PC.
- **La maquette de `docs/design/mockups/` fait foi** pour l'apparence et la navigation.

## Commandes

| But | Commande |
|---|---|
| Tests et contrôles | `./gradlew check` |
| Compiler l'APK de test | `./gradlew :app:assembleDebug` |
| Images et film des maquettes | `pwsh scripts/render-mockups.ps1 -Film` |

## Architecture

Clean Architecture, un module par couche dans `src/` (`docs/architecture.md`, décisions dans `docs/adr/`) :

- `domain` : entités, règles, dessin des personnages en formes vectorielles, ports. Kotlin pur, sans Android.
- `data` : fichier des fiches et sauvegarde. Dépend de `domain`.
- `app` : écrans Compose, rappels, verrouillage, assemblage. Dépend des deux.

La date du jour est toujours passée en paramètre, jamais lue dans `domain`. La structure des dossiers est décrite dans le skill `shared-organize-files`.

## Documentation

En français, dans `docs/`, sauf le guide d'utilisation (`docs/guide/<langue>/`) et le site (`site/`), en cinq langues : `en`, `fr`, `de`, `it`, `es`. La feuille de route est dans `docs/roadmap.md`, à jour avec chaque PR.

## Règles métier

- Une allergie est toujours mise en évidence, en rouge, dans la recherche et dans son propre groupe de la fiche (décision du 30/12/2026, sans bandeau).
- Appeler et chercher un itinéraire passent par les autres applications du téléphone : Trombine n'a pas la permission d'appel, et n'envoie jamais une adresse elle-même.
- La recherche ignore les accents et les majuscules, et porte aussi sur l'apparence (« yeux verts »).
- Un lien entre deux amis existe toujours sur les deux fiches, dans le bon sens (parent d'un côté, enfant de l'autre). Deux amis, humains ou animaux, ont au plus un lien de famille et un lien de relation. Entre un animal et une personne, « Vit avec » s'y ajoute (décision du 31/12/2026).
- Une option de dessin ne change jamais de nom enregistré : les fiches existantes doivent rester lisibles.

## Conventions

- Code et commentaires en anglais, documents en français.
- Les textes de l'interface sont dans les cinq `strings.xml` : `values` (anglais, langue de repli), `values-fr` (référence), `values-de`, `values-it`, `values-es`. Toute PR qui en change un change les cinq.
- Toute PR qui change ce que voit l'utilisateur met à jour la page du guide concernée et, s'il le faut, le site, dans les cinq langues.
- Aucune donnée réelle sur une personne dans le dépôt : les exemples sont inventés.

## Versions

Versionnage sémantique. Les versions des dépendances sont dans `gradle/libs.versions.toml`.

## Git et PR

- Jamais de commit direct sur `main` : branche `feature/…` ou `fix/…`, puis PR en brouillon.
- Commits et titres de PR selon Conventional Commits : type en anglais, description en français.
- Toute PR qui touche le code ou la configuration met à jour `CHANGELOG.md`, sous `## [Unreleased]`.
- Après chaque clone : `git config core.hooksPath .githooks`.

## Méthode

Zéro invention : si une règle ou un comportement est ambigu, poser la question avant de coder.
