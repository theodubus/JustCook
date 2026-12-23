<!-- socle: couche=decisions zone=publique -->
# ADR-0027 — La base suit le référentiel à chaque ouverture de l'app, par comparaison, et un aliment retiré garde sa ligne

> statut : acceptée · date : 2026-12-23 · lu : decisions@0e80fd3c, ADR-0005@b8280831, ADR-0022@83c162ba, ADR-0023@545b1ea2, ADR-0025@5375849b, D-0054@1a13438b, T-0017@6d1583c9, B-0031@46c99b72

## Contexte

Les aliments livrés avec l'app doivent être dans sa base : un lot cite l'aliment
qu'il est (ADR-0023). Ils changeront avec les versions de l'app, et une durée que
Théo trouve incohérente se corrige en une ligne (D-0054). La base doit alors
suivre, sans toucher à ce que l'utilisateur a créé, ni laisser un lot sans nom.

## Décision

- **À chaque ouverture**, l'app compare les aliments de la base venus du
  référentiel à ceux qu'elle porte, et n'écrit que les différences. Aucun numéro
  de version : rien à tenir à jour, donc rien à oublier.
- **Un aliment retiré garde sa ligne**, datée comme toute suppression : il
  n'apparaît plus dans les listes, et un lot qui le cite garde son nom. Remis au
  référentiel, il reprend sa ligne.
- **Les aliments livrés n'appartiennent qu'au référentiel** : une ouverture
  effacerait ce qu'on y changerait à la main. Un écran qui voudrait les faire
  corriger devra garder la correction à part.
- **L'identifiant sort de la clé**, dans l'espace de noms qu'écrit le modèle de
  données. Une clé ne se renomme donc pas : ce serait un autre aliment.
- **Les catégories restent dans leur fichier**, lu à l'ouverture : ce ne sont pas
  des entités, et la base n'a pas à changer de schéma.
- **La règle de repli est au domaine** : seul un aliment de l'utilisateur, sans
  aucune durée, prend celles de l'aliment type de sa catégorie. S'il en a donné
  une, les autres emplacements restent sans réponse.

## Alternatives écartées

- **Une empreinte du référentiel gardée en base**, pour ne comparer que s'il a
  changé : une migration du schéma, pour épargner la lecture de 241 lignes.
- **Une base remplie, livrée avec l'app** : elle ne sert qu'au premier lancement,
  et les versions suivantes demandent quand même la comparaison.
- **Des ressources Java** plutôt que des fichiers de l'APK (« assets ») : Android
  les ouvre plus lentement, sans rien simplifier.

## Conséquences

Le coût d'une ouverture n'est pas mesuré sur un téléphone : il le sera avec le
premier écran qui ouvre la base (B-0031). S'il gêne, l'empreinte s'ajoute sans
toucher aux données. Réversible : seul le chargement en dépend, sauf l'espace de
noms, qui ne change plus dès qu'un appareil garde des lots.
