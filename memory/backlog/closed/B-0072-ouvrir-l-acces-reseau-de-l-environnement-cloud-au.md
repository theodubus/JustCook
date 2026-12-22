<!-- socle: couche=backlog zone=publique -->
# B-0072 — Ouvrir l'accès réseau de l'environnement cloud au kit Android, pour les prototypes

> statut : fait · origine : J-2026-11-02-E · pour : humain · lu : backlog@d67feb3b, B-0018@98d8fd89, B-0019@15fc4758, D-0026@3399cd80 · ref : J-2026-11-06-A

Les deux prototypes du framework (B-0018, B-0019) se construisent pour
Android : il faut le kit Android (outils en ligne de commande, plateforme,
outils de compilation), qui se télécharge depuis dl.google.com. Le proxy de
l'environnement cloud refuse cet hôte ; Gradle, Maven, pub.dev et le
stockage Google où vit Flutter répondent. Seul Théo change la politique
réseau de l'environnement, comme pour B-0071 : https://code.claude.com/docs/en/cloud-environments#network-access

Les mesures, elles, se font sur les téléphones que Théo branche (D-0026) :
l'app construite ici s'installe sur ses téléphones.

## Satisfait quand

- [x] dl.google.com répond depuis la session
