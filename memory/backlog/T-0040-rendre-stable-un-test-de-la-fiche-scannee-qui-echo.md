<!-- socle: couche=backlog zone=publique -->
# T-0040 — Rendre stable un test de la fiche scannée, qui échoue parfois quand la machine est chargée

> statut : ouvert · origine : J-2026-12-23-AC · besoin : B-0032 · lu : backlog@e35ba593

`un_produit_hesitant_se_nomme_d_un_appui` (`ProduitsLusTest.kt`) a échoué une fois, tous les
modules testés en même temps : « Tartine du matin » était dans l'écran, mais pas encore dans
sa partie visible. Seul, il passe six fois sur six. Une CI rouge par hasard retiendrait une
fusion. Trouver ce qu'il n'attend pas (la fiche qui s'ouvre, la liste qui défile), sans
changer ce qu'il vérifie.

## Fait quand

- [ ] la cause est dite, et le test passe vingt fois de suite, tous les modules testés en même temps
