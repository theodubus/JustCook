<!-- socle: couche=backlog zone=publique -->
# T-0009 — L'app d'essai lit un ticket et une phrase dite, et relève ses mesures

> statut : fait · origine : J-2026-12-22-W · besoin : B-0081 · lu : backlog@e0550b87 · ref : J-2026-12-22-Z

Une app jetable, sur une branche `proto/` (C-0011@31cbd2eb) : elle repart du
squelette de l'app, les branches des prototypes de novembre n'existent plus.
Ce que ces prototypes ont appris est dans J-2026-11-08-C à J-2026-11-08-G :
le moteur LiteRT-LM, Gemma 4 E2B, la sortie contrainte qui vide les aliments.
La technique de la voix se choisit ici, sur l'appareil d'abord (ADR-0016).

## Fait quand

- [x] l'app lit une photo de ticket avec au moins deux consignes, et affiche pour chacune sa durée et ses lignes
- [x] elle transcrit une phrase dite, et affiche sa durée
- [x] son relevé, à coller dans la conversation, ne porte que des durées et des décomptes, jamais le contenu d'un ticket
- [x] l'APK et un mode d'emploi en quelques lignes sont donnés à Théo
