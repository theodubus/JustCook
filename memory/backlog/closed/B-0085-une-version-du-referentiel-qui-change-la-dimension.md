<!-- socle: couche=backlog zone=publique -->
# B-0085 — Une version du référentiel qui change la dimension d'un aliment ne rend jamais incalculable le stock de ses lots

> statut : fait · origine : J-2026-12-23-A · lu : backlog@fdd719bc · ref : ce commit

Vu par la revue du lot L-0007, par un essai : un lot précis de 300 g, puis une
version du référentiel qui passe son aliment de `masse` à `piece`. Le stock se
refuse (`unite-incompatible`). Un ajustement à 2 pièces s'écrit pourtant, et le
journal, qui mêle alors deux unités, ne se calcule plus jamais, même si la
version suivante revient en arrière : un mouvement ne se réécrit pas.

Rien n'est touché aujourd'hui : aucune version ne change une dimension, et aucun
appareil n'a de lots. À régler avant le premier essai (B-0082). Un cas voisin se
répare seul : un aliment qui perd son conditionnement type fait refuser ses lots
en niveau, jusqu'à ce qu'il le retrouve.

## Satisfait quand

- [x] aucune version du référentiel ne rend incalculable le stock d'un lot déjà saisi
- [x] un ajustement ne s'écrit pas s'il laisse le journal incalculable
