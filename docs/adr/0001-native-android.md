# 0001 — Android natif, Kotlin et Jetpack Compose

Date : 30/12/2026. Statut : acceptée.

## Contexte

Une application Android, sans version PC, qui dessine beaucoup et envoie des rappels.

## Décision

Kotlin et Jetpack Compose, sans Compose Multiplatform. Les règles et le dessin restent dans des modules Kotlin purs.

## Conséquences

- Moins de couches qu'une application multiplateforme, et un accès direct aux notifications et au verrouillage.
- Une version iPhone demanderait de réécrire les écrans, mais pas `domain`.
