<!-- socle: couche=backlog zone=publique -->
# B-0090 — Mettre à jour le socle, une fois publiée la version qui juge un correctif avant son envoi

> statut : fait · origine : D-0067 · lu : backlog@10b450d6 · réserve : attend une version du socle, que Théo annonce ; hors des jalons de l'app · trié : L-0014 · ref : J-2026-12-24-F

Théo annonce une version du socle qui corrige le défaut de `tests.regression`
(J-2026-12-23-AE@a091a686) : ce contrôle ne tourne qu'en CI, donc l'agent apprend qu'un
correctif est mal découpé une fois son commit poussé, quand rien de permis ne le répare. La
pull request 26 y est restée bloquée (D-0066).

**Attend** : que Théo dise le socle prêt. La mise à jour se fait alors dans une session
neuve, par le skill `socle-update`, avant la pause du développement (D-0067). Elle remplace
la suggestion 3 de la revue de cap (J-2026-12-23-AL), une consigne écrite dans `AGENTS.md` :
si le défaut reste, cette suggestion revient à Théo.

## Satisfait quand

- [x] JustCook est à la version que Théo a dite prête, et la CI de main est verte (J-2026-12-24-C, J-2026-12-24-F)
- [x] essayé sur une branche jetable ou une copie : un correctif mal découpé est refusé avant son envoi, ou se répare après, sans demande à Théo (J-2026-12-24-A)
