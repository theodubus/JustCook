<!-- socle: couche=actif zone=publique -->
# Chantier actif

Réécrit au fil du travail et borné. Ce qui en sort s'archive dans le journal.

## En cours

- Le code du premier essai est complet : ranger (L-0010), scanner (L-0011), voir et corriger
  son stock (L-0012), relus tous les trois. La pull request 26 les porte.

## Prochaines étapes

- La pull request 26 : la fusionner une fois sa CI verte. Une session d'avant a vu cette
  fusion refusée par la protection de la session cloud : si cela se répète, Théo l'autorise
  ou la fait. La 25, qu'elle contient, se ferme avec elle.
- L-0013 : la clé de signature des versions de développement (T-0041), pour qu'une correction
  n'efface pas le stock, puis la séance du premier essai (T-0042) : mode d'emploi, APK et
  demande (C-0009@f015ca2a). Théo rentre vers le 29 décembre. T-0010 s'y joint ; son app
  d'essai est sur `proto/essai-lecture`, jamais fusionnée.
- À y regarder : le temps d'ouverture (ADR-0027), les gestes (B-0031, B-0032, B-0036), la
  lecture des codes, les vraies réponses d'Open Food Facts, un produit inconnu compté deux
  fois (J-2026-12-23-R), la part des réponses probables que Théo corrige, et ce que la revue
  a écarté (J-2026-12-23-AC).
- B-0017 et B-0074 : Théo envoie tickets et photos ; les masquer, les annoter, les lui
  faire relire avant le commit.
- Une session neuve lance `app/preparer-machine.sh` avant son premier push.
