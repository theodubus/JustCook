<!-- socle: couche=backlog zone=publique -->
# B-0012 — Faire couvrir par un contrôle les valeurs attendues des cas d'essai en données

> statut : ouvert · origine : D-0005@8aa37097 · après : B-0014 · lu : backlog@db6b9328, ADR-0003@08664c8d, B-0014@eaa46cc8 · réserve : sujet du socle, laissé de côté par Théo « pour l'instant », ne retient plus rien (D-0048) · trié : L-0005

ADR-0003 écrit les cas d'essai du domaine en fichiers JSON, rejoués par
chaque implémentation. Quand ce besoin s'est ouvert, le contrôle du socle
qui protège les valeurs attendues (`tests.attendus`) ne regardait que les
fonctions de test : changer la sortie attendue d'un cas JSON ne demandait
aucune validation, alors que la politique (point 2) l'exige. Limite signalée
dans D-0005, que Théo a validée.

## Ce qui est fait

- Depuis la mise à jour du socle du 2 novembre 2026 (D-0030), un projet
  déclare ses fichiers de cas : ici `[tests] case_paths`, dans
  `.socle/guardrails.toml`, couvre `docs/specs/*.cas.json`, soit cinq
  fichiers et leurs 111 cas (J-2026-11-02-A).
- Changer ou retirer un cas fait échouer `tests.attendus`, qui tourne aussi
  en CI, sauf si une demande validée cite le fichier ; ajouter un cas passe.
  Vérifié par l'essai le 22 décembre 2026, dans une copie du dépôt, sur
  `docs/specs/dlc.cas.json` : une sortie changée et un cas retiré sont
  refusés, un cas ajouté passe.

## Ce qui reste

- Le contrôle juge par fichier, pas par cas : une demande validée qui cite
  le fichier couvre tous ses changements, même ceux qu'elle ne nomme pas.
- Il ne reconnaît une spécification changée par Théo que sous
  `memory/decisions/` (`[tests] spec_paths`), pas sous `docs/specs/`, où
  vivent celles des cas.
- `docs/specs/cas-d-essai.md` dit encore que le contrôle qui l'impose est
  ce besoin.

S'en tenir à ce grain ou en demander un plus fin au socle revient à Théo,
qui a laissé ce besoin de côté « pour l'instant » (J-2026-11-02-A).

Rejouer les 111 sorties attendues par du code n'est pas l'objet de ce
besoin : B-0021 le demande pour tous les cas, B-0024, B-0025, B-0027 et
B-0028 chacun pour les siens.

## Satisfait quand

- [ ] Changer ou supprimer la sortie attendue d'un cas en données fait échouer la CI, sauf si une demande validée nomme le cas, ou si Théo a changé la spécification qui le porte.
- [x] Ajouter un cas reste libre.
- [x] Le mécanisme est écrit : un réglage du projet, ou un changement du socle proposé à son dépôt ; s'il touche un garde-fou ou un fichier protégé, il passe par une demande.
