<!-- socle: couche=backlog zone=publique -->
# L-0012 — Lot de la vue du stock : les règles, l'écriture, l'accueil, l'écran « Ce qu'il reste »

> statut : fait · origine : D-0064@29e13595 · après : T-0034, T-0035, T-0036, T-0037, T-0038 · lu : backlog@a0b38237 · utilisation-début : 77 % @ 2026-12-23T17:50:00Z, 35 % @ 2026-12-27T20:00:00Z · ref : ce commit · utilisation-fin : 16 % @ 2026-12-23T22:50:00Z, 40 % @ 2026-12-27T20:00:00Z

Le code de la vue du stock (B-0036), dont la spécification est approuvée : le dernier écran
du premier essai (JA-0006). Du domaine à l'écran, chaque tâche s'appuie sur celle d'avant,
une par commit.

## Revues

### Passe 1 — 2026-12-23

Commits : c4569bf..c1f7064
- Bloquant : un nombre puis une date réglés dans la même seconde : le premier se perdait sans un mot.
- Bloquant : « Annuler », sous le message, plantait quand l'ajout du paquet venait d'être annulé dans son histoire.
- Bloquant : changer d'aliment perdait ce qui dépassait la quantité rangée, et l'annuler ne le rendait pas.
- Bloquant : un avocat, puis un filet de trois, s'affichaient « ×2 » au lieu de 4.
- Ouvre : rien
