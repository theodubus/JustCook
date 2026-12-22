<!-- socle: couche=backlog zone=publique -->
# L-0005 — Lot du stockage : le journal et les entités sur l'appareil

> statut : fait · origine : J-2026-12-22-W · après : T-0011, T-0012 · lu : backlog@e0550b87 · utilisation-début : 34 % @ 2026-12-22T22:20:00Z, 47 % @ 2026-12-28T14:00:00Z · ref : ce commit · utilisation-fin : 48 % @ 2026-12-22T22:20:00Z, 49 % @ 2026-12-28T14:00:00Z

Le premier pas vers l'essai de Théo (JA-0006) : tout écran écrit et relit le
stock enregistré. Un module neuf sous `app/`, entre le domaine et les écrans.

## Revues

### Passe 1 — 2026-12-22

Commits : b0d4f72..765949a
- Bloquant : le contrôle de pureté du domaine, élargi à kotlinx-datetime, laissait lire le fuseau du téléphone, sans modèle de menace écrit
- Ouvre : rien
