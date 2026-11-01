<!-- socle: couche=decisions zone=publique -->
# ADR-0007 — L'IA passe par une couche fournisseur à trois niveaux, et chaque sortie est un JSON strict validé par l'utilisateur

> statut : remplacée · remplacée-par : ADR-0015 · date : 2026-10-31 · lu : decisions@8cf676d1, F-0009@1666f279, F-0010@427f48d2, ADR-0008@029ffa9c, ADR-0012@efaed242

## Contexte

L'IA locale suffit à certaines tâches et pas à d'autres, et les téléphones
diffèrent (F-0009). Le cadrage veut le local par défaut, un serveur
personnel ou une clé de l'utilisateur en renfort, et une IA cantonnée à
percevoir et à créer (F-0010). Une sortie libre de modèle n'est pas fiable
à brancher sur un stock.

## Décision

- Une **tâche d'IA** a une interface, un schéma JSON et un prompt
  versionnés, partagés par l'app, le serveur et le banc d'essai : commande
  vocale, ticket, photo de produits, import de recette, requête du soir,
  recette générée.
- Trois **niveaux interchangeables** : sur le téléphone, sur le serveur
  personnel, chez un fournisseur cloud avec la clé de l'utilisateur. Le
  choix se fait par tâche, selon les capacités détectées de l'appareil et
  les réglages ; le local d'abord, le cloud seulement si une clé est mise.
- Une sortie qui ne respecte pas son schéma est rejetée ; une sortie valide
  mène toujours à un écran de validation.
- Les **correspondances apprises** (un libellé de ticket vers un aliment,
  par enseigne) se résolvent avant tout appel à l'IA.

## Alternatives écartées

- **Un seul fournisseur** : trop faible sur un téléphone moyen, ou contraire
  à la vie privée.
- **Du texte libre** : non vérifiable.

## Conséquences

Chaque fournisseur se compare sur le même banc (ADR-0008). Le modèle
embarqué précis se choisit au prototype (ADR-0012). Réversible : un niveau
se retire ou s'ajoute derrière l'interface.
