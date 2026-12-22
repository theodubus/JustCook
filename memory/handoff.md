<!-- socle: couche=passation zone=publique -->
# Passation

> écrite : 2026-12-22T22:33:24Z · branche : claude/friendly-fermi-6d885h · chaîne : 0

Ce qui attend : Deux gestes de Théo. Il rend le dépôt public (B-0065) : la licence AGPL v3 est posée (ADR-0026) ; relancer alors les contrôles en échec de la pull request 22, par rerun-failed-jobs, et dire s'ils partent (B-0084). Il répond à D-0054, le référentiel d'aliments : clore T-0016, puis T-0017 et T-0018. Ne fusionner la 22 qu'à CI verte et D-0054 validée. Sur l'environnement Default, lancer app/preparer-machine.sh avant le premier push de code. Ne pas lancer prune-branches (C-0007@c6939296).
