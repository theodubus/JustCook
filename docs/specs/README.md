# Spécifications par fonction

Une spécification par fonction de la [spécification du produit](../specification.md),
écrite et approuvée par Théo avant le code de la fonction
([ADR-0001](../../memory/decisions/ADR-0001-ou-vit-la-documentation-du-projet.md)).
Les outils du dépôt, comme le format des cas d'essai ou le banc d'essai de
l'IA, suivent la même règle : leur spécification vit ici et s'approuve
avant leur code. Cette convention est approuvée par D-0031.

Chacune dit, en une page :

- **ce que fait la fonction**, et le parcours principal avec son nombre de
  gestes (règle R1) ;
- **les règles du domaine** qu'elle met en jeu, chacune avec ses cas d'essai
  en données, rangés à côté d'elle
  ([ADR-0003](../../memory/decisions/ADR-0003-les-cas-d-essai-du-domaine-s-ecrivent-en-donnees-h.md)) ;
- **les tâches d'IA** qu'elle appelle, avec leur schéma de sortie ;
- **ses critères d'acceptation**, repris de la spécification du produit et
  précisés ;
- **ce qu'elle laisse de côté**.

Le fichier se nomme d'après la fonction (par exemple, pour le stock calculé
depuis le journal : stock-journal.md). Le sujet du backlog de la fonction
renvoie à sa spécification ; la demande qui l'approuve aussi.

Les spécifications écrites :

- [le modèle de données](modele-de-donnees.md), en phase 0 (B-0013),
  approuvée par D-0017 ;
- [le format des cas d'essai du domaine](cas-d-essai.md), en phase 0
  (B-0014), et son vérificateur, approuvés après coup par D-0031 ;
- [le banc d'essai de l'IA](banc-d-essai.md), en phase 0 (B-0016) : les
  schémas des tâches, le format du corpus, la note et le lanceur,
  approuvés après coup par D-0031 ;
- les quatre règles du domaine de la phase 0 (B-0015), chacune avec ses
  cas, approuvées par D-0029 : [le stock depuis le journal](stock-journal.md),
  [les conversions](conversions.md), [la date de péremption](dlc.md),
  [la confiance et les questions du jour](confiance.md) ;
- [le référentiel d'aliments](referentiel.md), en phase 1 (B-0026) : la forme
  des données livrées avec l'app, leurs sources et leur contrôle,
  approuvés par D-0054, et leur chargement, ajouté depuis (ADR-0027) ;
- [l'écran de validation](ecran-de-validation.md), en phase 1 (B-0031) : la liste à
  valider d'un appui, ses corrections et ce qu'elle écrit, approuvés par D-0058, la
  date changée par trois défileurs à la demande de Théo ;
- [la saisie par code-barres](code-barres.md), en phase 1 (B-0032) : trouver le produit,
  proposer son aliment et son contenu, sans réseau et sans code-barres compris, approuvée
  par D-0060 ;
- [la vue du stock](vue-du-stock.md), en phase 1 (B-0036) : ce qui périme, les questions
  du jour, « J'ai utilisé », la correction et l'annulation, soumise à Théo.
