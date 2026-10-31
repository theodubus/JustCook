<!-- socle: couche=demandes zone=publique -->
# D-0021 — Dire si Bring! reste la liste de courses de référence

> date : 2026-10-31 · origine : D-0010@5bc062ef · lu : B-0010@413d83a6, B-0055@5af9cb3d, F-0017@286c3ade, ADR-0009@fbe494c5, B-0016@ea0d0e6e

## Décision demandée

Dire si Bring! reste ta liste de courses de référence, et avec qui tu la
partages.

## Contexte

C'est la quatrième question ouverte du cadrage. Elle remplace D-0010,
retirée sur ta consigne de demander chaque point au moment où il sert : ce
moment est venu. Le banc d'essai de l'IA est prêt (B-0016), et le sujet qui
tient les six questions (B-0010) démarre ; les prototypes du framework et
le corpus du banc attendent ses réponses. En phase 3, l'app génère la liste
de courses (le plan de la semaine moins le stock, plus les produits
récurrents) et le cadrage prévoit de l'envoyer vers Bring!, que tu utilises
déjà, puis de lire les articles cochés comme des achats probables à
confirmer. Bring! n'a pas d'API publique : l'accès passe par une
bibliothèque Python non officielle, qui peut casser à tout moment. Le
connecteur est donc optionnel, avec un export texte et le partage Android
en secours. Si d'autres personnes partagent ta liste Bring!, elle doit le
rester ; si personne d'autre ne s'en sert, la liste de l'app peut suffire.

## Éléments cités

- D-0010@5bc062ef — la demande retirée que celle-ci remplace ; son texte est repris, mis à jour.
- J-2026-10-31-M@1a8f1082 — l'entrée du journal qui consigne la consigne de Théo : chaque point se demande au moment où il sert.
- B-0010@413d83a6 — le sujet du backlog qui tient les six questions ouvertes du cadrage ; celle-ci en est la quatrième.
- B-0016@ea0d0e6e — le banc d'essai de l'IA, fait : schémas des tâches, format du corpus et lanceur.
- B-0055@5af9cb3d — le connecteur Bring! et ses secours, en phase 3.
- F-0017@286c3ade — le fait supposé du cadrage : Bring! n'a pas d'API publique, son intégration reste optionnelle.
- ADR-0009@fbe494c5 — la décision acceptée : chaque service externe est un connecteur optionnel.

## Où regarder

- [Le connecteur Bring!](https://github.com/theodubus/JustCook/blob/9a2506ec1c48d30d43d140ad3ebf3a4a317d4612/memory/backlog/B-0055-livrer-le-connecteur-bring-et-ses-secours.md) :
  ses critères d'acceptation, secours compris.

## Options

- **Bring! reste la référence** : effort, le connecteur de la phase 3.
  Risque : la bibliothèque non officielle casse ; le secours prend le
  relais. Réversible.
- **La liste de l'app devient la référence**, Bring! en simple export :
  moins d'effort et moins de risque ; ceux qui partagent ta liste Bring! ne
  voient plus que ce que tu y exportes. Réversible.
- **Pas de Bring! du tout** : la liste de l'app et l'export texte. Effort
  minimal ; risque, perdre une habitude qui marche. Réversible.

## Conséquences

Si tu valides, Bring! reste la référence et le connecteur garde sa place en
phase 3 ; ton texte dit avec qui la liste est partagée. Si tu choisis la
liste de l'app, le connecteur se réduit à l'export. Si tu refuses, le
connecteur sort du backlog et la liste de l'app suffit, avec l'export texte.
Sans réponse, rien ne change avant la phase 3, mais B-0010 ne se clôt pas.

## Recommandation

Bring! reste la référence. Vérifié : le connecteur est optionnel et a ses
secours (F-0017, ADR-0009). Supposé : que tu tiens à Bring!, puisque le
cadrage le dit déjà utilisé.

## Réponses possibles

- `valider` — Bring! reste la référence ; ton texte dit avec qui elle est partagée.
- `liste-de-l-app` — la liste de l'app devient la référence ; Bring! ne reçoit qu'un export.
- `refuser` — pas de Bring! : la liste de l'app et l'export texte.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
