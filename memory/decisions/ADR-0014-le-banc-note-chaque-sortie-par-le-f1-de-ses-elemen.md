<!-- socle: couche=decisions zone=publique -->
# ADR-0014 — Le banc note chaque sortie par le F1 de ses éléments justes en tous leurs champs, et une sortie hors schéma vaut zéro

> statut : acceptée · date : 2026-10-31 · lu : decisions@7d8ba4d7, ADR-0007@e7cb6fe1, ADR-0008@c704b862, ADR-0010@b61769b9, ADR-0013@9283351d, F-0010@427f48d2, B-0016@ea0d0e6e, B-0017@8a7037a0, B-0034@38fb9db7

## Contexte

Le banc d'essai (ADR-0008) doit rendre un score par tâche et par
fournisseur, pour choisir un modèle ou un prompt sur une mesure. La façon de
noter décide quel fournisseur gagne. Pour l'utilisateur, une ligne de ticket
fausse en un seul champ (l'aliment, le nombre ou le contenu) est une ligne
à corriger sur l'écran de validation. Une sortie qui ne suit pas son schéma
est rejetée par l'app (ADR-0007). Les conversions d'unités sont des règles
du code, pas de l'IA (F-0010). Aucune clé ne doit être demandée en CI
(ADR-0010).

## Décision

- **Les schémas des tâches** vivent sous ia/taches, `<tâche>.schema.json`,
  versionnés par leur `$id` (`urn:justcook:tache:ticket:1`). L'app, le
  serveur et le banc les partagent (ADR-0007). Ils s'écrivent dans un
  sous-ensemble de JSON Schema, vérifié par le banc, sans dépendance
  (ADR-0013).
- **Le corpus** vit sous banc/corpus, un dossier par tâche : pour chaque
  entrée, une photo et son annotation `<id>.json`, dont la sortie attendue
  suit le schéma de la tâche.
- **L'IA rend le conditionnement tel qu'imprimé** (20 cl, 0,532 kg). Le
  banc, comme l'app, le ramène en unités de base par une règle du code
  avant de comparer.
- **Le score d'une entrée** est le F1 entre les éléments attendus et les
  éléments rendus (lignes d'un ticket, produits d'une photo). Un élément
  est juste s'il l'est en tous ses champs notés. Les noms d'aliments se
  comparent sans accents ni casse.
- **Une sortie qui échoue, n'est pas du JSON ou sort du schéma vaut 0** :
  c'est un rejet, compté à part.
- **Le score d'une tâche** est la moyenne de ses entrées. Des mesures
  d'appoint aident à comprendre un écart sans le décider : le F1 des seuls
  aliments, l'en-tête d'un ticket.
- **Un fournisseur** est une fabrique Python qui rend le texte d'une sortie.
  Le fournisseur `rejeu` relit des sorties produites ailleurs (sur le
  téléphone, sur une machine de Théo) : le banc note sans réseau ni clé.

## Alternatives écartées

- **Un score champ par champ** : il récompense une ligne à moitié juste,
  que l'utilisateur doit pourtant corriger.
- **Laisser l'IA convertir les unités** : contraire à F-0010, et une
  conversion fausse deviendrait une erreur de lecture.
- **La bibliothèque jsonschema** : elle demanderait de changer l'adaptateur
  (ADR-0013).

## Conséquences

Les scores se comparent d'un fournisseur à l'autre et dans le temps, et un
rejet se voit. Le libellé imprimé et la marque ne sont pas notés : ils
servent aux correspondances apprises, qui se mesureront avec la saisie
par ticket (B-0034). Réversible : la note se recalcule sur les sorties
gardées par le rejeu.
