<!-- socle: couche=backlog zone=publique -->
# T-0027 — La liste à ranger : ajouter, corriger, et proposer de nouveau ce que l'utilisateur n'a pas touché

> statut : fait · origine : D-0058@847bc58a · besoin : B-0031 · après : T-0026 · lu : backlog@a0b38237 · ref : ce commit

La liste de l'écran, en code pur : ce que fait chaque geste, sans écran ni base. Les
règles 3 à 7 de la spécification, et « Corriger avant de ranger ».

## Fait quand

- [x] un produit relu ajoute un au nombre de sa ligne, ou ouvre une ligne neuve si la date a été changée
- [x] changer l'aliment propose de nouveau l'emplacement, le contenu et la date, sauf ce que l'utilisateur a corrigé
- [x] la date suit l'emplacement tant qu'elle n'est pas changée, et « Revenir à l'estimation » la rend à l'app
- [x] les trois défileurs avancent chacun à part, et un jour que le mois n'a pas se ramène au dernier du mois
- [x] une ligne sans aliment ne se range pas, et le bouton ne compte que les autres
