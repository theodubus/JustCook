<!-- socle: couche=demandes zone=publique -->
# D-0022 — Choisir les sources de recettes en ligne à privilégier

> date : 2026-10-31 · retirée : formulée selon les habitudes de Théo, contre sa consigne que l'outil convienne à tout le monde, donnée le 1er novembre · origine : D-0011@d414b67e · lu : B-0010@413d83a6, B-0043@eda363fa, ADR-0009@fbe494c5, B-0016@ea0d0e6e

## Décision demandée

Choisir les sources de recettes en ligne que la recherche de la phase 2
privilégie : une liste fermée de sites, ou toute page qui publie sa recette
en données structurées, tes sites préférés en tête.

## Contexte

C'est la cinquième question ouverte du cadrage. Elle remplace D-0011,
retirée sur ta consigne de demander chaque point au moment où il sert : ce
moment est venu. Le banc d'essai de l'IA est prêt (B-0016), et le sujet qui
tient les six questions (B-0010) démarre ; les prototypes du framework et
le corpus du banc attendent ses réponses. En phase 2, la requête du soir
puise à trois sources : tes favoris, une recherche en ligne, une recette
générée. La recherche en ligne lit les pages de recettes ; la plupart
publient leur recette en données structurées (un format standard, lisible
sans IA), et l'IA ne sert qu'en secours pour les autres. Ta réponse dit où
chercher d'abord : par exemple, les sites français où tu trouves déjà tes
recettes. Une liste fermée donne des résultats plus prévisibles ; une liste
ouverte, plus de choix.

## Éléments cités

- D-0011@d414b67e — la demande retirée que celle-ci remplace ; son texte est repris, mis à jour.
- J-2026-10-31-M@1a8f1082 — l'entrée du journal qui consigne la consigne de Théo : chaque point se demande au moment où il sert.
- B-0010@413d83a6 — le sujet du backlog qui tient les six questions ouvertes du cadrage ; celle-ci en est la cinquième.
- B-0016@ea0d0e6e — le banc d'essai de l'IA, fait : schémas des tâches, format du corpus et lanceur.
- B-0043@eda363fa — la recherche de recettes en ligne, en phase 2.
- ADR-0009@fbe494c5 — la décision acceptée : les données structurées de la page d'abord, l'IA en secours.

## Où regarder

- [La recherche de recettes en ligne](https://github.com/theodubus/JustCook/blob/9a2506ec1c48d30d43d140ad3ebf3a4a317d4612/memory/backlog/B-0043-livrer-la-recherche-de-recettes-en-ligne.md) :
  ce qu'elle livre en phase 2.

## Options

- **Toute page à données structurées, tes sites en tête** : effort, nommer
  quelques sites. Risque : des recettes de qualité inégale. Réversible.
- **Une liste fermée**, les seuls sites que tu nommes : effort, une liste
  à tenir. Risque : moins de propositions faisables avec ton stock.
  Réversible.
- **Pas de recherche en ligne** : effort nul ; deux sources au lieu de
  trois, ce qui change la spécification. Risque : moins de variété.
  Réversible.

## Conséquences

Si tu valides, la recherche lit toute page à données structurées, les sites
que ton texte nomme passant en tête. Si tu choisis la liste fermée, elle ne
lit que ces sites. Si tu refuses, la recherche en ligne sort du backlog, et
la spécification passe à deux sources par une demande. Sans réponse, rien
ne change avant la phase 2, mais B-0010 ne se clôt pas.

## Recommandation

Toute page à données structurées, tes sites en tête. Vérifié : l'import par
données structurées n'a pas besoin d'IA. Supposé : que la plupart des sites
français de recettes publient ces données, comme le dit le cadrage.

## Réponses possibles

- `valider` — toute page à données structurées ; les sites que ton texte nomme passent en tête.
- `liste-fermee` — seulement les sites que ton texte nomme.
- `refuser` — pas de recherche en ligne : favoris et recette générée seulement.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
