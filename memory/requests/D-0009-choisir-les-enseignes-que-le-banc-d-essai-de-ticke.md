<!-- socle: couche=demandes zone=publique -->
# D-0009 — Choisir les enseignes que le banc d'essai de tickets couvre

> date : 2026-10-31 · retirée : à la demande de Théo, chaque point se demande au moment où il sert (J-2026-10-31-M@1a8f1082) · origine : B-0010@3c15cd69 · lu : B-0017@c1021060, ADR-0008@c704b862

## Décision demandée

Nommer les enseignes où tu fais tes courses, pour que les 30 tickets du
banc d'essai les couvrent.

## Contexte

C'est la troisième question ouverte du cadrage. La lecture des tickets est
le canal de saisie le plus rentable, et l'un des risques forts du projet :
chaque enseigne abrège ses libellés à sa façon (« CR FR EP 30% 20CL » pour
une crème fraîche épaisse), et l'app apprend ces correspondances enseigne
par enseigne. Le banc d'essai, versionné dans le dépôt, mesure chaque
fournisseur d'IA sur 30 tickets annotés. S'ils viennent tous d'une enseigne
où tu ne vas jamais, les mesures ne disent rien de ton usage. Ce qu'il me
faut : les enseignes, et à peu près la part de tes courses dans chacune
(par exemple, « surtout Lidl, parfois Monoprix, le marché le samedi »).

## Éléments cités

- J-2026-10-31-M@1a8f1082 — l'entrée du journal qui consigne la consigne de Théo : chaque point se demande au moment où il sert ; d'où le retrait de cette demande.
- B-0010@3c15cd69 — le sujet du backlog qui tient les six questions ouvertes du cadrage ; celle-ci en est la troisième.
- B-0017@c1021060 — la constitution du corpus du banc, qui attend cette réponse.
- ADR-0008@c704b862 — la décision acceptée du banc d'essai de l'IA.

## Où regarder

- [La constitution du corpus](../backlog/B-0017-constituer-le-corpus-du-banc-30-tickets-et-30-phot.md) :
  ce que tu fourniras, et comment les données personnelles seront masquées.

## Options

- **Les enseignes que tu nommes, à proportion de tes courses** : effort,
  une phrase ; au moins trois tickets par enseigne. Risque faible.
  Réversible : le corpus s'étend plus tard.
- **Les tickets que tu as, comme ils viennent** : effort nul. Risque : une
  enseigne fréquente peut manquer au banc. Réversible.

## Conséquences

Si tu valides, le corpus couvre les enseignes que ton texte nomme, au moins
trois tickets chacune, en proportion de tes courses. Si tu refuses, il
prend les tickets que tu fournis, sans répartition. Sans réponse, la
constitution du corpus attend, et avec elle la fin de la phase 0.

## Recommandation

Nommer tes enseignes. Vérifié : les correspondances s'apprennent par
enseigne, et le banc juge les fournisseurs sur ce corpus. Supposé : que
trois tickets par enseigne suffisent à voir ses abréviations.

## Réponses possibles

- `valider` — le corpus couvre les enseignes que ton texte nomme, en proportion de tes courses.
- `refuser` — le corpus prend les tickets que tu fournis, sans répartition par enseigne.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
