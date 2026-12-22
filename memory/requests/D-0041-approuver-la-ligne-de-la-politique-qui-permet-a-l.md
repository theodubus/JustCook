<!-- socle: couche=demandes zone=publique -->
# D-0041 — Approuver la ligne de la politique qui permet à l'agent de fusionner sa pull request

> date : 2026-12-22 · origine : B-0077@b5d36578 · lu : D-0040@d614d2f4, C-0012@1ac475c0

## Décision demandée

Approuver la ligne que tu as écrite dans la politique, telle quelle : elle
permet à l'agent de fusionner ses propres pull requests.

## Contexte

**Le projet.** JustCook est un assistant de cuisine open source, pour
Android d'abord : il connaît le stock, propose vite un repas faisable et
organise les courses pour que rien ne se perde.

**Le chantier.** Le socle, l'outil qui tient la mémoire et les garde-fous du
dépôt, refuse à l'agent les actions externes, dont la fusion d'une pull
request. Le 22 décembre, tu as demandé que l'agent puisse fusionner
lui-même, et tu as posé la ligne sur une branche à toi.

**La question.** La politique est un fichier protégé : la CI refuse tout
changement qu'une demande validée ne cite pas avec son empreinte, même quand
c'est toi qui l'as écrit. Cette demande le cite ; ta réponse la débloque.

Ta branche ne change qu'une ligne d'un seul fichier : un exemple en
commentaire devient la liste des actions refusées à l'agent, celle du socle
moins la fusion. Supprimer un fichier par l'API de GitHub, créer ou copier un
dépôt, publier une version, pousser des fichiers par l'API ou armer une
fusion automatique restent refusés, comme le push forcé et le push sur
`main`, que d'autres règles arrêtent.

## Éléments cités

- `.socle/policy.toml` sha256:0d90b57cd908d1c1
- B-0077@b5d36578 — le besoin qui donne la procédure que tu as suivie, et ce que l'agent fait ensuite.
- D-0040@d614d2f4 — ta parole du 22 décembre : l'agent doit pouvoir fusionner lui-même.
- C-0012@1ac475c0 — la consigne qui en découle : fusionner sa pull request, ne rien pousser sur main.

## Où regarder

- [Ton commit](https://github.com/theodubus/JustCook/commit/0fcb0e7aae23e97c57b2d8cfdbf3f9d0b4194007) :
  la seule ligne changée, à comparer à celle de la procédure.

## Options

1. **Approuver** (`valider`). Effort : aucun pour toi. Risque : une fusion
   se fait sans que tu l'aies relue ; elle exige la CI verte, la revue du lot
   et aucune demande en attente sur son contenu. Réversible : retirer la
   ligne rend la fusion à toi seul, et une fusion s'annule par un commit
   inverse.
2. **Garder la fusion pour toi** (`refuser`). Effort : fusionner chaque pull
   request à la main. Risque : aucun de plus qu'aujourd'hui.

## Conséquences

- **Si tu valides** : l'agent intègre ta branche à la sienne, attend la CI,
  puis fusionne la pull request ouverte, celle du backlog corrigé.
- **Si tu refuses** : ta branche n'est pas intégrée, et tu fusionnes
  toi-même.
- **Sans réponse** : de même, en attendant.

## Recommandation

Valider : c'est ce que tu as demandé, et la ligne est la bonne.

Vérifié : ta ligne est identique à celle de la procédure, rien d'autre ne
change dans ta branche, et la règle du socle, essayée sur cette ligne, permet
la fusion et garde les autres refus. Supposé : que GitHub accepte la fusion
faite par l'agent ; la première le dira.

## Réponses possibles

- `valider` — la ligne entre dans le projet, et l'agent fusionne ses pull requests.
- `refuser` — la politique ne change pas, et tu continues de fusionner.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
