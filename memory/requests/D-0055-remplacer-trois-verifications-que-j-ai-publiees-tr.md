<!-- socle: couche=demandes zone=publique -->
# D-0055 — Remplacer trois vérifications que j'ai publiées trop tôt, et qui figent les données des aliments

> date : 2026-12-23 · origine : T-0017@6d1583c9 · lu : ADR-0025@5375849b, ADR-0027@03c21961, D-0054@1a13438b

## Décision demandée

Autoriser le remplacement de trois tests automatiques écrits ce matin : ils
recopient de vraies données des aliments, et chaque correction de ces données les
ferait échouer.

## Contexte

**Le projet.** JustCook est un assistant de cuisine pour Android : il connaît le
stock de la maison, propose un repas faisable et prépare les courses, pour que
rien ne se perde.

**Le chantier.** Avant ton premier essai, l'app doit connaître les aliments
courants et leur durée de conservation. Tu as approuvé cette liste de 241 aliments
le 22 décembre, en disant que tu signalerais les incohérences à l'usage. Ce matin,
j'ai écrit la partie de l'app qui les charge dans sa base ; elle marche.

**La question.** Un test est un petit programme qui vérifie l'app à chaque
changement. Trois des miens comparent l'app à de vraies valeurs de la liste. Un
relecteur indépendant l'a vu : le jour où tu me diras « les œufs, c'est plutôt dix
jours », ou à l'ajout d'un aliment, un test échouerait, et je devrais te redemander
ton accord. Or je t'avais promis qu'une durée se corrige en une ligne.

La correction est prête. Mais j'ai envoyé la première version sur GitHub par erreur,
avant de la corriger. La règle du projet protège tout test publié : seul ton accord
permet d'en changer le résultat attendu.

**Ce qui change**, test par test :

- `une_base_neuve_porte_chaque_aliment_livre_sous_son_identifiant` exigeait 241
  aliments exactement. Il exige que la liste ne soit pas vide, et vérifie toujours
  que chacun de ses aliments est dans la base.
- `un_aliment_livre_garde_tout_ce_que_son_fichier_en_dit` comparait l'œuf et la
  boisson au soja à leurs vraies valeurs. Il compare, champ par champ, un sirop
  inventé pour le test.
- `un_aliment_livre_sans_duree_quelque_part_ne_prend_pas_celle_de_sa_categorie`
  vérifie toujours que l'app refuse de donner une durée aux anchois au placard. Il
  ne recopie plus les durées des anchois au frigo ni des conserves.

## Éléments cités

- T-0017@6d1583c9 — la tâche qui charge les aliments dans la base de l'app, faite ce matin.
- ADR-0025@5375849b — la décision qui range un aliment par ligne, pour qu'en ajouter un reste facile.
- ADR-0027@03c21961 — la décision qui met la base à jour à chaque ouverture de l'app.
- D-0054@1a13438b — ton accord du 22 décembre sur la liste des aliments et leurs durées.

## Où regarder

- [Les trois tests tels que publiés](https://github.com/theodubus/JustCook/blob/1f0c07ab453a4fbf3a116d6f05bdf854c41674b9/app/stockage/src/androidHostTest/kotlin/org/justcook/stockage/ReferentielTest.kt#L55-L123) :
  à vérifier, si tu le souhaites, le nombre 241 et les durées écrites en dur. La
  réponse ne demande pas de lire ce code.

## Options

- **Remplacer** (`valider`) : aucun effort, c'est écrit. Risque faible : ces tests
  ne diront plus si une vraie durée change, mais un autre contrôle recalcule déjà
  depuis leur source les durées qui en ont une. Réversible.
- **Garder** (`refuser`) : aucun effort maintenant, mais ton accord à chaque
  correction d'une de ces valeurs et à chaque aliment ajouté. Risque : des
  corrections qui traînent. Réversible.

## Conséquences

- **Si tu valides** : le travail de ce matin se fusionne, et une durée se corrige en
  une ligne.
- **Si tu refuses** : je remets les tests d'avant, et le travail se fusionne aussi.
- **Sans réponse** : le chargement des aliments attend, avec ce qui s'y ajoute ; je
  continue la suite à côté.

## Recommandation

Valider. Vérifié : avec les tests corrigés, j'ai ajouté un aliment et changé la durée
de l'œuf, et tout passe ; avec les anciens, le relecteur a vu les deux échouer.
Supposé : que des durées changeront vraiment à l'usage.

## Réponses possibles

- `valider` — les trois tests sont remplacés, et le travail se fusionne.
- `refuser` — les tests d'avant reviennent tels quels.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
