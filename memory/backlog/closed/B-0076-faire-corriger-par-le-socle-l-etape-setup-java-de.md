<!-- socle: couche=backlog zone=publique -->
# B-0076 — Faire corriger par le socle l'étape setup-java de sa CI, qui échoue sans fichier Gradle

> statut : fait · origine : J-2026-11-10-C · pour : humain · lu : backlog@8e3ebb55 · ref : J-2026-12-22-E

La CI du socle 0.2.0 échoue sur JustCook avant tout contrôle : l'étape
`actions/setup-java@v5` de l'adaptateur Kotlin maintenu demande le cache de
Gradle (`cache: gradle`), et ce cache exige un fichier Gradle, que le dépôt
n'a pas encore (J-2026-11-10-C). La pull request 11, qui porte la mise à
jour, ne peut donc pas être fusionnée.

La correction revient au socle, dans sa propre session : par exemple, ne
pas demander le cache, ou ne poser l'étape Java que si le dépôt a un
fichier Gradle. Puis une mise à jour du socle ici.

## Satisfait quand

- [x] le socle publie une version dont la CI passe sur un dépôt sans fichier Gradle
- [x] JustCook est mis à jour, et la CI de sa pull request est verte
