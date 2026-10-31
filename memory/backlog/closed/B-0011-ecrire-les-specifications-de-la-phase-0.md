<!-- socle: couche=backlog zone=publique -->
# B-0011 — Écrire les spécifications de la phase 0

> statut : fait · origine : J-2026-10-31-B · lu : backlog@dc81daa9 · ref : D-0016

La « prochaine étape concrète » du cadrage
(fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#méthode-de-travail-avec-claude-code) : transformer le cadrage en
spécifications de la phase 0 et en instructions initiales du dépôt. Ici,
CLAUDE.md renvoie à AGENTS.md, dont la première section, « À compléter »,
les reçoit.

Méthode du cadrage : une spécification par fonctionnalité, écrite et validée
par l'humain avant le code ; le domaine métier (stock, conversions, DLC,
score des recettes, courses) isolé et testé en premier (F-0010).

À trancher en chemin :

- le cadrage range les décisions d'architecture dans docs/adr et les
  spécifications dans docs/specs ; le socle tient les décisions dans son
  dossier memory/decisions. Une ADR fixera où vit quoi ;
- le contenu de la phase 0 n'est pas détaillé dans le document archivé : la
  roadmap était un contenu intégré, perdu à l'export (question 6 de D-0001).
  Le texte donne seulement l'inventaire en premier, et le modèle de données
  qui prévoit les régimes dès la phase 0 (F-0015).

## Où en est le sujet (2026-10-31)

- Fait : la spécification, approuvée par D-0002 ; l'architecture et ses
  douze ADR, acceptées par D-0003, D-0005 et D-0006 ; où vit quoi, tranché
  par ADR-0001 ; la roadmap retrouvée (F-0019) ; le backlog planifié en
  jalons.
- Fait aussi : l'ordre des jalons, validé par Théo (D-0016) ; la section
  du projet d'AGENTS.md, dont les commandes viendront avec le squelette de
  l'app (B-0021).

## Critères d'acceptation

- D-0016 a la réponse `valider`, ou l'ordre a été changé selon la réponse.
- La section « À compléter » d'AGENTS.md dit ce que fait le projet et où
  est quoi.
