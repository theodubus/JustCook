<!-- socle: couche=demandes zone=publique -->
# D-0039 — Ranger les quatre objectifs du projet, B-0001 à B-0004, en réserve ou dans une phase

> date : 2026-12-22 · origine : J-2026-12-22-G@6b698e29 · lu : B-0001@c82125e3, B-0002@6f009562, B-0003@d821872e, B-0004@550140f9, D-0016@257be442

## Décision demandée

Dire où se rangent les quatre objectifs du projet : hors des phases, en
réserve avec leur raison, ou chacun dans la phase où il se mesure.

## Contexte

**Le projet.** JustCook est un assistant de cuisine open source, pour
Android d'abord : il connaît le stock, propose vite un repas faisable et
organise les courses pour que rien ne se perde.

**Le chantier.** Le backlog, la liste des besoins du projet, est passé au
nouveau format du socle, l'outil qui tient la mémoire du dépôt. Tu m'as
demandé le 22 décembre de corriger ce que la conversion avait abîmé ; c'est
fait, sauf la place de ces quatre objectifs, que tu m'as demandé de te
proposer.

**La question.** Le nouveau format veut que chaque besoin ait une place :
dans une phase, ou en réserve, la liste de ceux qu'aucune phase n'attend,
avec une raison écrite. Les quatre objectifs n'ont ni l'une ni l'autre, et
l'état du projet les signale donc « à placer » à chaque session.

Les quatre objectifs viennent de ton cadrage. Aucun n'est une fonction à
coder : ce sont des résultats, que l'app mesure et que ton usage confirme.

| Objectif | Se juge |
| --- | --- |
| B-0002 : mettre l'inventaire à jour en moins de 10 secondes | après la porte 1 |
| B-0003 : garder un écart d'inventaire tolérable | après la porte 1 |
| B-0001 : obtenir une proposition de repas en moins de 30 secondes | après la porte 2 |
| B-0004 : jeter moins de produits | après la porte 2 |

Une porte est l'essai en usage réel qui termine une phase : l'inventaire
tenu deux semaines pour la phase 1, l'app utilisée au moins trois soirs par
semaine pour la phase 2.

Le 31 octobre, en validant l'ordre des phases, tu as aussi validé que ces
objectifs restent hors des phases, parce qu'ils se jugent après un mois
d'usage. La réserve n'existait pas encore : ils n'ont donc jamais eu de
place écrite.

## Éléments cités

- B-0001@c82125e3 — l'objectif d'une proposition de repas pertinente en moins de 30 secondes.
- B-0002@6f009562 — l'objectif d'une mise à jour d'inventaire en moins de 10 secondes.
- B-0003@d821872e — l'objectif d'un écart d'inventaire tolérable sans saisie systématique.
- B-0004@550140f9 — l'objectif d'une baisse visible des produits jetés, suivie par l'app.
- D-0016@257be442 — ta validation du 31 octobre sur l'ordre des phases, objectifs hors des phases compris.
- J-2026-12-22-G@6b698e29 — l'entrée du journal qui consigne ta demande de corriger le backlog.

## Où regarder

- [L'ordre des phases validé le 31 octobre](https://github.com/theodubus/JustCook/blob/bbca2535872bec668b52a6357d6e989beb4882bd/memory/requests/D-0016-approuver-l-ordre-des-jalons-du-backlog.md) :
  le point 3 des « choix d'ordre », qui met les objectifs hors des phases.
- [La spécification, « Mesures des objectifs »](https://github.com/theodubus/JustCook/blob/bbca2535872bec668b52a6357d6e989beb4882bd/docs/specification.md) :
  comment chaque objectif se mesure, et le seuil que tu as approuvé.

## Options

1. **En réserve, avec leur raison** (`valider`). Les quatre restent hors des
   phases, avec la raison « se juge après un mois d'usage réel ». Le socle
   refuse de clore une phase tant que la réserve n'est pas retriée : les
   objectifs te reviennent donc à la fin de chaque phase, dont les deux
   qu'une porte vient de rendre mesurables. Effort : quelques lignes.
   Risque : faible ; entre deux phases, rien ne les rappelle. Réversible à
   tout moment.
2. **Dans la phase où ils se mesurent** (`phases`). L'inventaire (B-0002 et
   B-0003) va en phase 2, les repas et le gaspillage (B-0001 et B-0004) en
   phase 3 : le mois de mesure court pendant que la phase suivante se
   construit. Effort : le même. Risque : une phase ne se clôt pas tant que
   ses objectifs ne sont pas atteints, ou abandonnés, et la suivante
   attend. Réversible, mais change ce que tu as validé le 31 octobre.

Dans les deux cas, chaque objectif reçoit une case à cocher, « sa mesure
approuvée dans la spécification est atteinte » : sans case, le socle ne
peut pas le clore.

## Conséquences

- **Si tu valides** : j'écris la raison et la case dans les quatre
  objectifs ; l'état ne les signale plus « à placer ».
- **Si tu choisis `phases`** : les phases 2 et 3 attendent aussi leurs deux
  objectifs.
- **Si tu refuses** : rien ne change, et l'état continue de les signaler.
- **Sans réponse** : de même ; rien d'autre n'est bloqué.

## Recommandation

La réserve : elle garde ta décision du 31 octobre, et le tri obligé à la fin
de chaque phase ramène chaque objectif au moment où il devient mesurable.

Vérifié : la règle du tri avant de clore une phase, dans le format du
socle ; ce que tu as validé le 31 octobre. Supposé : que tu préfères une
phase qui se clôt sur sa porte, sans attendre un mois de mesure de plus.

## Réponses possibles

- `valider` — les quatre objectifs vont en réserve, avec leur raison.
- `phases` — B-0002 et B-0003 vont en phase 2, B-0001 et B-0004 en phase 3.
- `refuser` — les quatre objectifs restent tels quels, signalés « à placer ».
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
