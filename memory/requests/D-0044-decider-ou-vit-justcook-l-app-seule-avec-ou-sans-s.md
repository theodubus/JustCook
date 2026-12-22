<!-- socle: couche=demandes zone=publique -->
# D-0044 — Décider où vit JustCook : l'app seule, avec ou sans serveur auto-hébergé optionnel

> date : 2026-12-22 · origine : B-0006@8699b941 · lu : D-0013@8ae7562f, D-0019@2b87b419, D-0028@ac314ac3, B-0022@d7873015, B-0058@f432c65a, F-0008@f0c1a325, ADR-0004@314ec5d3

## Décision demandée

Décider où vit JustCook : une app complète sur le téléphone, avec un petit
serveur auto-hébergé optionnel plus tard ; ou l'app seule, sans serveur.

## Contexte

**Le projet.** JustCook est un assistant de cuisine open source, pour
Android d'abord : il connaît le stock, propose vite un repas faisable et
organise les courses pour que rien ne se perde.

**Le chantier.** La phase 0 tranche les choix de fond avant d'écrire les
vraies fonctions. C'est fait pour le langage de l'app, son squelette, le
modèle de données et les règles du stock. Il reste trois choix liés :
l'hébergement, la façon de synchroniser deux téléphones, et le langage du
serveur. Les deux derniers dépendent du premier.

**La question.** Je te l'avais posée le 31 octobre, trop tôt ; tu avais
demandé que chaque point vienne au moment où il sert. C'est maintenant :
l'app a son squelette ; à part un réglage du socle, tout ce qui reste de la
phase 0 attend cette réponse, donc la phase 1 aussi.

Dans les deux cas, l'app marche seule, hors ligne et sans compte : les
phases 1 à 3 (inventaire, repas du soir, semaine et courses) n'ont pas
besoin d'un serveur, et l'IA passe par le téléphone ou par une API, comme tu
l'as voulu le 1er novembre. Un serveur n'ajoute que ceci, en phase 4 :

- partager un même stock entre plusieurs téléphones, donc un foyer ;
- garder une sauvegarde chiffrée ailleurs que sur le téléphone ;
- préparer la semaine depuis un ordinateur, par une page web.

Ce serait un programme léger, sans carte graphique, à installer sur un NAS,
un mini-PC ou un VPS. Tu as dit le 1er novembre avoir une telle machine,
pour une charge légère, à n'utiliser que si c'est vraiment nécessaire.

## Éléments cités

- B-0006@8699b941 — le besoin que cette demande tranche : décider l'hébergement.
- D-0013@8ae7562f — la même question, posée le 31 octobre et retirée à ta demande, parce qu'elle venait trop tôt.
- D-0019@2b87b419 — ta réponse du 1er novembre : un NAS ou un mini-PC, sans carte graphique, pour une charge légère, si vraiment nécessaire.
- D-0028@ac314ac3 — ta réponse du 1er novembre : une IA auto-hébergée plus tard, sans priorité ; pour l'instant le téléphone ou une API.
- B-0058@f432c65a — le serveur de la phase 4 : synchronisation et sauvegardes chiffrées, installé par Docker.
- F-0008@f0c1a325 — la contrainte du cadrage : open source, auto-hébergeable, sans service payant.
- ADR-0004@314ec5d3 — la décision prise : le stock vient d'un journal de mouvements, conçu pour se fusionner entre appareils.
- B-0022@d7873015 — la suite immédiate : un prototype où deux téléphones saisissent hors ligne puis se mettent d'accord.

## Où regarder

- [L'architecture, vue d'ensemble](https://github.com/theodubus/JustCook/blob/00ca5bc8ff7dcf446ebd45c34ff2e7576b81b8ae/docs/architecture.md#vue-densemble) : le schéma montre le
  téléphone, le serveur optionnel et les services externes.

## Options

1. **L'app seule, plus un serveur optionnel** (`valider`).
   - Effort : un prototype de synchronisation maintenant, le serveur en
     phase 4.
   - Risque : un second programme à maintenir, pour toi et pour qui
     l'installe.
   - Réversible : sans perte tant que la phase 4 n'a pas commencé.
2. **L'app seule, sans serveur** (`app-seule`).
   - Effort : le plus petit ; la phase 0 est presque finie, sans prototype
     de synchronisation ni langage de serveur à choisir.
   - Risque : pas de stock partagé entre deux téléphones, pas de page web.
     Une sauvegarde reste possible, par un fichier à exporter.
   - Réversible : le stock est déjà conçu pour se fusionner plus tard, et un
     serveur peut s'ajouter ; mais la fusion n'aura pas été éprouvée tôt.

Un service en ligne payé et tenu pour tous est écarté depuis le
cadrage : il coûterait de l'argent et rendrait l'app dépendante.

## Conséquences

- **Si tu valides** : je fais le prototype à deux téléphones, puis je te
  soumets la synchronisation et le langage du serveur.
- **Avec `app-seule`** : je retire du projet le serveur, le foyer partagé et
  la page web, je corrige l'architecture, et la phase 1 peut commencer.
- **Si tu refuses** : ton texte dit ce que tu veux à la place.
- **Sans réponse** : la phase 0 reste ouverte, et la phase 1 l'attend.

## Recommandation

`valider`, si tu veux un jour partager le stock avec quelqu'un ou le voir
depuis un ordinateur ; sinon `app-seule`, plus simple.

Vérifié : la spécification que tu as approuvée prévoit déjà ce serveur
optionnel, et aucune fonction des phases 1 à 3 n'en dépend. Supposé : que le
partage du foyer vaille un second programme à maintenir ; toi seul le sais.

## Réponses possibles

- `valider` — l'app seule, plus un serveur auto-hébergé optionnel en phase 4 ; le prototype de synchronisation commence.
- `app-seule` — aucun serveur : la synchronisation, le foyer partagé et la page web sortent du projet.
- `refuser` — ni l'un ni l'autre ; ton texte dit ce que tu veux.
- `contexte-insuffisant` — la demande revient à l'agent, qui la réécrit en une demande qui la remplace.
