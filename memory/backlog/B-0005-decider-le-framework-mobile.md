<!-- socle: couche=backlog zone=publique -->
# B-0005 — Décider le framework mobile

> statut : ouvert · origine : J-2026-10-31-B · pour : humain · lu : backlog@e071b7f6 · après : B-0018, B-0019

Une des cinq décisions qui conditionnent la phase 0
(fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#décisions-à-prendre).

- Options : Flutter, Kotlin + Compose Multiplatform, React Native.
- Recommandation du cadrage : Flutter, un seul code pour Android, iOS et
  web, avec des plugins caméra et ML matures.
- Comment trancher : un prototype de 3 jours dans les 2 finalistes
  (caméra, code-barres, Gemma 4 sur le téléphone de référence).

Décision coûteuse à défaire : elle se conclut par une demande à l'humain,
avec les mesures du prototype. Contraintes : F-0012, F-0009. Le téléphone de
référence est une question ouverte (B-0010). Le choix touche aussi
l'adaptateur du socle, posé en python-pytest (question 7 de D-0001).

Les deux finalistes sont fixés par ADR-0012 : Flutter, et Kotlin avec
Compose Multiplatform. Leurs prototypes donnent les mesures de la demande
qui tranche ce sujet ; le modèle d'IA embarqué s'y mesure aussi.
