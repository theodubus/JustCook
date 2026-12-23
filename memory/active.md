<!-- socle: couche=actif zone=publique -->
# Chantier actif

Réécrit au fil du travail et borné. Ce qui en sort s'archive dans le journal.

## En cours

- L-0012, la vue du stock : tout est codé, et la suite de tests passe. Reste sa revue. Ses
  cinq commits, pas encore relus, sont dans `passation/L-0012.patch` : `git am`, puis
  retirer le dossier. Théo a laissé changer les quatre tests (D-0065).

## Prochaines étapes

- L-0012 : la mutation du domaine (plafonds à zéro), l'APK, la revue par un relecteur sans
  contexte, clore le lot, pousser, corriger le titre de la pull request 26, puis la fusionner
  une fois sa CI verte. La session d'avant a vu cette fusion refusée par la protection de la
  session cloud : si cela se répète, Théo l'autorise ou la fait.
- T-0010 : une fois rentré, vers le 29 décembre, Théo lance l'app d'essai
  (`proto/essai-lecture`, jamais fusionnée) et colle son relevé (B-0082).
- Au premier essai : le temps d'ouverture (ADR-0027), les gestes (B-0031, B-0032, B-0036),
  la lecture des codes, les vraies réponses d'Open Food Facts, un produit inconnu compté
  deux fois (J-2026-12-23-R), et la part des réponses probables que Théo corrige.
- B-0017 et B-0074 : Théo envoie tickets et photos ; les masquer, les annoter, les lui
  faire relire avant le commit.
- Une session neuve lance `app/preparer-machine.sh` avant son premier push.
