CREATE TABLE aliment (
    id TEXT NOT NULL PRIMARY KEY,
    cree_le TEXT NOT NULL,
    modifie_le TEXT NOT NULL,
    supprime_le TEXT,
    cle TEXT,
    noms TEXT NOT NULL,
    synonymes TEXT NOT NULL,
    categorie TEXT NOT NULL,
    rayon TEXT NOT NULL,
    dimension TEXT NOT NULL,
    densite_g_par_ml REAL,
    poids_piece_g REAL,
    equivalences TEXT NOT NULL,
    conditionnement_type TEXT,
    conservation TEXT NOT NULL,
    etiquettes_regime TEXT NOT NULL,
    allergenes TEXT NOT NULL,
    origine TEXT NOT NULL
)

CREATE TABLE foyer (
    id TEXT NOT NULL PRIMARY KEY,
    cree_le TEXT NOT NULL,
    modifie_le TEXT NOT NULL,
    supprime_le TEXT,
    nom TEXT,
    couverts_defaut INTEGER NOT NULL
)

CREATE TABLE membre (
    id TEXT NOT NULL PRIMARY KEY,
    cree_le TEXT NOT NULL,
    modifie_le TEXT NOT NULL,
    supprime_le TEXT,
    foyer_id TEXT NOT NULL REFERENCES foyer(id),
    nom TEXT,
    aversions TEXT NOT NULL,
    regimes TEXT NOT NULL,
    allergies TEXT NOT NULL
)

CREATE TABLE appareil (
    id TEXT NOT NULL PRIMARY KEY,
    membre_id TEXT NOT NULL REFERENCES membre(id)
)

CREATE TABLE lot (
    id TEXT NOT NULL PRIMARY KEY,
    cree_le TEXT NOT NULL,
    modifie_le TEXT NOT NULL,
    supprime_le TEXT,
    aliment_id TEXT NOT NULL REFERENCES aliment(id),
    produit_id TEXT REFERENCES produit(id),
    emplacement TEXT NOT NULL,
    mode TEXT NOT NULL,
    achete_le TEXT,
    dlc TEXT,
    dlc_nature TEXT,
    ouvert_le TEXT,
    confirme_le TEXT NOT NULL,
    confirme_par TEXT NOT NULL,
    garde_depuis TEXT,
    question_le TEXT,
    CHECK ((dlc IS NULL) = (dlc_nature IS NULL))
)

CREATE TABLE mouvement (
    id TEXT NOT NULL PRIMARY KEY,
    lot_id TEXT NOT NULL REFERENCES lot(id),
    type TEXT NOT NULL,
    quantite TEXT,
    annule_id TEXT,
    source TEXT NOT NULL,
    auteur_id TEXT NOT NULL REFERENCES membre(id),
    appareil_id TEXT NOT NULL,
    horodatage TEXT NOT NULL,
    enregistre_le TEXT NOT NULL,
    realisation_id TEXT
)

CREATE TABLE produit (
    id TEXT NOT NULL PRIMARY KEY,
    cree_le TEXT NOT NULL,
    modifie_le TEXT NOT NULL,
    supprime_le TEXT,
    aliment_id TEXT NOT NULL REFERENCES aliment(id),
    code_barres TEXT,
    marque TEXT,
    libelle TEXT,
    conditionnement TEXT,
    unites_par_paquet INTEGER,
    off_code TEXT,
    off_lu_le TEXT,
    CHECK ((off_code IS NULL) = (off_lu_le IS NULL))
)

CREATE TABLE liste_en_cours (
    seule INTEGER NOT NULL PRIMARY KEY CHECK (seule = 1),
    lignes TEXT NOT NULL
)

CREATE TABLE reglages (
    seuls INTEGER NOT NULL PRIMARY KEY CHECK (seuls = 1),
    valeurs TEXT NOT NULL
)

CREATE INDEX mouvement_par_lot ON mouvement(lot_id)

CREATE TRIGGER mouvement_jamais_modifie BEFORE UPDATE ON mouvement
BEGIN SELECT RAISE(ABORT, 'un mouvement ne se modifie pas'); END

CREATE TRIGGER mouvement_jamais_supprime BEFORE DELETE ON mouvement
BEGIN SELECT RAISE(ABORT, 'un mouvement ne se supprime pas'); END

CREATE TRIGGER mouvement_jamais_remplace BEFORE INSERT ON mouvement
BEGIN SELECT RAISE(ABORT, 'un mouvement de cet identifiant existe') FROM mouvement WHERE id = new.id; END

INSERT INTO foyer VALUES ('01a29f03-7a4d-77e0-a705-df97dd9b567f', '2026-12-21T18:00:00Z', '2026-12-21T18:00:00Z', NULL, NULL, 1)

INSERT INTO membre VALUES ('01a29f03-7a52-724a-846a-6a88a1c8f0bd', '2026-12-21T18:00:00Z', '2026-12-21T18:00:00Z', NULL, '01a29f03-7a4d-77e0-a705-df97dd9b567f', NULL, '[]', '[]', '[]')

INSERT INTO appareil VALUES ('01a29f03-7a4c-7196-b14c-4aed30b94298', '01a29f03-7a52-724a-846a-6a88a1c8f0bd')

INSERT INTO aliment VALUES ('00000000-0000-7000-8000-000000000001', '2026-12-21T18:00:00Z', '2026-12-22T07:30:00.123456789Z', NULL, 'creme-fraiche', '{"fr":"crème fraîche","en":"crème fraîche"}', '{"fr":["crème épaisse","CR FR EP"]}', 'cremerie', 'frais', 'volume', 1.01, 202.0, '[{"mesure":"cuillere-a-soupe","quantite":{"valeur":15.5,"unite":"ml"}}]', '{"valeur":200.0,"unite":"ml"}', '{"frigo":{"ferme_jours_min":20,"ferme_jours_max":30,"ouvert_jours":3},"congelateur":{"ferme_jours_min":60,"ferme_jours_max":90}}', '["vegetarien","sans-gluten"]', '["lait"]', 'referentiel')

INSERT INTO produit VALUES ('00000000-0000-7000-8000-000000000004', '2026-12-21T18:00:00Z', '2026-12-21T18:00:00Z', NULL, '00000000-0000-7000-8000-000000000001', '3017620422003', 'Une marque', 'Crème 30 %', '{"valeur":200.0,"unite":"ml"}', 2, '3017620422003', '2026-12-22T07:30:00.123456789Z')

INSERT INTO lot VALUES ('00000000-0000-7000-8000-000000000002', '2026-12-21T18:00:00Z', '2026-12-21T18:00:00Z', NULL, '00000000-0000-7000-8000-000000000001', NULL, 'frigo', 'precis', '2026-12-21', '2027-01-10', 'reelle', '2026-12-22', '2026-12-21T18:00:00Z', 'ticket', '2026-12-22', '2026-12-20')

INSERT INTO lot VALUES ('00000000-0000-7000-8000-000000000003', '2026-12-21T18:00:00Z', '2026-12-21T18:00:00Z', NULL, '00000000-0000-7000-8000-000000000001', NULL, 'placard', 'niveau', NULL, NULL, NULL, NULL, '2026-12-21T18:00:00Z', 'voix', NULL, NULL)

INSERT INTO mouvement VALUES ('00000000-0000-7000-8000-000000000010', '00000000-0000-7000-8000-000000000002', 'ajout', '{"valeur":600.0,"unite":"ml"}', NULL, 'voix', '01a29f03-7a52-724a-846a-6a88a1c8f0bd', '01a29f03-7a4c-7196-b14c-4aed30b94298', '2026-12-21T18:00:00Z', '2026-12-22T07:30:00.123456789Z', NULL)

INSERT INTO mouvement VALUES ('00000000-0000-7000-8000-000000000011', '00000000-0000-7000-8000-000000000002', 'consommation', '{"valeur":120.5,"unite":"ml"}', NULL, 'voix', '01a29f03-7a52-724a-846a-6a88a1c8f0bd', '01a29f03-7a4c-7196-b14c-4aed30b94298', '2026-12-21T19:00:00Z', '2026-12-22T07:30:00.123456789Z', NULL)

INSERT INTO mouvement VALUES ('00000000-0000-7000-8000-000000000012', '00000000-0000-7000-8000-000000000002', 'ajustement', '{"valeur":400.0,"unite":"ml"}', NULL, 'voix', '01a29f03-7a52-724a-846a-6a88a1c8f0bd', '01a29f03-7a4c-7196-b14c-4aed30b94298', '2026-12-21T20:00:00Z', '2026-12-22T07:30:00.123456789Z', NULL)

INSERT INTO mouvement VALUES ('00000000-0000-7000-8000-000000000013', '00000000-0000-7000-8000-000000000002', 'perte', NULL, NULL, 'voix', '01a29f03-7a52-724a-846a-6a88a1c8f0bd', '01a29f03-7a4c-7196-b14c-4aed30b94298', '2026-12-21T21:00:00Z', '2026-12-22T07:30:00.123456789Z', NULL)

INSERT INTO mouvement VALUES ('00000000-0000-7000-8000-000000000014', '00000000-0000-7000-8000-000000000002', 'annulation', NULL, '00000000-0000-7000-8000-000000000013', 'voix', '01a29f03-7a52-724a-846a-6a88a1c8f0bd', '01a29f03-7a4c-7196-b14c-4aed30b94298', '2026-12-21T21:05:00Z', '2026-12-22T07:30:00.123456789Z', NULL)

INSERT INTO mouvement VALUES ('00000000-0000-7000-8000-000000000015', '00000000-0000-7000-8000-000000000002', 'perte', '{"valeur":80.0,"unite":"ml"}', NULL, 'voix', '01a29f03-7a52-724a-846a-6a88a1c8f0bd', '01a29f03-7a4c-7196-b14c-4aed30b94298', '2026-12-21T22:00:00Z', '2026-12-22T07:30:00.123456789Z', NULL)

INSERT INTO mouvement VALUES ('00000000-0000-7000-8000-000000000016', '00000000-0000-7000-8000-000000000002', 'confirmation', NULL, NULL, 'voix', '01a29f03-7a52-724a-846a-6a88a1c8f0bd', '01a29f03-7a4c-7196-b14c-4aed30b94298', '2026-12-22T07:30:00.123456789Z', '2026-12-22T07:30:00.123456789Z', NULL)

INSERT INTO mouvement VALUES ('00000000-0000-7000-8000-000000000017', '00000000-0000-7000-8000-000000000002', 'consommation', '{"valeur":150.0,"unite":"ml"}', NULL, 'voix', '01a29f03-7a52-724a-846a-6a88a1c8f0bd', '01a29f03-7a4c-7196-b14c-4aed30b94298', '2026-12-22T12:00:00Z', '2026-12-22T07:30:00.123456789Z', NULL)

INSERT INTO mouvement VALUES ('00000000-0000-7000-8000-000000000020', '00000000-0000-7000-8000-000000000003', 'ajout', '{"niveau":"plein"}', NULL, 'voix', '01a29f03-7a52-724a-846a-6a88a1c8f0bd', '01a29f03-7a4c-7196-b14c-4aed30b94298', '2026-12-21T18:00:00Z', '2026-12-22T07:30:00.123456789Z', NULL)

INSERT INTO mouvement VALUES ('00000000-0000-7000-8000-000000000021', '00000000-0000-7000-8000-000000000003', 'ajustement', '{"niveau":"entame"}', NULL, 'voix', '01a29f03-7a52-724a-846a-6a88a1c8f0bd', '01a29f03-7a4c-7196-b14c-4aed30b94298', '2026-12-22T07:30:00.123456789Z', '2026-12-22T07:30:00.123456789Z', NULL)

INSERT INTO mouvement VALUES ('00000000-0000-7000-8000-000000000022', '00000000-0000-7000-8000-000000000003', 'consommation', '{"valeur":50.0,"unite":"ml"}', NULL, 'voix', '01a29f03-7a52-724a-846a-6a88a1c8f0bd', '01a29f03-7a4c-7196-b14c-4aed30b94298', '2026-12-22T12:00:00Z', '2026-12-22T07:30:00.123456789Z', NULL)

INSERT INTO liste_en_cours VALUES (1, '{"lignes":[{"id":"00000000-0000-7000-8000-000000000050","emballage":{"code_barres":"96385074","libelle":"Gaspacho"},"achete_le":"2026-12-22","nombre":1,"a_chercher":true,"choix":["00000000-0000-7000-8000-000000000001"]},{"id":"00000000-0000-7000-8000-000000000051","aliment_id":"00000000-0000-7000-8000-000000000001","achete_le":"2026-12-21","nombre":2,"emplacement":"frigo","contenu":{"valeur":200.0,"unite":"ml"},"date":"2027-01-04"}],"ouverte":"00000000-0000-7000-8000-000000000051"}')

INSERT INTO reglages VALUES (1, '{"open_food_facts":false}')
