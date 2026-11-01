<!-- socle: couche=demandes zone=publique -->
# D-0027 — Choisir où la recherche de recettes en ligne cherche

> date : 2026-11-01 · origine : D-0022@d0b0265c · lu : B-0010@af9fbc5f, B-0043@eda363fa, ADR-0009@fbe494c5, D-0020@01f81f81, J-2026-11-01-C@9942b57e

## Décision demandée

Choisir où l'app cherche des recettes en ligne pour la requête du soir :
toute page qui publie sa recette en données structurées, une liste fermée
de sites, ou nulle part.

## Contexte

Elle remplace D-0022, que j'ai retirée : elle te demandait « les sites où
tu trouves déjà tes recettes ». C'est contraire à ta consigne du 1er novembre :
l'outil sera publié, il doit convenir à tout le monde.

En phase 2, la requête du soir puise à trois sources : les favoris de
l'utilisateur, une recherche en ligne, une recette générée. La recherche
en ligne lit des pages de recettes. La plupart publient leur recette en
données structurées, un format standard qui se lit sans IA ; l'IA ne sert
qu'en secours pour les autres (ADR-0009).

La question porte sur le périmètre de cette recherche, le même pour tout
le monde. On peut lire toute page à données structurées. On peut s'en
tenir à une liste de sites tenue par le projet. On peut aussi ne pas
chercher en ligne du tout. Comme pour les enseignes (D-0020), le français
vient d'abord, d'autres langues plus tard. Dans les deux premiers cas,
chaque utilisateur pourrait mettre des sites en tête ou en exclure dans
ses réglages.

## Éléments cités

- D-0022@d0b0265c — la demande retirée que celle-ci remplace, réglée sur tes habitudes.
- B-0010@af9fbc5f — le sujet qui tient les questions ouvertes du cadrage ; celle-ci en est la cinquième, reformulée.
- B-0043@eda363fa — la recherche de recettes en ligne, en phase 2, qui attend cette réponse.
- ADR-0009@fbe494c5 — la décision : les données structurées de la page d'abord, l'IA en secours, chaque service externe optionnel.
- D-0020@01f81f81 — ta réponse sur les enseignes : le français d'abord, d'autres pays plus tard.
- J-2026-11-01-C@9942b57e — ta consigne : l'outil doit convenir à tout le monde, pas à tes habitudes.

## Où regarder

- [La recherche de recettes en ligne](https://github.com/theodubus/JustCook/blob/832c66a655cc08bbd528c005943613c2705f469d/memory/backlog/B-0043-livrer-la-recherche-de-recettes-en-ligne.md) :
  ce qu'elle livre en phase 2.

## Options

- **Toute page à données structurées** (`valider`)
  - Effort : nul de ton côté.
  - Risque : des recettes de qualité inégale, que le score et les favoris
    compensent.
  - Réversible.
- **Une liste fermée de sites français connus**, tenue dans le projet
  (`liste-fermee`)
  - Effort : une liste à tenir à jour.
  - Risque : moins de propositions faisables avec le stock.
  - Réversible.
- **Pas de recherche en ligne** (`refuser`) : deux sources au lieu de
  trois, ce qui change la spécification. Risque : moins de variété.

## Conséquences

- Si tu valides : la recherche lit toute page en français qui publie sa
  recette en données structurées ; les réglages permettent de préférer ou
  d'exclure des sites.
- Avec la liste fermée : elle ne lit que ces sites, plus ceux que
  l'utilisateur ajoute.
- Si tu refuses : la recherche en ligne sort du backlog, et la
  spécification passe à deux sources par une demande.
- Sans réponse : rien ne change avant la phase 2, mais B-0010 ne se clôt
  pas.

## Recommandation

Toute page à données structurées. Vérifié : l'import par données
structurées n'a pas besoin d'IA. Supposé : que la plupart des sites
français de recettes publient ces données, comme le dit le cadrage.

## Réponses possibles

- `valider` — toute page à données structurées, en français d'abord ; préférences de sites dans les réglages.
- `liste-fermee` — seulement une liste de sites français connus, tenue dans le projet, que l'utilisateur peut compléter.
- `refuser` — pas de recherche en ligne : favoris et recette générée seulement.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
