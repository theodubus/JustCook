<!-- socle: couche=backlog zone=publique -->
# T-0040 — Rendre stable un test de la fiche scannée, qui échoue parfois quand la machine est chargée

> statut : fait · origine : J-2026-12-23-AC · besoin : B-0032 · lu : backlog@e35ba593 · ref : ce commit

`un_produit_hesitant_se_nomme_d_un_appui` (`ProduitsLusTest.kt`) a échoué deux fois, tous les
modules testés en même temps, et retenu un push. L'écran montre « Quel aliment ? » en titre
avant que la fiche du produit arrive : le test prenait ce titre pour la fiche.

## Fait quand

- [x] la cause est dite, et la classe passe quand la réponse d'Open Food Facts tarde de 300 ms
