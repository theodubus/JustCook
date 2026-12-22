<!-- socle: couche=decisions zone=publique -->
# ADR-0021 — Deux annulations du même mouvement comptent pour une

> statut : acceptée · date : 2026-12-22 · lu : decisions@4ce2e535, ADR-0004@314ec5d3, D-0029@2bedd549, D-0045@fc86d3bb

## Contexte

La spécification du stock refuse une annulation « qui ne vise aucun
mouvement compté du lot », et dit aussi qu'« un mouvement annulé ne compte
pas ». Prises à la lettre ensemble, elles feraient refuser une seconde
annulation du même mouvement ; aucun cas ne le dit. Or deux téléphones d'un
foyer peuvent annuler chacun, hors ligne, la même saisie fausse : leurs
journaux réunis, ce que D-0045 fait éprouver dès maintenant, rendraient le
stock du lot incalculable, sans rien pour le réparer, puisque le journal ne
se réécrit pas (ADR-0004) et qu'une annulation ne s'annule pas.

## Décision

« Compté » se lit au sens de la première règle : un mouvement dont
l'horodatage est au plus l'heure donnée. Une seconde annulation du même
mouvement est donc acceptée, et ne change rien. Une annulation dont la cible
n'est pas dans le lot, vient après l'heure ou est une annulation reste
refusée, comme la spécification le dit.

## Alternatives écartées

- **Refuser la seconde annulation** : une erreur corrigée deux fois
  bloquerait le lot pour toujours.
- **Ignorer toute annulation sans cible** : elle cacherait un journal
  incomplet, et un cas approuvé dit le contraire.

## Conséquences

Un test du domaine le dit ; aucun cas approuvé ne change. Réversible tant
que la synchronisation, en phase 4, n'existe pas.
