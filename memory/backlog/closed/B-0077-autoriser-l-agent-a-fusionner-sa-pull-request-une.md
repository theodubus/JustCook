<!-- socle: couche=backlog zone=publique -->
# B-0077 — Autoriser l'agent à fusionner sa pull request : une ligne de la politique, que seul Théo change

> statut : fait · origine : D-0040 · pour : humain · lu : backlog@ed0315f9 · ref : ce commit

Théo veut que l'agent fusionne lui-même ses pull requests (D-0040). Le hook
le refuse aujourd'hui : la politique, `.socle/policy.toml`, ne règle pas la
liste des actions externes interdites, et celle du socle, prise par défaut,
contient la fusion. Seul Théo modifie ce fichier.

La ligne à poser est celle du socle : sa liste, moins la fusion. Essayée en
mémoire sur le fichier actuel, le 22 décembre 2026 : la fusion devient
permise, les autres actions de la liste restent refusées.

## Ce que fait Théo

1. Ouvrir dans un navigateur
   <https://github.com/theodubus/JustCook/edit/main/.socle/policy.toml>.
2. Sous `[irreversible]`, remplacer la ligne
   `# tools = ['mcp__github__merge_pull_request', ...]` par celle-ci, sans
   dièse, sur une seule ligne :

   ```toml
   tools = ['mcp__github__(delete_file|create_repository|fork_repository|create_release|push_files|create_or_update_file|enable_pr_auto_merge)']
   ```

3. Enregistrer (« Commit changes ») en choisissant une nouvelle branche, pas
   `main`. La page qui propose ensuite une pull request se ferme : il n'en
   faut pas. La CI de cette branche sera rouge, c'est attendu.
4. Dire à l'agent que c'est fait. Il pose la demande qui cite le fichier à
   son empreinte ; Théo y répond `valider`.

## Ce que fait l'agent ensuite

Il fusionne la branche de Théo dans la sienne, attend la CI, puis fusionne sa
pull request. Il ne le fait que pour la sienne, CI verte sur son commit de
tête, revue du lot faite, sans demande en attente sur son contenu. Retirer la
ligne rend la fusion à Théo.

## Satisfait quand

- [x] la politique permet la fusion, à l'empreinte que Théo a validée (D-0041)
- [x] l'agent a fusionné une de ses pull requests (la 13, commit:536a72a449eb9355db5ebfd3e6aa4e84aeda1f1f)
