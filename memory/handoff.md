<!-- socle: couche=passation zone=publique -->
# Passation

> écrite : 2026-12-23T13:11:03Z · branche : claude/laughing-thompson-soor7n · chaîne : 1
> départ : 2026-12-23T17:05:00Z · utilisation : 90 % @ 2026-12-23T17:00:00Z, 12 % @ 2026-12-28T02:00:00Z · coût : 40 % (--cost), 6 % (--cost)

Ce qui attend : L-0011 est codé, pas relu : ses quatre commits sont dans passation/. Les copier hors du dépôt, retirer passation/ avec la passation dans le premier commit, le pousser, puis git am les copies ; lancer app/preparer-machine.sh ; faire relire (socle review --base <ce premier commit>), corriger, pousser sur la pull request 25, clore L-0011. D-0063 (la vue du stock) attend Théo et bloque la fusion, pas le travail. Ne pas lancer prune-branches (C-0007@c6939296).
