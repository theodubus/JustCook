<!-- socle: couche=backlog zone=publique -->
# B-0084 — Rétablir les contrôles de GitHub Actions, arrêtés par la facturation du compte

> statut : fait · origine : J-2026-12-22-AL · pour : humain · lu : backlog@dcd76ded · ref : J-2026-12-23-A

Le 22 décembre à 20 h 54 UTC, GitHub n'a pas lancé les contrôles de `main`,
après la fusion de la pull request 21. Son message : « The job was not started
because recent account payments have failed or your spending limit needs to be
increased. » Le réglage est au compte de Théo, sur
<https://github.com/settings/billing>. Tant qu'il dure, aucune pull request n'a
de CI, et l'agent n'en fusionne aucune ; le travail et ses contrôles locaux
continuent.

Deux voies, au choix de Théo : régler la facturation, ou rendre le dépôt public
(B-0065), où ces machines sont gratuites. La seconde suffit si le forfait est
épuisé ; si c'est un paiement refusé, rien ne l'établit.

## Satisfait quand

- [x] les contrôles de la dernière tête de `main` se lancent et sont verts
