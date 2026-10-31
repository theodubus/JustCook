# Cadrage – Assistant cuisine

Oct 29, 2026 · @Théo

## Contexte et problème

Le soir, décider quoi cuisiner coûte plus d'énergie que cuisiner. Le problème n'est pas le manque de recettes mais l'absence d'un lien entre ce que j'ai, ce qui presse, mon envie du moment et ce que j'achète.

Les irritants concrets :

- **Panne d'idées** : je retombe sur les mêmes plats ou je commande.
- **Inventaire flou** : je ne sais plus ce qu'il reste dans les placards, ni en quelle quantité (10 g ou 200 g de beurre, ça change la recette).
- **Gaspillage** : des produits périment faute d'avoir été vus à temps.
- **Contexte variable** : certains soirs 10 minutes maximum, d'autres soirs l'envie de cuisiner ; faim très variable.
- **Courses déconnectées** : au supermarché, je ne sais pas quoi acheter ; les conditionnements (300 g pour une recette qui en demande 60 g) créent des restes non planifiés.

L'outil existe pour une raison : rendre la décision du soir quasi instantanée et réduire le gaspillage, sans que la tenue de l'inventaire devienne une corvée.

## Vision, objectifs et principes

**Vision** : un assistant de cuisine qui connaît mon stock, me propose en quelques secondes un repas adapté à mon envie et mon temps, et organise mes courses pour que rien ne se perde.

**Objectifs mesurables** (à valider après 1 mois d'usage réel) :

- Une proposition de repas pertinente en moins de 30 secondes d'interaction.
- Une mise à jour d'inventaire (ajout ou consommation) en moins de 10 secondes.
- Un inventaire dont l'écart avec la réalité reste tolérable sans saisie systématique.
- Une baisse visible des produits jetés (suivie par l'app elle-même).

**Principes directeurs** :

1. **Friction minimale avant tout** : chaque fonctionnalité est jugée sur le nombre de gestes qu'elle coûte. L'inventaire doit tolérer l'imprécision plutôt qu'exiger l'exactitude.
2. **Qualité long terme, pas de MVP bâclé** : pas d'urgence d'usage, donc une architecture pensée pour durer et être reprise par d'autres.
3. **Open source et auto-hébergeable** : publié sur GitHub, utilisable par d'autres sans dépendre d'un service payant.
4. **IA locale quand elle suffit, BYOK sinon** : vie privée et coût nul par défaut, fournisseurs cloud en option avec la clé de l'utilisateur.
5. **Français d'abord, i18n dès l'architecture** : aucune chaîne en dur, unités et noms d'aliments localisables.
6. **Android d'abord, iOS ensuite** : un socle qui permet iOS sans réécriture.

## Utilisateurs et scénarios

L'utilisateur principal cuisine le plus souvent seul, parfois à deux. À terme, l'app doit servir des foyers de toute taille, avec un inventaire partagé entre plusieurs membres.

| Scénario | Moment | Ce que fait l'utilisateur | Ce que rend l'app |
| --- | --- | --- | --- |
| Repas du soir | En rentrant, 19 h | Dit « un truc chaud, 15 min, pas très faim » | 2 à 3 propositions faisables avec le stock, priorité aux produits qui périment |
| Retour de courses | Cuisine, sacs posés | Prend une photo du ticket ou des produits | Liste d'articles reconnus à valider en un geste, dates de péremption estimées |
| Fin de repas | Après cuisson | « J'ai fait la recette » ou « j'ai fini le lait » | Décrément automatique du stock, sans saisie |
| Planification | Week-end, sur ordi ou téléphone | Choisit 3 à 5 repas pour la semaine | Menus qui partagent les ingrédients frais, liste de courses envoyée vers Bring! |
| Au supermarché | Rayon | Consulte la liste, ajoute un produit hors liste | Liste à jour ; l'achat imprévu est suggéré dans les menus suivants |
| Recette coup de cœur | N'importe quand | Partage un lien ou une photo de recette | Recette importée, structurée, ajoutée aux favoris |
| Inventaire initial | Une fois | Fait le tour des placards, frigo, congélateur | Stock de départ, saisi par photo et voix plutôt qu'au clavier |

## Périmètre fonctionnel

Le périmètre couvre six modules qui partagent un seul modèle de données. Les régimes alimentaires et la nutrition sont explicitement reportés, mais le modèle les anticipe.

| Module | Inclus | Reporté ou exclu |
| --- | --- | --- |
| **Inventaire** | Produits, quantités, unités, emplacement (frigo, placard, congélateur), date de péremption réelle ou estimée, statut ouvert / entamé | Suivi du prix, gestion de plusieurs lieux de stockage hors domicile |
| **Proposition de repas** | Requête en langage naturel (envie, temps, faim, nombre de personnes), score basé sur stock et péremption, 3 sources : favoris, recherche en ligne, recette générée | Mode « cuisine guidée » pas à pas avec minuteurs (phase ultérieure) |
| **Bibliothèque de recettes** | Import depuis URL ou photo, favoris, notes et historique « déjà fait », mise à l'échelle des portions | Réseau social, partage public de recettes |
| **Planification semaine** | Choix de N repas, optimisation des restes de conditionnement (ex. 60 g utilisés sur 300 g achetés), répartition des produits frais en début de semaine | Planification au mois, batch cooking avancé |
| **Courses** | Liste générée depuis le plan moins le stock, regroupement par rayon, export vers Bring! ou une note | Commande en ligne en drive, comparaison de prix |
| **Saisie multimodale** | Voix, photo de produits, photo de ticket, code-barres, validation en un geste | Balance connectée, capteurs dans le frigo |
| **Plus tard : régimes** | Modèle prêt (allergènes, étiquettes végétarien, sans gluten, etc.) | Calcul nutritionnel détaillé, objectifs caloriques |

## Stratégie anti-friction

Le pari central : un inventaire « assez juste » tenu presque sans saisie vaut mieux qu'un inventaire exact que personne ne maintient. L'app doit donc deviner, puis demander confirmation au bon moment, plutôt qu'exiger une saisie.

**1. Accepter l'imprécision dans le modèle**

- Chaque stock porte un **niveau de confiance** qui baisse avec le temps et remonte à chaque confirmation.
- Deux modes de quantité : précis (« 250 g ») quand ça compte, ou par niveau (« plein, entamé, presque fini ») pour les produits de base.
- Les suggestions intègrent le doute : « il te reste probablement du beurre, à vérifier ».

**2. Faire entrer les produits sans clavier**

- **Photo du ticket de caisse** : le canal le plus rentable, tout l'achat en une photo, avec quantités et conditionnements.
- **Photo des produits** posés sur la table, pour les achats sans ticket (marché).
- **Code-barres** pour un produit isolé, enrichi par Open Food Facts.
- **Voix** : « j'ai acheté deux poireaux et un pack de six œufs ».
- **Synchronisation Bring!** : un article coché sur la liste de courses devient un achat probable à confirmer.
- Chaque entrée aboutit à un écran de validation en un geste, corrigeable par la voix.

**3. Faire sortir les produits sans y penser**

- **Recette cuisinée** : valider « j'ai fait cette recette » décrémente tous ses ingrédients, ajustable (« j'ai mis tout le beurre »).
- **Voix libre** : « j'ai fini le lait », « j'ai jeté la salade ».
- **Consommation estimée** pour les produits récurrents (lait, café) à partir de l'historique d'achat.
- **Péremption passée** : le produit est marqué douteux, pas supprimé.

**4. Réconcilier par petites questions**

- Au plus 1 à 2 questions courtes par jour, au moment où l'app est ouverte : « il reste encore des champignons ? ».
- Priorité aux produits à forte valeur pour les suggestions (frais, entamés, chers) et à faible confiance.
- Le repas non saisi est rattrapé le lendemain : « hier tu n'as rien cuisiné avec l'app, tu as mangé quoi ? », une réponse vocale suffit.

**5. Dates de péremption estimées par défaut**

- Durée de conservation par catégorie (viande hachée 1 à 2 jours, carottes 2 à 3 semaines), corrigée si l'utilisateur photographie la DLC.
- Durée réduite automatiquement quand un produit est ouvert.

**6. Inventaire initial en mode « tour de cuisine »**

- Photo par étagère, détection multi-produits, puis complément vocal. Objectif : 20 minutes pour une cuisine standard.

**7. Raccourcis d'accès**

- Widget Android, tuile de réglages rapides, partage depuis la galerie ou le navigateur vers l'app.

## Modèle de données

Le stock n'est pas une valeur qu'on écrase mais la somme d'un journal de mouvements. Ce choix permet de corriger une erreur de reconnaissance, d'apprendre les habitudes de consommation et d'expliquer chaque chiffre.

| Entité | Rôle | Champs clés |
| --- | --- | --- |
| **Aliment** | Notion canonique (« beurre doux »), indépendante de la marque | nom localisé, catégorie, rayon, durée de conservation fermé / ouvert, densité, poids moyen d'une pièce, étiquettes régime et allergènes |
| **Produit** | Article du commerce rattaché à un aliment | code-barres, marque, conditionnement (ex. 250 g), lien Open Food Facts |
| **Lot de stock** | Ce que j'ai physiquement | aliment, quantité ou niveau, unité, emplacement, date d'achat, DLC réelle ou estimée, ouvert le, confiance, dernière confirmation |
| **Mouvement** | Journal immuable des changements | lot, type (ajout, consommation, perte, ajustement), quantité, source (ticket, photo, voix, recette, estimation), auteur, horodatage |
| **Recette** | Favorite, importée ou générée | titre, source, portions, temps actif et total, étapes, étiquettes, note perso, historique de réalisation |
| **Ingrédient de recette** | Lien recette → aliment | aliment, quantité, unité, optionnel ou remplaçable |
| **Plan de repas** | Repas prévus sur une période | date, recette, portions, statut (prévu, fait, sauté) |
| **Article de courses** | Besoin d'achat | aliment, quantité, raison (plan, récurrence, manuel), état de sync Bring! |
| **Foyer et membre** | Partage et préférences | membres, goûts, aversions, régimes, nombre de couverts par défaut |

**Choix structurants** :

- **Unités normalisées** en masse, volume ou pièce, avec conversions par aliment (1 œuf ≈ 60 g, 1 c. à soupe de farine ≈ 10 g). C'est indispensable pour comparer recette et stock.
- **Aliment canonique séparé du produit** : la recette demande « crème fraîche », le stock contient « Président 20 cl ».
- **Synchronisation hors ligne** : chaque entité porte un identifiant global (UUID) et une date de modification, pour l'usage sans réseau et le partage dans un foyer.
- **Référentiel d'aliments initialisé** depuis une source ouverte (Open Food Facts pour les produits, une table de conservation pour les durées), enrichi par l'usage.

## IA : local d'abord, BYOK en renfort

Le local est crédible en 2026 pour la plupart des tâches, à condition de ne pas confier à l'IA ce que du code déterministe fait mieux. Recommandation : une couche d'abstraction « fournisseur d'IA » avec trois niveaux interchangeables, et un banc d'essai sur tes propres photos pour trancher par tâche.

**Ce que l'IA ne fait pas** : calcul du stock, conversions d'unités, score des recettes selon stock et péremption, agrégation de la liste de courses. Ce sont des règles testables. L'IA sert à deux choses seulement : **percevoir** (photo, voix, texte libre vers données structurées) et **créer** (recette inventée, adaptation, reformulation).

| Tâche | Difficulté | Sur le téléphone | Serveur perso (GPU 8 à 16 Go) | BYOK cloud |
| --- | --- | --- | --- | --- |
| Commande vocale vers action (« j'ai fini le lait ») | Faible | Oui, petit modèle multimodal | Oui | Inutile |
| Code-barres | Nulle (pas d'IA) | Oui | — | — |
| Ticket de caisse | Moyenne : libellés abrégés propres à chaque enseigne | Possible, à valider | Oui, modèle vision 8B | Oui, le plus fiable |
| Photo de plusieurs produits | Moyenne à forte (vrac, fruits, légumes) | Limité | Oui, avec validation | Oui |
| Import de recette depuis une URL | Faible : données structurées sur la plupart des sites | Oui | Oui | En secours |
| Recette inventée avec contraintes de stock | Forte : cohérence culinaire | Non | Correct avec un modèle 26B et plus | Meilleure qualité |

**État de l'art utile au projet** :

- Gemma 4 (Apache 2.0, avril 2026) existe en tailles E2B et E4B pensées pour le téléphone ; Google annonce E2B sous 1,5 Go de mémoire sur certains appareils, un décodage contraint pour des sorties structurées fiables, et un accès système via Android AICore ([Google Developers Blog](https://developers.googleblog.com/bring-state-of-the-art-agentic-skills-to-the-edge-with-gemma-4/)).
- Sur serveur, les comparatifs récents placent Qwen3-VL 8B et Gemma 4 parmi les meilleurs modèles de vision locaux, servis par Ollama, avec l'OCR de documents comme point fort ([comparatif PromptQuorum](https://www.promptquorum.com/power-local-llm/local-vision-models-llava-ollama-2026)).

**Conséquences pour l'architecture** :

- Toutes les sorties d'IA passent par un **schéma JSON strict** puis par un écran de validation ; l'IA propose, l'utilisateur confirme.
- L'app **apprend les correspondances** (libellé de ticket « CR FR EP 30% 20CL » vers « crème fraîche épaisse ») : après quelques tickets, la plupart des lignes se résolvent sans IA.
- Un **banc d'essai** versionné dans le dépôt (30 tickets, 30 photos, 20 requêtes de repas annotés) mesure chaque fournisseur et empêche les régressions.
- Les clés BYOK restent chiffrées côté utilisateur ; jamais de clé dans le dépôt.

## Architecture et hébergement

Recommandation : une app **local-first** complète sur le téléphone, plus un **serveur auto-hébergé optionnel**. C'est le seul choix qui sert à la fois ton usage (réactivité, hors ligne, vie privée) et un public GitHub qui n'a pas forcément de serveur. Le cloud managé est écarté : il crée un coût et une dépendance contraires à l'esprit open source.

&#91;embedded content: architecture cible · téléphone, serveur optionnel, services externes\]

Sans serveur, l'app appelle directement Open Food Facts et le fournisseur BYOK ; avec serveur, elle gagne le partage en foyer, l'IA lourde locale, Bring! et l'interface web. Le journal de mouvements en ajout seul rend la synchronisation simple : on fusionne des événements au lieu d'arbitrer des conflits.

## Existant et intégrations

Aucun outil open source ne réunit inventaire tolérant, saisie par IA et proposition contextuelle du soir : Grocy gère le stock, Mealie et Tandoor les recettes, sans pont naturel entre les deux. Recommandation : construire une app dédiée, en s'appuyant sur les sources de données ouvertes et en offrant l'import depuis ces outils.

| Outil | Point fort | Ce qui manque ici | Usage dans le projet |
| --- | --- | --- | --- |
| [Grocy](https://github.com/grocy/grocy) | Stock par emplacement, DLC, codes-barres, historique de consommation, API REST | Saisie manuelle exigeante, interface mobile peu optimisée, pas d'IA | Référence fonctionnelle pour le modèle de stock ; import possible |
| [Mealie](https://sumguy.com/mealie-vs-tandoor-vs-grocy/) | Import de recettes par URL très réussi, planning, liste de courses | Aucun inventaire ni DLC | Import de la bibliothèque de recettes |
| [Tandoor](https://sumguy.com/mealie-vs-tandoor-vs-grocy/) | Planning par type de repas, listes agrégées par rayon, conversions d'unités | Pas d'inventaire | Inspiration pour l'agrégation des courses |
| [KitchenOwl](https://www.hostinger.com/applications/kitchenowl) | Listes partagées temps réel, apps Android et iOS, multi-foyers | Inventaire simple, pas d'IA | Inspiration pour le partage en foyer |
| [Bring!](https://pypi.org/project/bring-api) | Liste de courses que tu utilises déjà | Pas d'API officielle | Export et lecture des articles cochés via la bibliothèque non officielle `bring-api` |
| [Open Food Facts](https://world.openfoodfacts.org) | Base ouverte de produits par code-barres : nom, marque, conditionnement, allergènes | Couverture partielle des produits frais et du vrac | Enrichissement des produits scannés |

**Points d'attention** :

- **Bring!** n'a pas d'API publique ; l'accès passe par une bibliothèque Python non officielle, aussi utilisée par l'intégration Home Assistant ([bring-api](https://pypi.org/project/bring-api)). Elle peut casser à tout moment : l'intégration doit être un connecteur optionnel, avec un export texte ou partage Android en secours.
- **Open Food Facts** est en lecture anonyme sous licence ODbL : attribution obligatoire, et toute base dérivée publiée reste sous ODbL ([conditions d'usage](https://apify.com/synthetic.ia/openfoodfacts-nutrition)). Un cache local des produits scannés suffit et reste compatible.

## Roadmap

Le projet avance par phases sans date, chacune validée par un usage réel. L'inventaire vient en premier, car toutes les autres briques en dépendent ; la qualité long terme prime sur la vitesse, comme demandé.

&#91;embedded content: roadmap · 6 phases, 5 portes d'usage réel\]

Les régimes restent hors des phases actives, mais le modèle de données les prévoit dès la phase 0 (étiquettes et allergènes par aliment).

## Risques et parades

Le risque principal n'est pas technique : c'est un inventaire qui dérive, perd la confiance de l'utilisateur, et rend toutes les suggestions fausses. La moitié des parades vise ce seul risque.

| Risque | Impact | Parade |
| --- | --- | --- |
| L'inventaire dérive et l'app est abandonnée | Critique | Niveau de confiance par lot, questions de réconciliation, mesure de l'écart lors d'un contrôle mensuel |
| Lecture des tickets peu fiable en local | Fort | Apprentissage des correspondances par enseigne, BYOK en secours, banc d'essai |
| Modèles locaux trop lourds pour les téléphones milieu de gamme | Moyen | Trois niveaux d'IA interchangeables, détection des capacités de l'appareil |
| L'intégration Bring! casse | Moyen | Connecteur optionnel, export texte et partage Android en secours |
| Recette générée incohérente ou risquée (cuisson de la volaille, allergènes) | Fort | Règles de sécurité alimentaire vérifiées par du code, mention « recette générée », note après réalisation |
| Périmètre qui gonfle, projet jamais utilisable | Fort | Chaque phase se termine par un usage réel de 2 semaines avant la suivante |
| Dette technique du code généré par IA | Moyen | Spécifications avant code, tests sur la logique métier, décisions d'architecture écrites, revue de chaque PR |
| Données personnelles exposées (photos, habitudes) | Moyen | Données locales par défaut, envoi cloud seulement si BYOK activé, aucune télémétrie |

## Décisions à prendre

Cinq décisions conditionnent le démarrage de la phase 0 ; chacune a une recommandation, à confirmer ou infirmer par un prototype court.

| Décision | Options | Recommandation | Comment trancher |
| --- | --- | --- | --- |
| Framework mobile | Flutter, Kotlin + Compose Multiplatform, React Native | Flutter : un seul code Android, iOS et web, plugins caméra et ML matures | Prototype de 3 jours : caméra, code-barres, Gemma 4 sur ton téléphone, dans les 2 frameworks finalistes |
| Hébergement | Local-first seul, serveur auto-hébergé seul, cloud managé | Local-first avec serveur auto-hébergé optionnel (voir Architecture) | Validé si l'app reste utile sans serveur |
| Synchronisation | Bibliothèque de sync SQLite, sync maison sur journal de mouvements | Sync maison : le journal est en ajout seul, donc fusionnable sans conflit | Prototype à 2 appareils |
| Langage du serveur | Python, TypeScript, Kotlin | Python (FastAPI) : `bring-api`, Open Food Facts et Ollama y sont natifs | — |
| Licence | MIT, Apache 2.0, AGPL v3 | AGPL v3 si tu veux que les forks hébergés restent ouverts ; MIT si tu vises l'adoption maximale | Choix de valeurs, à faire avant le premier commit public |

**Questions ouvertes** :

- [ ] Quel téléphone Android sert de référence (mémoire, puce) pour l'IA embarquée ?
- [ ] As-tu déjà un serveur domestique (NAS, mini-PC) et un GPU disponible ?
- [ ] Quelles enseignes fréquentes-tu ? Le banc d'essai de tickets doit les couvrir.
- [ ] Bring! est-il partagé avec d'autres personnes, et doit-il rester la liste de référence ?
- [ ] Quelles sources de recettes en ligne privilégier (sites français) ?
- [ ] Comment tu veux être sollicité : notifications, ou uniquement à l'ouverture de l'app ?

## Méthode de travail avec Claude Code

Ton rôle est celui d'un responsable produit et architecte : tu écris ou valides les spécifications, Claude Code implémente, et chaque changement passe par une revue. La qualité vient du cadre fourni, pas de la vitesse.

1. **Documents de référence dans le dépôt**
   - `CLAUDE.md` : conventions, commandes, architecture, ce qu'il ne faut jamais faire.
   - `docs/adr/` : une fiche par décision d'architecture (contexte, choix, alternatives).
   - `docs/specs/` : une spécification par fonctionnalité, écrite et validée avant le code.
2. **Domaine métier isolé et testé en premier** : calcul du stock, conversions, estimation des DLC, score des recettes et agrégation des courses sont du code pur, couvert par des tests avant toute interface.
3. **Banc d'essai IA** dans le dépôt, lancé en CI sur chaque changement de prompt ou de modèle.
4. **Petites tâches, petites PR** : une fonctionnalité découpée en tâches de quelques heures, une PR par tâche, CI verte obligatoire.
5. **Usage réel à chaque fin de phase** : tes retours d'usage deviennent des tickets priorisés, avant de passer à la phase suivante.

Prochaine étape concrète : transformer ce cadrage en spécifications de la phase 0 et en `CLAUDE.md` initial.

## Sources

- [Mealie vs Tandoor vs Grocy Kitchen Stack](https://sumguy.com/mealie-vs-tandoor-vs-grocy/), SumGuy's Ramblings, mis à jour en septembre 2026
- [Bring state-of-the-art agentic skills to the edge with Gemma 4](https://developers.googleblog.com/bring-state-of-the-art-agentic-skills-to-the-edge-with-gemma-4/), Google Developers Blog, avril 2026
- [Local vision models 2026](https://www.promptquorum.com/power-local-llm/local-vision-models-llava-ollama-2026), PromptQuorum
- [bring-api](https://pypi.org/project/bring-api), bibliothèque Python non officielle
- [Open Food Facts](https://world.openfoodfacts.org), base ouverte de produits (ODbL)
