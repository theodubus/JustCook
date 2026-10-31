<!-- socle: couche=decisions zone=publique -->
# ADR-0013 — Les outils Python du dépôt vivent sous src, leurs tests sous tests, sans dépendance hors de pytest

> statut : acceptée · date : 2026-10-31 · lu : decisions@fc857f0a, ADR-0001@5fbc3147, ADR-0003@08664c8d, ADR-0008@c704b862, B-0014@6f78d7b6, B-0016@060cfd42, B-0020@250cdbdb, B-0021@2c1e4853

## Contexte

Deux outils en Python arrivent avant le choix du framework mobile : le
vérificateur des cas d'essai du domaine (ADR-0003, B-0014) et le lanceur du
banc d'essai de l'IA (ADR-0008, B-0016). La disposition du dépôt se fixera
avec le squelette de l'app (B-0021), une fois le framework choisi.
L'adaptateur du socle, protégé, impose déjà trois choses : la mutation ne
regarde que `src/**/*.py`, la CI n'installe que pytest et mutmut, et
pytest se lance à la racine. Une dépendance de plus, comme un validateur de
schémas JSON, demanderait de changer l'adaptateur, donc une demande.

## Décision

- Chaque outil est un paquet sous src/ : src/cas_essai pour le
  vérificateur des cas, src/banc_ia pour le banc.
- Leurs tests sont sous tests/, nommés `test_*.py`.
- Un pyproject.toml à la racine ne porte que des réglages d'outils. pytest
  y trouve src/ et tests/ ; mutmut y trouve ses chemins de code et les
  données qu'il doit copier.
- Rien hors de la bibliothèque standard, sauf pytest pour les tests. Un
  besoin qui l'exigerait passe par une demande qui change l'adaptateur.
- Python 3.10 au moins ; la CI tourne en 3.12.

## Alternatives écartées

- **Un dossier outils/ à la racine** : la mutation ne le verrait pas, à
  moins de changer l'adaptateur.
- **La bibliothèque jsonschema pour le banc** : elle aussi demanderait de
  changer l'adaptateur, alors qu'un sous-ensemble des schémas suffit, écrit
  et testé ici.

## Conséquences

Les outils sont testés et passés à la mutation comme le reste du code du
projet. Quand le squelette de l'app fixera la disposition du dépôt
(B-0021), l'app prendra son propre dossier, et src/ pourra rester celui des
outils. Réversible : il suffit de déplacer deux paquets et deux réglages.
