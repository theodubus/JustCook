<!-- socle: couche=demandes zone=publique -->
# D-0043 — Adapter la copie Kotlin de l'adaptateur du socle à l'app : la mutation du domaine et le rejeu d'un correctif

> date : 2026-12-22 · origine : T-0004@1264974f · lu : B-0020@fb9cdc47, D-0036@46a43901, ADR-0018@3f131915

## Décision demandée

Approuver la copie Kotlin de l'adaptateur du socle, adaptée à l'app, et
faire le seul geste qui te revient pour la poser : supprimer la copie
actuelle, depuis GitHub.

## Contexte

**Le projet.** JustCook est un assistant de cuisine open source, pour
Android d'abord : il connaît le stock, propose vite un repas faisable et
organise les courses pour que rien ne se perde.

**Le chantier.** Le squelette de l'app vient d'être écrit en Kotlin : une app
Android presque vide, qui démarre et se teste sans téléphone, et un module à
part pour les règles, le « domaine ». Il ne lui manque que cette demande. Le
22 décembre, tu as choisi que le socle, l'outil qui tient les garde-fous du
dépôt, juge à la fois le Python des outils et le Kotlin de l'app.

**La question.** Pour chaque langage, le socle lit un fichier protégé,
l'« adaptateur », qui lui dit comment lancer les tests. Celui de Kotlin est
encore le modèle général, écrit pour un projet d'une autre forme. Deux de ses
réglages ne marchent pas sur ton app, et toi seul peux changer ce fichier.

Ce que je propose de changer, trois réglages et leurs commentaires :

| Réglage | Aujourd'hui | Proposé |
| --- | --- | --- |
| Les fichiers mesurés par la mutation | l'activité Android, que l'outil ne sait pas mesurer ; pas les règles | les règles du domaine, elles seules |
| La commande qui rejoue un test sur le code d'avant | échoue toujours : la tâche `test` refuse l'option `--tests` | une tâche de test par module, qui l'accepte |
| Un fichier prêté à ce rejeu | aucun | `local.properties`, le chemin du kit Android sur la machine |

La **mutation** abîme le code exprès, une ligne à la fois, et regarde si un
test s'en aperçoit : c'est ce qui dit que les règles sont vraiment vérifiées.
Le **rejeu** prouve qu'une correction de bogue vient avec un test qui
attrape ce bogue. Sans ces réglages, les règles de la phase 1 ne seraient pas
mesurées, et la première correction de bogue en Kotlin serait refusée.

Le reste du fichier ne change pas : la compilation et les tests de l'app
passent déjà par lui.

## Éléments cités

- `.socle/adapters/kotlin.toml` sha256:27a2e311f153cfbb
- `.socle/engine.lock` sha256:f3a494978dc6fa7d
- T-0004@1264974f — la tâche : adapter les commandes Gradle du socle à l'organisation de l'app.
- B-0020@fb9cdc47 — le besoin que sert cette tâche : que le socle sache juger le langage de l'app.
- D-0036@46a43901 — ta réponse du 22 décembre : un socle à plusieurs adaptateurs, Python et Kotlin.
- ADR-0018@3f131915 — la décision : l'app en trois modules, le domaine, les écrans et l'app Android.
- `mutation.caps."app/android/src/main/kotlin/org/justcook/android/ActivitePrincipale.kt"` — la ligne des garde-fous que je retirerai : l'activité y attend une mesure qui ne viendra pas. Ce fichier ne fait qu'ouvrir l'app, et un test la lance.

Le second fichier est le registre du socle : l'installeur y ajoute une ligne,
l'empreinte du premier.

## Où regarder

- [Le fichier proposé](https://github.com/theodubus/JustCook/blob/00ca5bc8ff7dcf446ebd45c34ff2e7576b81b8ae/app/adaptateur/kotlin.toml) :
  cherche « JustCook », « Le domaine seul » et « n'accepte pas » pour voir
  les trois endroits changés.
- [Le fichier actuel](https://github.com/theodubus/JustCook/blob/00ca5bc8ff7dcf446ebd45c34ff2e7576b81b8ae/.socle/adapters/kotlin.toml),
  pour comparer.

## Options

1. **Approuver et supprimer la copie actuelle** (`valider`). Ton effort :
   deux minutes.
   - Ouvre [la page de suppression](https://github.com/theodubus/JustCook/delete/main/.socle/adapters/kotlin.toml),
     touche « Commit changes », garde « Create a new branch », valide ; pas
     besoin d'ouvrir de pull request.
   - Réponds `valider` dans la conversation.
   - Je reprends ta branche, et l'installeur du socle pose le fichier
     proposé ; la CI refuse tout autre contenu que celui que tu approuves.
   - Risque : faible ; un réglage faux se verrait en CI. Réversible : par une
     autre demande.
2. **Garder le modèle général** (`refuser`). Effort : aucun. Risque : les
   règles de l'app échappent à la mesure, et une correction de bogue en
   Kotlin attendra ton accord à chaque fois. Réversible : la demande peut se
   reposer.

## Conséquences

- **Si tu valides** : je pose le fichier, je retire la ligne des garde-fous,
  la mutation mesure les règles dès la première écrite, et le squelette de
  l'app est fini.
- **Si tu refuses** : l'app se construit et se teste quand même ; dis-moi ce
  que tu veux à la place pour la mutation et le rejeu.
- **Sans réponse** : de même. Rien d'urgent avant la première règle de la
  phase 1.

## Recommandation

`valider`.

Vérifié : la commande actuelle échoue sur le projet, la proposée y rejoue un
test seul ; la mutation, essayée sur deux fonctions d'essai, a trouvé les
deux trous laissés exprès dans leurs tests ; la pose, répétée dans une copie
du dépôt après suppression du fichier, donne les deux empreintes citées et ne
change rien d'autre. Supposé : que GitHub te propose bien une branche à toi,
`main` refusant l'écriture directe.

## Réponses possibles

- `valider` — l'agent pose le fichier proposé, une fois la copie actuelle supprimée par toi, et retire la ligne des garde-fous.
- `refuser` — le modèle général reste ; ton texte dit ce que tu veux à la place.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
