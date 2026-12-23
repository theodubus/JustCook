<!-- socle: couche=demandes zone=publique -->
# D-0065 — Laisser changer quatre tests que l'accueil approuvé et les portions contredisent

> date : 2026-12-23 · forme : séance

## Question posée

Autorises-tu le changement de ces quatre tests ? Les trois premiers contredisent l'accueil approuvé (D-0064) ; le dernier permet de compter les yaourts un à un.

| Test | Il attend aujourd'hui | Il attendrait |
| --- | --- | --- |
| `l_accueil_affiche_les_textes_du_catalogue_francais` | « JustCook », « Qu'est-ce qu'on mange ce soir ? », stock vide | « Mon stock », stock vide, « Scanner » |
| `l_accueil_nomme_en_francais_les_emplacements_du_domaine` | les trois emplacements, même vides | les trois, quand chacun a un produit |
| `ranger_deux_produits_corriges_puis_annuler` | « Beurre doux ×2 » d'un bloc | « Beurre doux », et « ×2 » à droite |
| `une_fiche_donne_l_emballage_et_les_noms_dans_la_langue_de_l_app` | « 8 × 25g » : 200 g | 200 g et 8 portions |
