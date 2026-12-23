<!-- socle: couche=decisions zone=publique -->
# ADR-0035 — Les versions de développement portent une clé du dépôt, publique, qui ne signe jamais une version publiée

> statut : acceptée · date : 2026-12-23 · lu : decisions@b95c4308, ADR-0010@7dba7a42, ADR-0018@3f131915, B-0089@50d4de21, B-0065@0e6a4d08, T-0041@8e14eb9d

## Contexte

Android n'installe une version par-dessus une autre que si la même clé les signe. Sans clé
déclarée, chaque machine s'en fabriquait une, et une session cloud est une machine neuve :
corriger l'app après le premier essai aurait obligé à la désinstaller, donc à perdre le
stock (B-0089).

## Décision

- **Une clé fixe, dans le dépôt** : `app/android/developpement.keystore`, au mot de passe
  écrit dans le fichier de construction. Elle signe les versions de développement (`debug`),
  où qu'elles soient construites, et rien d'autre.
- **Elle ne signe jamais une version publiée** : ni sur un magasin d'applications, ni en
  téléchargement pour d'autres que ceux qui essaient l'app. La version `release` n'a pas de
  clé : elle sort non signée tant qu'on ne lui en donne pas une.
- **La clé de publication** se créera hors du dépôt, avant la première publication, par une
  demande à Théo : c'est lui qui la gardera.
- **Un contrôle** lit la signature de l'APK construit et la compare à l'empreinte attendue :
  `verifierSignature`, que lance `assembleDebug`, donc la CI de l'app.
- **L'identifiant reste `org.justcook`** pour les deux.

## Passer un jour à une version publiée sans perdre le stock

Par la rotation de clé d'Android, depuis Android 9 : une version de passage, signée par la
clé de publication, porte la preuve que l'ancienne clé lui laisse la place (`apksigner
rotate`, puis `apksigner sign --lineage … --rotation-min-sdk-version 28`). Elle s'installe
par-dessus, le stock reste, et les versions publiées suivent. Elle ne se donne qu'à ceux qui
ont une version de développement.

- Sans `--rotation-min-sdk-version 28`, seul Android 13 et plus voit la clé neuve : d'Android
  9 à 12, la version publiée serait refusée ensuite, et le stock perdu.
- Android 8, que l'app accepte aussi, ne connaît pas cette rotation : il faudra y
  désinstaller.

Essayé le 23 décembre 2026 sur un émulateur Android 14, cette option comprise, avec une clé
de publication inventée. Chaque version se pose par-dessus la précédente ; un fichier témoin,
écrit dans le dossier de l'app, dit si ses données restent. D'Android 9 à 12, seule la clé
que voit le système est vérifiée, par `apksigner verify`, pas l'installation.

| Version posée | Résultat | Le fichier témoin |
| --- | --- | --- |
| de développement, construite sur une autre machine simulée | acceptée | reste |
| publiée, sans version de passage | refusée | reste |
| de passage | acceptée | reste |
| publiée, signée de la seule clé de publication | acceptée | reste |
| de développement, de nouveau | refusée | reste |

## Modèle de menace

Qui lit le dépôt peut signer une app que le téléphone prendrait pour une mise à jour de la
version de développement, et qui en lirait le stock. Il faudrait la faire installer à la
main : on n'installe que l'APK donné par l'agent dans la conversation. Ce que la clé expose
s'arrête là : l'app ne garde aucun compte, et une version publiée refuse cette clé. Avant
qu'une version de développement garde la clé d'un fournisseur d'IA (ADR-0010), ce risque se
rejuge.

## Alternatives écartées

- **Une clé secrète, dans les réglages de GitHub et des sessions** : des gestes pour Théo, et
  une fuite possible, pour protéger une app que lui seul installe.
- **Un autre identifiant pour le développement** (`org.justcook.dev`) : les deux apps
  vivraient côte à côte, mais le stock ne passerait de l'une à l'autre que par un export, qui
  n'existe pas.
- **La clé de `proto/essai-lecture`** : elle signe une autre app, jetable.

## Conséquences

- Changer cette clé, ou la perdre, oblige à désinstaller, comme si elle n'existait pas : le
  contrôle le dit à qui la change.
- Une boutique qui signe elle-même les apps rend la version de passage impossible, sauf à lui
  confier notre clé : à regarder avant de choisir où publier.
- Une installation faite avant cette décision, avec la clé d'une session, se désinstalle.
