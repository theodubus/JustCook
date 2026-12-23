<!-- socle: couche=backlog zone=publique -->
# T-0025 — La spécification de la vue du stock, de sa correction et de ses questions est approuvée

> statut : fait · origine : D-0056@d6605231 · besoin : B-0036 · lu : backlog@e04638b8 · ref : D-0064

Trois points connus que la spécification doit régler :

- 129 aliments sur 241 n'ont pas de durée au congélateur : leur péremption s'y refuse,
  et l'écran dit quoi à la place (J-2026-12-23-C) ;
- changer l'unité d'un aliment ou d'un produit de l'utilisateur bloquerait ses lots :
  la correction ne doit pas le permettre (ADR-0028) ;
- au plus deux questions par jour, à l'ouverture de l'app (D-0023).

Ce que Théo a tranché (D-0061@e40b8724) : d'abord ce qui périme bientôt, puis le frigo,
le placard et le congélateur ; les paquets d'un même produit sur une ligne ; sans date
estimée, « pas de date », sans alerte, avec la possibilité d'en mettre une.

**Dire ce qu'on a utilisé** : l'idée de toucher un produit, puis « Entamé », « Fini » ou
« Jeté », ne lui suffit pas seule. Il veut trois chemins (D-0062@09ae0598), à imaginer
et à lui proposer :

1. *Un repas fait d'après une recette de l'app* : elle propose elle-même la mise à jour
   du stock. C'est B-0047, en phase 2 ; la spécification dit seulement où ça se
   branchera.
2. *Un repas fait hors de l'app* : elle propose, par exemple en demandant si ce qui
   allait périmer a été mangé ou jeté. Les questions du jour (docs/specs/confiance.md)
   choisissent déjà ces produits ; restent leurs réponses et leur écran. B-0048 y
   ajoute le repas non saisi, en phase 2.
3. *Tout le reste*, même loin de périmer : une déclaration très simple, sans friction.
   Pistes de l'agent, pas encore proposées : cocher plusieurs produits à la suite puis
   valider une fois, les plus utilisés d'abord ; plus tard la voix (B-0033) et le widget
   (B-0037).

## Fait quand

- [x] elle dit le parcours principal, geste par geste, et leur nombre (règle R1)
- [x] elle dit ce que montre un lot sans date connue, et comment toute saisie se corrige ou s'annule
- [x] elle dit les trois chemins de D-0062, les gestes de chacun, et ce qui attend la phase 2
- [x] Théo l'a approuvée par une demande
