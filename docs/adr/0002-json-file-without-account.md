# 0002 — Un fichier JSON sur le téléphone, sans compte

Date : 30/12/2026. Statut : acceptée.

## Contexte

Pas de compte à créer, pas de serveur à payer. Une base SQLite avait été envisagée.

## Décision

Toutes les fiches sont dans un seul fichier JSON, chargé en mémoire. Le même format sert aux sauvegardes.

## Conséquences

- Quelques centaines de fiches tiennent sans peine en mémoire, et la recherche sans accents y est plus simple que dans SQLite.
- Un seul format à lire, à écrire et à tester.
- Sans sauvegarde, un téléphone perdu veut dire des fiches perdues.
- À revoir si des photos sont ajoutées un jour.
