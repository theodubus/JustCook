<!-- socle: couche=demandes zone=publique -->
# D-0066 — Laisser l'agent publier une copie corrigée de sa branche, pour que la pull request 26 puisse entrer dans main

> date : 2026-12-23 · origine : L-0012@e315486f · lu : C-0006@09d07e96, C-0012@1ac475c0

## Décision demandée

M'autoriser à pousser le code du premier essai sur une branche neuve, `claude/premier-essai`,
et à ouvrir puis fusionner sa pull request, qui remplace la 26.

## Contexte

**Le projet.** JustCook est un assistant de cuisine pour Android : il connaît le stock de la
maison, propose un repas faisable et prépare les courses, pour que rien ne se perde.

**Le chantier.** Ton premier essai de l'app, à ton retour, vers le 29 décembre : scanner un
produit, voir ton stock, le corriger. Tout ce code est écrit, relu et testé. Il attend dans
la pull request 26. Le 22 décembre, tu as voulu que je fusionne moi-même mes pull requests,
une fois leurs contrôles verts.

**La question.** Un contrôle de la 26 est rouge, et je ne peux pas le rendre vert sans toi. Le
code n'est pas en cause : c'est la façon dont un des commits est découpé.

Le contrôle rejoue les tests de chaque correctif sur le commit d'avant, pour vérifier qu'ils
y échouent bien à cause du défaut. Dans un correctif du 23 décembre, trois lignes de test
emploient une fonction que ce même correctif venait de changer : sur le commit d'avant, elles
ne compilent pas, et le contrôle ne peut pas juger. Il fallait les mettre dans un commit à
part. Je ne l'ai pas vu avant de pousser, car ce contrôle ne tourne que sur GitHub.

Un commit de plus n'y change rien : le contrôle relit chaque commit de la branche. Il faut
redécouper celui-là, donc soit écraser la branche publiée, ce que tes règles m'interdisent,
soit en publier une autre, ce que ma session ne me permet pas sans ton accord.

## Éléments cités

- L-0012@e315486f — le lot de travail qui a codé la vue du stock, et qui contient ce correctif.
- C-0006@09d07e96 — ta consigne : une seule pull request ouverte à la fois.
- C-0012@1ac475c0 — ta consigne : l'agent fusionne lui-même sa pull request, et ne pousse rien sur main.
- la pull request 26 — celle qui porte tout le code du premier essai, bloquée par ce contrôle.
- la pull request 25 — la précédente, encore ouverte, dont la 26 contient tous les commits.

## Où regarder

- [La pull request 26](https://github.com/theodubus/JustCook/pull/26) : en bas, le contrôle
  « Socle » en échec.
- [Le rapport de ce contrôle](https://github.com/theodubus/JustCook/actions/runs/51409924095/job/158851118805) :
  à la ligne `tests.regression`, le commit et sa raison.

## Options

- **Une branche neuve** (recommandée). Je pousse les mêmes commits, celui-là coupé en deux, et
  j'ouvre une pull request qui remplace la 26. Effort pour toi : fermer la 26, un appui sur
  « Close pull request » ; la 25 se fermera seule. Risque : deux pull requests ouvertes le
  temps des contrôles, contre ta règle habituelle. Réversible : la branche actuelle reste
  intacte.
- **Écraser la branche actuelle.** Le même résultat, en gardant la 26. Mais mes outils me
  refusent cet écrasement même avec ton accord : tu devrais lancer la commande toi-même, sur
  un ordinateur. Irréversible pour l'ancienne version de la branche.
- **Attendre que le socle change**, pour qu'il admette ce cas ou le voie avant l'envoi. Aucun
  effort ici, mais un délai que je ne connais pas. Le défaut est noté dans tous les cas pour
  la session du socle.

## Conséquences

- Si tu valides : je pousse, j'attends les contrôles, je fusionne, et je te dis quand fermer
  la 26. L'app de ton essai part alors de main.
- Si tu refuses : le code reste dans la 26, et tu me dis quelle autre voie prendre.
- Sans réponse : rien ne se perd. L'essai peut même se faire, l'app se construisant depuis la
  branche actuelle ; seul main n'avance pas.

## Recommandation

Valider la branche neuve.

- Vérifié : j'ai préparé cette copie sur ma machine. Son contenu final est identique à celui
  de la 26, sans une ligne d'écart, et tous les contrôles de la CI y passent, dont celui-là.
- Supposé : que GitHub donne le même résultat que ma machine, et que ma session puisse
  fusionner ; une session d'avant s'est vu refuser une fusion.

## Réponses possibles

- `valider` — je publie la branche neuve, j'ouvre sa pull request et je la fusionne une fois ses contrôles verts.
- `refuser` — je ne publie rien, et tu me dis quelle voie prendre.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
