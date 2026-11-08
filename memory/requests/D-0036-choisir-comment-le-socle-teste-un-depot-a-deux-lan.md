<!-- socle: couche=demandes zone=publique -->
# D-0036 — Choisir comment le socle teste un dépôt à deux langages : l'app en Kotlin, les outils en Python

> date : 2026-11-08 · origine : B-0020@dc5a71bd · lu : ADR-0017@d6f49b8a, ADR-0013@9283351d, ADR-0003@08664c8d, ADR-0008@c704b862, B-0021@2c1e4853, D-0001@6ae98e8d

## Décision demandée

Choisir comment le socle teste le dépôt une fois l'app écrite en Kotlin,
alors que les outils du dépôt sont en Python. Le socle ne connaît qu'un
langage par projet.

## Contexte

L'app s'écrira en Kotlin avec Compose Multiplatform (ADR-0017). Le dépôt a
déjà deux outils en Python, sous src, avec 7 fichiers de tests sous tests
(ADR-0013) : le vérificateur des cas d'essai et le banc d'essai de l'IA.

Le socle juge les tests par son adaptateur, un fichier protégé qui lui dit,
pour un langage, comment lancer les tests et y reconnaître un test, une
assertion, une fonction publique. Il en lit un seul par projet ; ici,
python-pytest. Il n'en existe pas pour Kotlin : le plus proche est celui de
Java, pour Maven.

Or les règles du socle reposent sur cette lecture :
- un test sans assertion est refusé ;
- une fonction publique nouvelle doit être nommée par un test ;
- un correctif livre un test qui échoue sur le commit d'avant ;
- la mutation mesure, chaque semaine, ce que les tests vérifient vraiment.

Un langage que l'adaptateur ne lit pas ne tombe sous aucune de ces règles.
Ses tests tournent seulement si la commande de tests les lance.

## Éléments cités

- B-0020@dc5a71bd — le sujet : adapter le socle au langage retenu, par une demande, l'adaptateur étant protégé.
- ADR-0017@d6f49b8a — la décision : l'app en Kotlin avec Compose Multiplatform.
- ADR-0013@9283351d — la décision : les outils Python du dépôt sous src, leurs tests sous tests, sans dépendance hors de pytest.
- ADR-0003@08664c8d — la décision : les cas d'essai du domaine en données, que l'app rejouera.
- ADR-0008@c704b862 — la décision : le banc d'essai de l'IA, versionné dans le dépôt.
- B-0021@2c1e4853 — la suite : le squelette de l'app et sa CI, qui attend ce choix.
- D-0001@6ae98e8d — ta réponse à l'installation : changer d'adaptateur passe par une demande (question 7).

## Où regarder

- [L'adaptateur actuel](https://github.com/theodubus/JustCook/blob/5809ee8fbf8f7a9140e68e628d3fe72923dbd3ff/.socle/adapter.toml) :
  ce qu'un adaptateur déclare, ici pour Python.
- [La spécification des adaptateurs](https://github.com/theodubus/JustCook/blob/5809ee8fbf8f7a9140e68e628d3fe72923dbd3ff/.socle/engine/socle/adapters/README.md) :
  la section « Où il vit » ; à vérifier : un seul adaptateur par projet.
- [ADR-0013](https://github.com/theodubus/JustCook/blob/5809ee8fbf8f7a9140e68e628d3fe72923dbd3ff/memory/decisions/ADR-0013-les-outils-python-du-depot-vivent-sous-src-leurs-t.md) :
  pourquoi les outils sont en Python.

## Options

- **Un adaptateur Kotlin pour le projet ; les tests Python lancés en plus**
  (`valider`)
  - J'écris un adaptateur Kotlin et Gradle, sur le modèle de celui de
    Java, et je l'éprouve sur le squelette de l'app. Sa commande de tests
    lance aussi pytest.
  - Effort : moyen. Je te soumets ensuite le fichier par une demande.
  - Risque : les outils Python ne passent plus que leurs tests. Les autres
    règles ne les jugent plus. Ils sont finis et couverts : leur mutation
    ne laisse aucun survivant.
  - Réversible : l'adaptateur se change par une autre demande.
- **Un socle à plusieurs adaptateurs** (`socle`)
  - Le moteur du socle, ton projet, apprend à lire un adaptateur par
    dossier : Kotlin pour l'app, Python pour src et tests.
  - Effort : un changement du moteur, dans son propre dépôt, que je ne
    touche pas d'ici ; puis une mise à jour du socle ici. Le squelette de
    l'app attend jusque-là.
  - Risque : faible pour JustCook, et aucune règle perdue ; le délai
    dépend de toi.
  - Réversible : le moteur garde le cas d'un seul adaptateur.
- **Tout en Kotlin** (`kotlin`)
  - Je réécris les deux outils Python en Kotlin, sur la JVM, dans le même
    build que l'app. Le banc pourrait alors faire tourner le modèle du
    téléphone sur un ordinateur, par la version JVM de LiteRT-LM.
  - Effort : le plus grand, environ 950 lignes et leurs tests à réécrire.
    ADR-0013 est remplacée.
  - Risque : moyen, le temps de la réécriture.
  - Réversible : non sans réécrire de nouveau.
- **Refuser** (`refuser`) : ton texte dit ce que tu veux à la place.

## Conséquences

- **Si tu valides** :
  - j'écris l'adaptateur Kotlin, je l'éprouve sur le squelette de l'app,
    et je te le soumets par une demande avec son empreinte ;
  - une fois validé, B-0020 est fait et B-0021 avance.
- **Avec `socle`** :
  - B-0020 attend la nouvelle version du socle ; une tâche « pour toi »
    le dit ;
  - je travaille en attendant sur ce qui ne dépend pas du langage.
- **Avec `kotlin`** : je réécris les outils, puis j'écris l'adaptateur ;
  une ADR remplace ADR-0013.
- **Si tu refuses** : je suis ton texte ; l'adaptateur reste python-pytest
  en attendant.
- **Sans réponse** : B-0020 et B-0021 restent en attente, et le squelette
  de l'app avec eux.

## Recommandation

`valider`, un adaptateur Kotlin et les tests Python lancés en plus : la
voie la plus courte vers le squelette de l'app. Les règles perdues touchent
des outils finis. Si tu veux que le socle sache le faire pour tous ses
projets, `socle` est plus propre, au prix d'un délai. Vérifié : le socle ne
lit qu'un adaptateur ; il n'en a pas pour Kotlin. Supposé : qu'un
adaptateur dérivé de celui de Java lise correctement les tests Kotlin. Je
l'éprouverai avant de te le soumettre.

## Réponses possibles

- `valider` — un adaptateur Kotlin et Gradle pour le projet, dont la commande lance aussi les tests Python ; soumis ensuite par une demande.
- `socle` — le moteur du socle apprend à lire plusieurs adaptateurs ; B-0020 attend sa nouvelle version.
- `kotlin` — les outils Python sont réécrits en Kotlin ; un seul adaptateur, Kotlin.
- `refuser` — ton texte dit ce que tu veux à la place.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
