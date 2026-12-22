<!-- socle: couche=backlog zone=publique -->
# T-0017 — L'app charge le référentiel dans sa base, au premier lancement et à chaque version qui le change

> statut : ouvert · origine : J-2026-12-22-AI · après : T-0016 · besoin : B-0026 · lu : backlog@2b6b3fb3

Les identifiants viennent de la clé de l'aliment (UUID v5,
docs/specs/modele-de-donnees.md) : le même aliment est le même sur tous les
appareils, et un chargement répété n'en crée pas un second.

## Fait quand

- [ ] un test ouvre une base neuve et y trouve chaque aliment du référentiel, sous son identifiant attendu
- [ ] un test demande la durée d'un aliment du référentiel là où il n'en a pas (des anchois au placard) : la réponse est un refus, pas la durée de sa catégorie
- [ ] un test charge une version plus récente : les aliments changés suivent, ceux que l'utilisateur a créés ne bougent pas
- [ ] un test retire un aliment du référentiel : les lots qui le citent gardent leur nom
