<!-- socle: couche=backlog zone=publique -->
# T-0003 — Un test du domaine lit tous les cas en données et passe chacun à sa règle

> statut : fait · origine : J-2026-12-22-M · après : T-0002 · besoin : B-0021 · lu : backlog@2ad474d9 · ref : J-2026-12-22-N

Le lanceur des cas d'essai en données (ADR-0003) dans les tests du domaine : il
lit les cinq fichiers de `docs/specs/` et passe chaque cas à sa règle. Les
règles s'écrivent en phase 1 (B-0024, B-0025, B-0027, B-0028).

## Fait quand

- [x] le test lit les 111 cas, et échoue si un fichier ou un cas ne se lit pas
- [x] un cas dont la règle n'est pas encore écrite est compté et nommé comme tel, jamais donné pour juste
