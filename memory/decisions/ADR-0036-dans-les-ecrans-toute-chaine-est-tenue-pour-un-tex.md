<!-- socle: couche=decisions zone=publique -->
# ADR-0036 — Dans les écrans, toute chaîne est tenue pour un texte affiché, et refusée, sauf celles qu'une liste nomme

> statut : acceptée · date : 2026-12-23 · lu : decisions@ec894a75, ADR-0011@a5309d35, ADR-0018@3f131915, ADR-0033@6482f098, B-0079@f7d005c8

## Contexte

ADR-0011 veut que tout texte affiché vienne du catalogue, et que la CI refuse les autres.
Rien ne le vérifiait (B-0079) : l'outil d'Android ne regarde que ses fichiers XML, pas
Compose. Un texte affiché n'a pas de forme à lui. Il arrive à l'écran par `Text`, par une
description que lit un lecteur d'écran, ou par une fonction de l'app, comme le titre d'un
bloc de l'accueil. Et un écran contient d'autres chaînes : des clés, des adresses, une
langue, le tracé des dessins.

Des 21 fichiers des deux modules qui affichent, six seulement portent une chaîne qui n'est
ni un texte, ni vide, ni un dessin ; aucun n'écrivait un texte en dur.

## Décision

- **Toute chaîne est tenue pour un texte, et refusée**, dès qu'un signe visible s'y écrit
  hors des gabarits. Un caractère seul (`'·'`) compte aussi, comme une ponctuation entre
  deux valeurs : « $nom, $marque » ne s'écrit pas pareil dans toutes les langues.
- **Ce qui n'est pas un texte se nomme** dans une liste, `PAS_DES_TEXTES`, au mot près et
  pour un seul fichier. Une exception qui ne sert plus fait échouer le contrôle.
- **Dans `Dessins.kt` seul**, le nom donné à `dessin(…)` et un tracé passent d'eux-mêmes :
  rien ne les affiche ni ne les lit.
- **Le contrôle est un test**, `TextesEnDurTest`, dans `app/ecrans`. `./gradlew test` le
  lance, donc la CI. Il lit le code Kotlin principal d'`app/ecrans` et d'`app/android`, qui
  montre la caméra (ADR-0033), sans les commentaires.

## Modèle de menace

La garde vise l'oubli : un texte écrit dans l'écran, le temps d'un essai, et qui y reste.
Elle ne résiste pas à qui veut la passer. Elle ne voit pas :

- un texte qui vient d'un autre module, ou d'un message d'erreur : `Text(erreur.message)` ;
- une valeur montrée telle quelle, « $emplacement » ou `etat.name`, et ce que `joinToString()`
  met entre deux valeurs quand on ne lui dit rien ;
- un texte en dur dans un fichier XML d'`app/android` : l'analyse d'Android, que lance la CI,
  avertit pour un écran sans échouer, et ne dit rien pour le manifeste. Aucun écran n'est en
  XML, et le nom de l'app vient déjà d'un catalogue ;
- le code propre aux versions de développement, s'il en venait un ;
- un texte ajouté à la liste des exceptions, ou une exception affichée dans son fichier ;
- le nom d'un dessin, si un écran se mettait à l'afficher ;
- ce que dit le catalogue : une faute, ou un texte qu'une autre langue n'a pas.

La relecture en juge.

## Alternatives écartées

- **Chercher les appels qui affichent**, `Text("…")` ou `contentDescription = "…"` : un texte
  passé par une variable ou par une fonction de l'app y échappe, et chaque composant nouveau
  demanderait sa ligne.
- **Un commentaire sur la ligne, qui excuse la chaîne** : les exceptions se disperseraient ;
  la liste se relit d'un coup d'œil.
- **Une tâche Gradle, comme `verifierPurete`** : lire du Kotlin demande une soixantaine de
  lignes, qu'un test éprouve mieux qu'un fichier de construction.
- **Une règle dans un outil d'analyse du code** : une dépendance de plus, et la même
  question à trancher. Non essayé.

## Conséquences

- Une clé, une adresse ou le message d'une erreur, écrits dans un écran, demandent une ligne
  dans la liste : le message d'échec le dit.
- Une chaîne à plusieurs « $ » (`$$"…"`) ne se lit pas : le contrôle échoue et demande de
  l'écrire autrement.
- Un module de plus qui affiche s'ajoute aux sources lues, dans le test et dans la
  construction d'`app/ecrans`.
- Réversible : un fichier de test à retirer.
