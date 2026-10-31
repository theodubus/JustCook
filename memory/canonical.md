<!-- socle: couche=canonique zone=publique -->
# Mémoire canonique

L'état vérifié du projet : un fait par entrée, avec son statut et sa preuve.
Un fait ne change qu'avec une référence de preuve nouvelle ; réfuté, il est
barré et conservé. Lue à chaque session : elle reste sous son budget, et ce
qui n'a plus à être lu à chaque fois s'archive dans le journal.

## F-0001 — But du projet : rendre la décision du repas du soir quasi instantanée et réduire le gaspillage

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#contexte-et-problème

Le cadrage le dit : l'outil existe pour rendre la décision du soir quasi
instantanée et réduire le gaspillage, sans que la tenue de l'inventaire
devienne une corvée. Le problème n'est pas le manque de recettes, mais
l'absence de lien entre le stock, ce qui presse, l'envie du moment et les
courses. Se valide par la question 1 de D-0001.

## F-0002 — Objectif : une proposition de repas pertinente en moins de 30 secondes d'interaction

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#vision-objectifs-et-principes

Objectif mesurable du cadrage, à valider après un mois d'usage réel. Se
mesure en chronométrant l'interaction, de la requête à la proposition retenue.

## F-0003 — Objectif : une mise à jour d'inventaire, ajout ou consommation, en moins de 10 secondes

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#vision-objectifs-et-principes

Objectif mesurable du cadrage, à valider après un mois d'usage réel.

## F-0004 — Objectif : un inventaire dont l'écart avec la réalité reste tolérable sans saisie systématique

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#vision-objectifs-et-principes

Objectif du cadrage, à valider après un mois d'usage réel. Le cadrage nomme
la dérive de l'inventaire comme risque principal du projet, et prévoit de
mesurer l'écart lors d'un contrôle mensuel. Le seuil « tolérable » n'est pas
chiffré.

## F-0005 — Objectif : une baisse visible des produits jetés, suivie par l'app elle-même

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#vision-objectifs-et-principes

Objectif du cadrage, à valider après un mois d'usage réel ; la perte est un
type de mouvement du modèle de données (F-0014).

## F-0006 — Contrainte : chaque fonctionnalité se juge au nombre de gestes qu'elle coûte

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#vision-objectifs-et-principes

Principe directeur 1, « friction minimale avant tout » : l'inventaire tolère
l'imprécision plutôt qu'exiger l'exactitude. L'app devine, puis demande
confirmation au bon moment (stratégie anti-friction du cadrage).

## F-0007 — Contrainte : qualité long terme, pas de MVP bâclé

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#vision-objectifs-et-principes

Principe directeur 2 : pas d'urgence d'usage, donc une architecture pensée
pour durer et être reprise par d'autres.

## F-0008 — Contrainte : open source sur GitHub, auto-hébergeable, sans service payant

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#vision-objectifs-et-principes

Principe directeur 3. La section « Architecture et hébergement » du cadrage
écarte le cloud managé pour la même raison. La licence reste à choisir.

## F-0009 — Contrainte : IA locale par défaut, fournisseurs cloud en option avec la clé de l'utilisateur

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#vision-objectifs-et-principes

Principe directeur 4, « IA locale quand elle suffit, BYOK sinon » : vie privée
et coût nul par défaut. Le cadrage prévoit une couche « fournisseur d'IA » à
trois niveaux interchangeables (téléphone, serveur personnel, cloud BYOK).

## F-0010 — Contrainte : l'IA ne fait que percevoir et créer, les calculs sont du code déterministe testé

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#ia--local-dabord-byok-en-renfort

Le calcul du stock, les conversions d'unités, le score des recettes et
l'agrégation des courses sont des règles testables, hors IA. Toute sortie
d'IA passe par un schéma JSON strict, puis par un écran de validation :
l'IA propose, l'utilisateur confirme.

## F-0011 — Contrainte : français d'abord, internationalisation dès l'architecture

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#vision-objectifs-et-principes

Principe directeur 5 : aucune chaîne en dur ; unités et noms d'aliments
localisables.

## F-0012 — Contrainte : Android d'abord, iOS ensuite sans réécriture

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#vision-objectifs-et-principes

Principe directeur 6 : le socle technique de l'app doit permettre iOS sans
réécriture. Le framework mobile reste à choisir.

## F-0013 — Contrainte : données locales par défaut, aucune télémétrie, aucune clé dans le dépôt

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#risques-et-parades

Parade du cadrage contre l'exposition des données personnelles : l'envoi vers
le cloud n'a lieu que si l'utilisateur active le BYOK. Les clés BYOK restent
chiffrées côté utilisateur, jamais dans le dépôt (section « IA : local
d'abord, BYOK en renfort »).

## F-0014 — Décision : le stock est la somme d'un journal de mouvements en ajout seul

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#modèle-de-données

Le stock ne s'écrase pas : chaque mouvement (ajout, consommation, perte,
ajustement) est immuable et porte sa source. Ce choix sert la correction des
erreurs de reconnaissance, l'apprentissage des habitudes et la
synchronisation : chaque entité a un UUID et une date de modification, et des
événements se fusionnent sans arbitrer de conflits.

## F-0015 — Décision : l'aliment canonique est séparé du produit du commerce, en unités normalisées

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#modèle-de-données

La recette demande « crème fraîche », le stock contient un produit de marque.
Les quantités se normalisent en masse, volume ou pièce, avec des conversions
par aliment (1 œuf ≈ 60 g), pour comparer recette et stock. Le modèle prévoit
dès le départ les étiquettes de régime et les allergènes, même si les régimes
sont reportés.

## F-0016 — Contrainte : les données d'Open Food Facts sont sous licence ODbL

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#existant-et-intégrations

Lecture anonyme ; attribution obligatoire, et toute base dérivée publiée
reste sous ODbL. Selon le cadrage, un cache local des produits scannés suffit
et reste compatible.

## F-0017 — Contrainte : Bring! n'a pas d'API publique, son intégration reste un connecteur optionnel

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#existant-et-intégrations

L'accès passe par la bibliothèque Python non officielle bring-api, qui peut
casser à tout moment : un export texte ou le partage Android servent de
secours.

## F-0018 — Méthode : chaque phase se termine par deux semaines d'usage réel avant la suivante

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.md#risques-et-parades

Parade du cadrage contre un périmètre qui gonfle. Les phases n'ont pas de
date ; l'inventaire vient en premier, car toutes les autres briques en
dépendent (section « Roadmap »). Le détail des six phases était un contenu
intégré, perdu à l'export du document archivé.

## F-0019 — Méthode : la roadmap enchaîne cinq phases puis un « plus tard », séparés par cinq portes d'usage réel

> statut : supposé · source : fichier:memory/archives/806c4323-Cadrage___Assistant_cuisine_1.contenus-integres.md#roadmap--6-phases-5-portes-dusage-réel

Le schéma de la roadmap, retrouvé dans l'original du cadrage (J-2026-10-31-E),
complète F-0018. Phase 0, fondations : prototypes, choix du framework,
modèle de données, CI, banc d'essai IA. Phase 1, inventaire sans friction.
Phase 2, repas du soir. Phase 3, semaine et courses. Phase 4, partage et
publication (serveur, foyer, iOS, dépôt public, licence). Plus tard, régimes
et nutrition. Les cinq portes, une après chaque phase, se franchissent sur un
critère d'usage réel ; leur texte exact est dans l'archive.
