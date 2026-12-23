<!-- socle: couche=backlog zone=publique -->
# T-0041 — Signer l'app de développement d'une clé fixe, pour qu'une correction s'installe par-dessus

> statut : fait · origine : J-2026-12-23-AD · besoin : B-0089 · lu : backlog@96534425 · ref : J-2026-12-23-AE

Une clé de signature pour les seules versions de développement, la même partout.
`proto/essai-lecture` en porte déjà une, `essai.keystore`, au mot de passe public : elle
montre comment faire. Une décision écrit ce que cette clé signe, ce qu'elle ne signera
jamais, et ce qu'on risque à la publier avec le dépôt (B-0065).

## Fait quand

- [x] deux constructions, sans clé de débogage dans `~/.android`, portent la même signature, et un contrôle le vérifie
- [x] une décision dit ce que la clé ne signera jamais, et comment passer un jour à une version publiée sans perdre le stock
