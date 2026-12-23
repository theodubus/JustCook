<!-- socle: couche=backlog zone=publique -->
# T-0036 — Garder et écrire ce que la vue du stock dit : les deux champs du lot, les écritures, l'annulation

> statut : fait · origine : D-0064@29e13595 · après : T-0035 · besoin : B-0036 · lu : backlog@a0b38237 · ref : ce commit

« Ce qui s'écrit », de docs/specs/vue-du-stock.md : `garde_depuis` et `question_le` au lot,
avec leur migration, les portions dans `unites_par_paquet`, et chaque réponse en mouvement ou
en ajustement. Le modèle de données (docs/specs/modele-de-donnees.md) change avec elle.

## Fait quand

- [x] une base de la version d'avant s'ouvre et garde son stock
- [x] chaque ligne du tableau « Ce qui s'écrit » a un test, et plusieurs réponses s'écrivent ensemble ou pas du tout
- [x] annuler rend le stock, l'ouverture et la confiance d'avant, dix secondes ou trente jours après
- [x] « Ce n'est pas le bon aliment » remplace les paquets sans rendre le stock incalculable
