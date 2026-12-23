<!-- socle: couche=backlog zone=publique -->
# T-0017 — L'app charge le référentiel dans sa base, au premier lancement et à chaque version qui le change

> statut : fait · origine : J-2026-12-22-AI · après : T-0016 · besoin : B-0026 · lu : backlog@2b6b3fb3 · ref : J-2026-12-23-A

Les identifiants viennent de la clé de l'aliment (UUID v5,
docs/specs/modele-de-donnees.md) : le même aliment est le même sur tous les
appareils, et un chargement répété n'en crée pas un second.

## Fait quand

- [x] un test ouvre une base neuve et y trouve chaque aliment du référentiel, sous son identifiant attendu
- [x] un test demande la durée d'un aliment du référentiel là où il n'en a pas (des anchois au placard) : la réponse est un refus, pas la durée de sa catégorie
- [x] un test charge une version plus récente : les aliments changés suivent, ceux que l'utilisateur a créés ne bougent pas
- [x] un test retire un aliment du référentiel : les lots qui le citent gardent leur nom
