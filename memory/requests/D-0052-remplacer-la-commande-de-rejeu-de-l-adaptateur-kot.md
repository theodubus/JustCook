<!-- socle: couche=demandes zone=publique -->
# D-0052 — Remplacer la commande de rejeu de l'adaptateur Kotlin, pour qu'un correctif de n'importe quel module de l'app se prouve en CI

> date : 2026-12-22 · origine : T-0013@620f611a · lu : B-0083@ae164bf4, D-0043@47f6579d, ADR-0023@545b1ea2

## Décision demandée

Approuver une commande plus simple dans un fichier protégé du socle, et
faire le seul geste qui te revient pour la poser : supprimer la version
actuelle de ce fichier, depuis GitHub.

## Contexte

**Le projet.** JustCook est un assistant de cuisine open source, pour
Android d'abord : il connaît le stock, propose vite un repas faisable et
organise les courses pour que rien ne se perde.

**Le chantier.** L'app se construit par parties, les « modules » : les règles,
les écrans, l'app Android et, depuis aujourd'hui, le stockage, qui garde le
stock sur le téléphone. La prochaine étape est le premier essai sur ton
téléphone : scanner un produit, voir son stock, le corriger. Le 22 décembre,
tu as approuvé la version de ce fichier faite pour les trois premiers modules.

**La question.** Quand je corrige un bogue, la CI relance le test de la
correction sur le code d'avant, où il doit échouer : c'est la preuve que le
test attrape bien le bogue. On appelle cela le « rejeu ». Un fichier protégé,
l'« adaptateur Kotlin », lui donne la commande à lancer, qui nomme les modules
un à un. Le stockage n'y est pas : une correction du stockage serait donc
refusée, même juste. Toi seul peux changer ce fichier.

Ce que je propose de changer, deux réglages et leurs commentaires :

| Réglage | Aujourd'hui | Proposé |
| --- | --- | --- |
| La commande du rejeu | nomme trois modules, un par un | la commande qui lance déjà tous les tests de l'app |
| Comment elle vise un test | une option que cette commande refuse | une propriété, `-Prejeu.<nom du test>`, que le projet lit pour tous les modules |

Un module ajouté plus tard ne demandera plus de changer ce fichier. Aucun
contrôle n'est assoupli, et le reste du fichier ne bouge pas.

## Éléments cités

- `.socle/adapters/kotlin.toml` sha256:eb355f53d9e3511e
- `.socle/engine.lock` sha256:d94077bfa63b34d1
- T-0013@620f611a — la tâche : une commande de rejeu qui couvre tous les modules sans les nommer, et cette demande.
- B-0083@ae164bf4 — le besoin : qu'une correction du stockage puisse se prouver en CI.
- D-0043@47f6579d — ta réponse du 22 décembre : la version actuelle de ce fichier, posée par le même geste.
- ADR-0023@545b1ea2 — la décision : le stockage de l'app, une base sur le téléphone, dans un module à part.

Le second fichier est le registre du socle : l'installeur en retire une
ligne, l'empreinte de l'ancienne version du premier.

## Où regarder

- [Le fichier proposé](https://github.com/theodubus/JustCook/blob/92131493354acbeca52504778aafbca9c23d56e9/app/adaptateur/kotlin.toml) :
  cherche « rejeu », pour voir les deux réglages changés.
- [Le fichier actuel](https://github.com/theodubus/JustCook/blob/92131493354acbeca52504778aafbca9c23d56e9/.socle/adapters/kotlin.toml),
  pour comparer.

## Options

1. **Approuver et supprimer la version actuelle** (`valider`). Ton effort :
   deux minutes.
   - Ouvre [la page de suppression](https://github.com/theodubus/JustCook/delete/main/.socle/adapters/kotlin.toml),
     touche « Commit changes », garde « Create a new branch », valide ; pas
     besoin d'ouvrir de pull request.
   - Réponds `valider` dans la conversation.
   - Je reprends ta branche, et l'installeur du socle pose le fichier
     proposé ; la CI refuse tout autre contenu que celui que tu approuves.
   - Risque : faible ; un réglage faux se verrait au premier rejeu.
     Réversible : par une autre demande.
2. **Garder la commande actuelle** (`refuser`). Effort : aucun. Risque : la
   première correction du stockage sera refusée par la CI, et demandera ton
   accord. Réversible : la demande peut se reposer.

## Conséquences

- **Si tu valides** : je pose le fichier, et une correction de n'importe quel
  module se prouve en CI.
- **Si tu refuses** : rien ne change ; dis-moi ce que tu veux à la place.
- **Sans réponse** : de même. Rien n'est bloqué tant qu'aucun bogue du
  stockage n'est à corriger.

## Recommandation

`valider`.

Vérifié : la commande proposée lance le test demandé, et lui seul, dans
chacun des quatre modules ; rejouée par le code même du socle, elle échoue sur
un test du stockage cassé exprès et passe sur le code sain ; un autre contrôle
en échec ne passe pas pour la preuve attendue, défaut trouvé par une relecture
et corrigé dans le projet, pas dans ce fichier ; la pose, répétée
dans une copie du dépôt après suppression du fichier, donne les deux
empreintes citées. Supposé : que GitHub te propose bien une branche à toi,
comme la dernière fois.

## Réponses possibles

- `valider` — l'agent pose le fichier proposé, une fois la version actuelle supprimée par toi.
- `refuser` — la commande actuelle reste ; ton texte dit ce que tu veux à la place.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
