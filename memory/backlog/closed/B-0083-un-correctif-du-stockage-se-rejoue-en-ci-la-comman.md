<!-- socle: couche=backlog zone=publique -->
# B-0083 — Un correctif du stockage se rejoue en CI : la commande de l'adaptateur nomme un à un les modules de test, sans app/stockage

> statut : fait · origine : J-2026-12-22-AB · lu : backlog@ae849a21 · ref : D-0052

La CI rejoue le test d'un correctif sur le commit d'avant, où il doit
échouer. Sa commande, dans `.socle/adapters/kotlin.toml`, nomme chaque module de
test ; `app/stockage`, neuf (ADR-0023), n'y est pas. Le test d'un correctif du
stockage n'y tournerait donc pas, et la CI le croirait passé : elle refuserait
le correctif. Rien n'est bloqué tant qu'aucun correctif du stockage n'existe.
Seul Théo approuve un changement de ce fichier, comme pour D-0043.

## Modèle de menace

Le rejeu garde la règle « un correctif livre un test qui échoue sur le code
d'avant ». Ce que la commande nouvelle ne doit pas permettre :

- **Un correctif sans preuve passe.** Une classe mal nommée, ou absente de
  tout module, ne lance aucun test : le rejeu réussit sur le code d'avant, et
  le contrôle refuse le correctif. L'erreur va dans le bon sens.
- **Un autre échec passe pour la preuve.** La pureté du domaine ou une
  migration, rouge sur le code d'avant, ferait échouer le rejeu à la place du
  test. Un rejeu ne lance donc que des tests ; la suite complète garde ces deux
  contrôles.
- **Le filtre coupe les tests ordinaires.** `socle verify` et la CI lancent
  `./gradlew -q test` sans filtre ; une propriété `rejeu.…` oubliée dans un
  `gradle.properties` n'y laisserait tourner qu'une classe, sans rien dire. La
  construction échoue donc si la propriété ne vient pas de la ligne de
  commande.

Hors du modèle : un filtre écrit exprès dans un fichier de build, que la
relecture de la pull request voit, comme aujourd'hui.

## Satisfait quand

- [x] le test d'un correctif de n'importe quel module de l'app se rejoue sur le commit d'avant
- [x] un module de plus ne demande pas de changer l'adaptateur
