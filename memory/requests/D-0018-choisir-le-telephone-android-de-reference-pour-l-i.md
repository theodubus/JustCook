<!-- socle: couche=demandes zone=publique -->
# D-0018 — Choisir le téléphone Android de référence pour l'IA embarquée

> date : 2026-10-31 · origine : D-0007@5d4f1fc1 · lu : B-0010@413d83a6, B-0018@04d6e4f6, B-0019@97aa3518, ADR-0012@4427fd1a, F-0009@1666f279, B-0016@ea0d0e6e

## Décision demandée

Désigner le téléphone Android sur lequel les deux prototypes de la phase 0
mesurent l'IA embarquée, et dire son modèle.

## Contexte

C'est la première des six questions ouvertes du cadrage. Elle remplace
D-0007, retirée sur ta consigne de demander chaque point au moment où il
sert : ce moment est venu. Le banc d'essai de l'IA est prêt (B-0016), et le
sujet qui tient les six questions (B-0010) démarre ; les prototypes du
framework et le corpus du banc attendent ses réponses. Le choix du
framework mobile se fait par deux prototypes de trois jours, Flutter puis
Kotlin avec Compose Multiplatform. Chacun envoie une photo de ticket au
modèle d'IA embarqué (Gemma 4 E2B ou E4B, selon le schéma cible) et mesure
la latence, la mémoire et la taille de l'app. Ces mesures ne valent que sur
un vrai téléphone : un émulateur ne reproduit ni la mémoire ni la puce. Le
cadrage veut l'IA locale par défaut, ce qui rend le téléphone de référence
décisif : un modèle trop lourd pour lui renverrait vers le serveur ou le
cloud. Les deux prototypes attendent ta réponse.

Ce qu'il me faut : le modèle du téléphone, et si tu les connais, sa mémoire
vive et sa version d'Android.

## Éléments cités

- D-0007@5d4f1fc1 — la demande retirée que celle-ci remplace ; son texte est repris, mis à jour.
- J-2026-10-31-M@1a8f1082 — l'entrée du journal qui consigne la consigne de Théo : chaque point se demande au moment où il sert.
- B-0010@413d83a6 — le sujet du backlog qui tient les six questions ouvertes du cadrage ; celle-ci en est la première.
- B-0016@ea0d0e6e — le banc d'essai de l'IA, fait : schémas des tâches, format du corpus et lanceur.
- B-0018@04d6e4f6 — le prototype Flutter de trois jours, qui attend cette réponse.
- B-0019@97aa3518 — le prototype Kotlin avec Compose Multiplatform, qui l'attend aussi.
- ADR-0012@4427fd1a — la décision acceptée des deux finalistes du framework et de ce que mesurent leurs prototypes.
- F-0009@1666f279 — le fait supposé du cadrage : l'IA locale par défaut, le cloud seulement avec ta clé.

## Où regarder

- [Le prototype Flutter](https://github.com/theodubus/JustCook/blob/9a2506ec1c48d30d43d140ad3ebf3a4a317d4612/memory/backlog/B-0018-prototyper-flutter-pendant-trois-jours.md) et
  [le prototype Kotlin](https://github.com/theodubus/JustCook/blob/9a2506ec1c48d30d43d140ad3ebf3a4a317d4612/memory/backlog/B-0019-prototyper-kotlin-avec-compose-multiplatform-penda.md) :
  leurs critères d'acceptation disent ce qui sera mesuré sur ce téléphone.

## Options

- **Ton téléphone de tous les jours** : effort nul ; les mesures valent
  pour le premier utilisateur, toi. Risque : s'il est haut de gamme, il
  surestime ce que peut un téléphone moyen. Réversible : un second
  téléphone peut s'ajouter aux mesures.
- **Un autre téléphone**, par exemple un milieu de gamme qui représente
  mieux les autres utilisateurs : il faut l'avoir sous la main.
- **Aucun** : les prototypes ne mesurent l'IA embarquée que sur émulateur,
  sans valeur pour la décision.

## Conséquences

Si tu valides, ton téléphone de tous les jours devient la référence, et
les deux prototypes peuvent démarrer dès que les autres questions de B-0010
ont leur réponse. Si tu en désignes un autre, il devient la référence de
même. Si tu refuses, les prototypes ne mesurent pas l'IA embarquée, et le
choix du framework se fait sans cette mesure. Sans réponse, les deux
prototypes attendent.

## Recommandation

Ton téléphone de tous les jours. Vérifié : les prototypes exigent un vrai
téléphone pour l'IA embarquée. Supposé : qu'il est assez représentatif ; un
milieu de gamme pourra s'ajouter avant la publication.

## Réponses possibles

- `valider` — ton téléphone de tous les jours est la référence ; ton texte donne son modèle.
- `autre-telephone` — ton texte nomme le téléphone qui sert de référence.
- `refuser` — aucun téléphone de référence : l'IA embarquée n'est pas mesurée aux prototypes.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
