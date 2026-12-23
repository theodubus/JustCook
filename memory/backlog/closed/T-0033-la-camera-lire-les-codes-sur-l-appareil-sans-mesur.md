<!-- socle: couche=backlog zone=publique -->
# T-0033 — La caméra : lire les codes sur l'appareil, sans mesure d'usage, et remplir la liste

> statut : fait · origine : D-0060@1e272ed2 · besoin : B-0032 · après : T-0032 · lu : backlog@0ca248ba · ref : ce commit

Les règles 2 et 3, et la caméra en haut de l'écran de validation. La bibliothèque se
choisit ici, en ADR : elle lit sur l'appareil et n'envoie aucune mesure d'usage
(J-2026-12-23-K compare ML Kit et zxing-cpp).

## Fait quand

- [x] « Scanner », à l'accueil, ouvre la caméra ; refusée, l'écran garde « Sans code-barres »
- [x] un code tenu devant la caméra ne compte qu'une fois ; sorti de l'image une seconde, il compte de nouveau
- [x] une lecture faite moins de trois secondes après un appui sur la fiche ne la referme pas
- [x] la bibliothèque choisie n'envoie rien, et la décision dit comment c'est vérifié
- [x] l'APK se construit
