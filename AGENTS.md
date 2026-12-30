# Consignes de Trombine

Les skills et agents communs lisent ici ce qui est propre au projet.

## Projet

Trombine est une application Android pour dessiner ses amis avec un éditeur de personnage et noter ce qu'il faut retenir sur eux : allergies, goûts, tailles, passe-temps, idées cadeaux.

Décisions du 30/12/2026 :

- **Aucun compte à créer** : les fiches restent sur le téléphone, l'application n'a pas la permission Internet.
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

En français, dans `docs/`. La feuille de route est dans `docs/roadmap.md`, à jour avec chaque PR.

## Règles métier

- Une allergie est toujours mise en évidence, en rouge, dans la recherche et en haut de la fiche, quel que soit l'onglet. Seule une pochette ouverte en grand la cache.
- Appeler et chercher un itinéraire passent par les autres applications du téléphone : Trombine n'a ni permission d'appel, ni Internet.
- La recherche ignore les accents et les majuscules, et porte aussi sur l'apparence (« yeux verts »).
- Un lien entre deux amis existe toujours sur les deux fiches, dans le bon sens (parent d'un côté, enfant de l'autre). Deux amis ont au plus un lien de famille et un lien de relation.
- Une option de dessin ne change jamais de nom enregistré : les fiches existantes doivent rester lisibles.

## Conventions

- Code et commentaires en anglais, interface et documents en français.
- Les textes de l'interface sont dans `strings.xml`.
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
