<!-- socle: couche=backlog zone=publique -->
# T-0039 — Lire les portions d'une fiche scannée, pour compter les yaourts un à un

> statut : fait · origine : T-0036 · besoin : B-0036 · après : T-0036 · lu : backlog@5f686efe · ref : ce commit

« 4 x 125 g », sur une fiche d'Open Food Facts, dit quatre yaourts : `lirePortions` sait le
lire, et la vue du stock les compte dès que le produit porte `unites_par_paquet`. Le
connecteur ne le remplit pas encore : un test y attend la fiche « 8 × 25g » sans portions, et
changer cette valeur attendue revient à Théo. La question lui est posée dans la
conversation. D'ici là, un paquet de yaourts scanné se dit « pas entamé » ou « entamé ».

## Fait quand

- [x] Théo a dit oui à la nouvelle valeur de `une_fiche_donne_l_emballage_et_les_noms_dans_la_langue_de_l_app`
- [x] un paquet « 4 x 125 g » scanné puis rangé montre « 4 » dans le stock
