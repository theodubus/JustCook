<!-- socle: couche=backlog zone=publique -->
# B-0071 — Ouvrir l'accès réseau de l'environnement cloud aux sources de photos du corpus

> statut : fait · origine : J-2026-11-02-D · pour : humain · lu : backlog@5b7db2ad, B-0017@732706b8 · ref : J-2026-11-06-A

Le corpus du banc (B-0017) part de photos sous licence libre que l'agent
télécharge. Le proxy de l'environnement cloud de la session refuse les
hôtes qu'il faut : commons.wikimedia.org (et upload.wikimedia.org, où vivent
les fichiers), world.openfoodfacts.org et images.openfoodfacts.org. Seul
Théo change la politique réseau de l'environnement : dans le menu de
l'environnement cloud, en haut de la session, « Edit », puis Network access
(un niveau plus large, ou ces hôtes ajoutés aux domaines autorisés, la case
des gestionnaires de paquets laissée cochée). La marche à suivre :
https://code.claude.com/docs/en/cloud-environments#network-access

## Satisfait quand

- [x] commons.wikimedia.org et upload.wikimedia.org répondent depuis la session
- [x] world.openfoodfacts.org et images.openfoodfacts.org répondent depuis la session
