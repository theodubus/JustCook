<!-- socle: couche=backlog zone=publique -->
# B-0080 — Supprimer sur GitHub la copie Kotlin de l'adaptateur du socle, pour que l'installeur pose celle de D-0043

> statut : fait · origine : D-0043 · après : D-0043 · pour : humain · lu : backlog@1c2341df, D-0043@47f6579d · ref : D-0043

L'adaptateur est un fichier protégé : l'agent ne peut ni l'écrire ni le
supprimer, et l'installeur du socle ne pose la copie validée par D-0043 que
si l'actuelle n'est plus là. Le geste, deux minutes depuis un téléphone :

1. ouvrir [la page de suppression](https://github.com/theodubus/JustCook/delete/main/.socle/adapters/kotlin.toml) ;
2. toucher « Commit changes », garder « Create a new branch », valider ;
3. ne pas ouvrir de pull request, et dire à l'agent que c'est fait.

L'agent reprend la branche dans la sienne et lance l'installeur (T-0004).

## Satisfait quand

- [x] une branche de Théo supprime `.socle/adapters/kotlin.toml`, et rien d'autre
