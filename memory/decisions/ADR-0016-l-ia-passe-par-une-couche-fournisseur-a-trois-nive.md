<!-- socle: couche=decisions zone=publique -->
# ADR-0016 — L'IA passe par une couche fournisseur à trois niveaux : le téléphone, puis le cloud avec la clé de l'utilisateur, et plus tard un serveur auto-hébergé

> statut : acceptée · date : 2026-11-01 · lu : decisions@026a7606, ADR-0015@7afb5667, D-0028@4a0ff1f0, D-0019@fbecb0ec, B-0060@2c4a9e86, ADR-0010@b61769b9, B-0006@b9ee089f, ADR-0007@1b15041f, ADR-0014@073509b3, B-0070@db7a9365

## Contexte

ADR-0015 retirait tout modèle d'IA auto-hébergé, sur une lecture de la
réponse de Théo à D-0019 que l'agent avait faite pour tout le projet. Théo
l'a corrigée en séance (D-0028) : « le auto hebergé chez soi ou vps,
retablis le, mais en non prioritaire, pour l'instant local ou api ». Son
propre NAS reste réservé aux charges légères (D-0019). Un autre
utilisateur peut avoir chez lui une machine avec une carte graphique, ou
louer un VPS.

## Décision

- Une **tâche d'IA** garde son interface, son schéma JSON et son prompt
  versionnés, partagés par l'app, le serveur et le banc d'essai.
- **Trois niveaux interchangeables**, dans cet ordre de priorité :
  1. sur le téléphone, quand l'appareil en a les capacités ;
  2. chez un fournisseur cloud, avec la clé de l'utilisateur, seulement si
     une clé est mise (ADR-0010) ;
  3. sur un serveur auto-hébergé, chez soi ou sur un VPS, que
     l'utilisateur désigne. Ce niveau est **non prioritaire** : il se livre
     après les phases actives.
- **Pour l'instant**, l'app ne livre que les deux premiers.
- Le choix se fait par tâche, selon les capacités détectées de l'appareil
  et les réglages.
- Une sortie qui ne respecte pas son schéma est rejetée ; une sortie valide
  mène toujours à un écran de validation.
- Les correspondances apprises se résolvent avant tout appel à l'IA.

## Alternatives écartées

- **Deux niveaux seulement** (ADR-0015) : ils fermeraient la porte aux
  utilisateurs qui veulent garder leurs données chez eux sans clé de
  fournisseur.
- **Le serveur auto-hébergé en phase 4**, comme le prévoyait ADR-0007 :
  Théo le veut non prioritaire.

## Conséquences

Remplace ADR-0015. L'IA auto-hébergée revient au backlog après les phases
actives (B-0070), à la place de B-0060. La spécification et l'architecture
la mentionnent comme optionnelle et à venir. Le banc note les sorties de
chaque niveau de la même façon (ADR-0014). Réversible : un niveau s'ajoute
ou se retire derrière la même interface.
