<!-- socle: couche=backlog zone=publique -->
# T-0001 — L'app Android vide démarre, ses textes dans un catalogue français

> statut : fait · origine : J-2026-12-22-M · besoin : B-0021 · lu : backlog@2ad474d9 · ref : J-2026-12-22-N

Le projet Gradle de l'app, en Kotlin avec Compose Multiplatform (ADR-0017) :
un écran d'accueil, un catalogue de textes français, et l'étape de CI qui
construit le tout. L'interface est dans le code commun ; la cible iOS n'est
pas construite, faute de Mac.

Où regarder : le prototype, sur la branche `prototype-kotlin`, donne des
versions qui marchent ensemble et un test de lancement sans téléphone, par
Robolectric ; il est jetable, on n'en reprend que ce qui sert. La machine est
neuve : le kit Android s'y installe d'abord (J-2026-11-08-C).

## Fait quand

- [x] l'app se construit par le wrapper de Gradle, versions figées, ici et en CI
- [x] un test lance l'écran d'accueil et y trouve un texte du catalogue français (ADR-0011)
- [x] AGENTS.md donne la structure de l'app et ses commandes
