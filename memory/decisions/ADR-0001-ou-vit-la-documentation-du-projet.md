<!-- socle: couche=decisions zone=publique -->
# ADR-0001 — Où vit la documentation du projet

> statut : proposée · date : 2026-10-31 · lu : decisions@e3b0c442, F-0007@641d7cc0, B-0011@fd92fa2f, D-0002@b5d9b895

## Contexte

Le cadrage range les décisions d'architecture sous docs/adr et les
spécifications sous docs/specs. Le socle, installé depuis, tient les
décisions dans memory/decisions, où ses contrôles les lisent : format,
ajout seul, empreintes de lecture. Deux endroits pour les décisions
finiraient par se contredire. Le sujet B-0011 demandait de trancher ; la
spécification approuvée (D-0002) annonce une spécification par fonction,
écrite avant son code.

## Décision

| Quoi | Où |
| --- | --- |
| La spécification du produit | docs/specification.md |
| L'architecture courte | docs/architecture.md |
| Une spécification par fonction, approuvée avant son code | docs/specs/, un fichier par fonction |
| Les décisions d'architecture | memory/decisions/, au format du socle ; pas de docs/adr |
| Les instructions du dépôt | AGENTS.md, que CLAUDE.md importe |

La documentation renvoie aux décisions par un lien ; elle ne les recopie pas.

## Alternatives écartées

- **docs/adr, comme le cadrage** : les contrôles du socle ne liraient pas
  ces décisions, ni leur statut ni leur ajout seul.
- **Tout sous memory/** : la spécification et l'architecture s'adressent
  aussi aux contributeurs qui ne connaissent pas le socle.

## Conséquences

Un contributeur trouve le produit sous docs/ et le pourquoi des choix sous
memory/decisions. Réversible à faible coût : déplacer les fichiers et
corriger les liens, que le contrôle des références signale.
