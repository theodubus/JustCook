<!-- socle: couche=backlog zone=publique -->
# B-0089 — Mettre à jour l'app sur le téléphone sans perdre le stock qu'on y a saisi

> statut : fait · origine : J-2026-12-23-AD · lu : backlog@96534425 · ref : J-2026-12-23-AE

Android n'installe une version par-dessus une autre que si la même clé les signe. Le module
`app/android` n'en déclare aucune : chaque machine qui construit l'APK s'en fabrique une, et
chaque session cloud est une machine neuve. Une correction livrée après le premier essai
(B-0082) obligerait donc Théo à désinstaller, ce qui efface son stock : l'app ne se sauvegarde
nulle part (`allowBackup` est à `false`).

## Satisfait quand

- [x] une version construite sur une autre machine s'installe par-dessus celle du téléphone, et le stock y est encore
- [x] la clé qui signera une version publiée n'est pas dans le dépôt
