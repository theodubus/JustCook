<!-- socle: couche=decisions zone=publique -->
# ADR-0023 — Le stockage local est une base SQLite écrite par SQLDelight, dans un module à part, qui refuse elle-même de changer un mouvement

> statut : acceptée · date : 2026-12-22 · lu : decisions@4f6562ce, ADR-0002@166276b1, ADR-0004@314ec5d3, ADR-0010@7dba7a42, ADR-0017@a80e67cf, ADR-0018@3f131915, ADR-0021@58fbf5ef, T-0011@1c7fd4f0, B-0007@429aaf6a, B-0027@90f71a49, B-0029@0fcb1076

## Contexte

Le journal et les entités doivent survivre à la fermeture de l'app, puis à ses
mises à jour (B-0029). Le cadrage recommandait SQLite. Restait à choisir ce qui
l'écrit, et où : l'app tourne dès Android 8, dont le SQLite est ancien, et le
code commun doit pouvoir passer sur iOS (ADR-0017). Un journal ne se réécrit
pas (ADR-0004) : une écriture fausse y reste pour toujours.

## Décision

- **SQLDelight 2.4.1**, sur le SQLite du téléphone. Le schéma et les requêtes
  s'écrivent en SQL ; le compilateur les vérifie contre SQLite 3.18, que même
  Android 8 comprend.
- **Un module `app/stockage`**, entre le domaine et les écrans : il voit le
  domaine, qui ne le voit pas. Les entités de la phase 0 sont des valeurs du
  domaine (`Entites.kt`), que les règles liront aussi.
- **La base refuse elle-même** de modifier, de retirer ou de remplacer un
  mouvement, par trois déclencheurs : aucun code ne peut l'oublier. Deux
  mouvements de même identifiant ne peuvent donc pas coexister.
- **Un mouvement que la règle du stock refuserait ne s'écrit pas**, et
  l'appelant reçoit son refus. Sans cela, une annulation sans cible rendrait le
  stock d'un lot incalculable à jamais, puisqu'elle ne s'annule pas.
- **Une entité s'écrit en entier**, et une suppression date sa ligne. Listes
  et quantités sont du JSON dans une colonne, sous la forme du modèle de
  données : aucune requête n'a besoin d'y chercher.
- **L'identité de l'appareil** est une table d'une ligne : son identifiant, et
  le membre qui s'en sert. Le premier appel la crée, avec un foyer d'une
  personne et d'un couvert.
- **Chaque version du schéma se fige deux fois** : sa structure
  (`databases/1.db`), que la construction compare au schéma, et une base
  remplie (`base-v1.sql`), que les tests ouvrent avec le schéma d'après.
- **Une base abîmée ne s'efface pas**, ce qu'Android fait par défaut :
  l'ouverture échoue, et le fichier reste.
- **kotlinx-datetime entre dans le domaine**, seule bibliothèque admise en plus
  de celle de Kotlin, comme ADR-0018 le prévoit : une péremption est une date
  civile, et sa règle reçoit un fuseau (B-0027).

## Modèle de menace

Deux gardes changent ; toutes deux visent l'oubli, pas un code écrit exprès.

- **La pureté du domaine**, élargie à kotlinx-datetime. Elle arrête toute
  autre dépendance, et la lecture du système par son nom : la plateforme,
  l'horloge, et désormais le fuseau du téléphone et un identifiant tiré. Elle
  laisse passer une lecture sous un autre nom, comme un hasard ou un
  chronomètre de la bibliothèque standard : la relecture en juge.
- **Le journal en ajout seul**. La base arrête une modification, un retrait et
  un remplacement par le même identifiant. Elle laisse passer un remplacement
  par le numéro de ligne interne de SQLite, et l'effacement du fichier ou de la
  table.

## Alternatives écartées

- **Room**, de Google : les déclencheurs s'y ajoutent à la main, hors du
  schéma qu'il vérifie, et il demande un générateur de plus (KSP).
- **Un SQLite embarqué dans l'app** : la même version partout, mais un binaire
  de plus par type de processeur, pour des requêtes simples.
- **Des fichiers JSON** : ni transaction ni refus par la base.

## Conséquences

- Changer le schéma demande une migration (`.sqm`), son `.db` et sa base
  remplie ; sans la migration, la construction échoue.
- Une restriction se vérifie à l'écriture, pas seulement au calcul : la
  synchronisation (B-0007), qui recevra des mouvements d'ailleurs, devra dire
  quoi faire de ceux qu'un lot refuse.
- Réversible : la base est un fichier SQLite ordinaire, que Room ou un autre
  outil relirait ; seul ce module en dépend.
