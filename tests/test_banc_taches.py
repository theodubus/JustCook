"""Comment chaque tâche du banc se note (src/banc_ia/taches.py)."""

import pytest

from banc_ia.taches import (
    TACHES,
    aliments_photo_produits,
    aliments_ticket,
    en_tete_ticket,
    en_unites_de_base,
    f1,
    normaliser,
    score_photo_produits,
    score_ticket,
)


@pytest.mark.parametrize(
    ("texte", "attendu"),
    [
        ("Crème  Fraîche", "creme fraiche"),
        ("  ŒUF\tdur ", "œuf dur"),
        ("Pâté", "pate"),
        ("ﬁlet", "filet"),
        ("", ""),
        (None, None),
        (3, 3),
    ],
)
def test_normaliser(texte, attendu):
    assert normaliser(texte) == attendu


@pytest.mark.parametrize(
    ("quantite", "attendu"),
    [
        ({"valeur": 250, "unite": "g"}, (250, "g")),
        ({"valeur": 0.532, "unite": "kg"}, (532.0, "g")),
        ({"valeur": 200, "unite": "ml"}, (200, "ml")),
        ({"valeur": 20, "unite": "cl"}, (200, "ml")),
        ({"valeur": 1.5, "unite": "l"}, (1500.0, "ml")),
        ({"valeur": 6, "unite": "piece"}, (6, "piece")),
        ({"valeur": 0.1234567, "unite": "g"}, (0.123457, "g")),
        (None, None),
    ],
)
def test_en_unites_de_base(quantite, attendu):
    assert en_unites_de_base(quantite) == attendu


def test_20_cl_et_200_ml_sont_la_meme_quantite():
    assert en_unites_de_base({"valeur": 20, "unite": "cl"}) == en_unites_de_base({"valeur": 200, "unite": "ml"})


@pytest.mark.parametrize(
    ("attendus", "obtenus", "score"),
    [
        ([], [], 1.0),
        (["a"], [], 0.0),
        ([], ["a"], 0.0),
        (["a"], ["a"], 1.0),
        (["a", "b"], ["a"], 2 / 3),
        (["a", "a"], ["a"], 2 / 3),
        (["a"], ["a", "a"], 2 / 3),
        (["a", "b"], ["c", "d"], 0.0),
        (["a", "b", "c", "d"], ["a", "b", "x"], 4 / 7),
    ],
)
def test_f1(attendus, obtenus, score):
    assert f1(attendus, obtenus) == pytest.approx(score)


def ticket(*lignes, enseigne="Lidl", date="2026-11-02"):
    return {"enseigne": enseigne, "date": date, "lignes": list(lignes)}


def ligne(aliment="crème fraîche", nombre=1, conditionnement=None, libelle="CR FR"):
    if conditionnement is None:
        conditionnement = {"valeur": 20, "unite": "cl"}
    elif conditionnement == "aucun":
        conditionnement = None
    return {"libelle": libelle, "aliment": aliment, "nombre": nombre, "conditionnement": conditionnement}


def test_un_ticket_juste_vaut_1():
    attendu = ticket(ligne(), ligne("beurre", 2, {"valeur": 250, "unite": "g"}))
    sortie = ticket(
        ligne("beurre", 2, {"valeur": 0.25, "unite": "kg"}, libelle="BEURRE"),
        ligne("Creme Fraiche", conditionnement={"valeur": 200, "unite": "ml"}, libelle="CREME"),
    )
    assert score_ticket(attendu, sortie) == 1.0
    assert aliments_ticket(attendu, sortie) == 1.0


@pytest.mark.parametrize(
    "fausse",
    [
        ligne("crème"),
        ligne(nombre=2),
        ligne(conditionnement={"valeur": 25, "unite": "cl"}),
        ligne(conditionnement="aucun"),
        ligne(aliment=None),
    ],
)
def test_une_ligne_juste_l_est_en_tous_ses_champs(fausse):
    attendu = ticket(ligne(), ligne("beurre"))
    assert score_ticket(attendu, ticket(fausse, ligne("beurre"))) == pytest.approx(0.5)


def test_les_aliments_seuls_ignorent_nombre_et_conditionnement():
    attendu = ticket(ligne(), ligne("beurre"))
    sortie = ticket(ligne(nombre=3, conditionnement="aucun"), ligne("lait"))
    assert aliments_ticket(attendu, sortie) == pytest.approx(0.5)
    assert score_ticket(attendu, sortie) == 0.0


def test_une_ligne_non_reconnue_se_compare_aussi():
    attendu = ticket(ligne(aliment=None))
    assert score_ticket(attendu, ticket(ligne(aliment=None))) == 1.0
    assert aliments_ticket(attendu, ticket(ligne(aliment="sel"))) == 0.0


@pytest.mark.parametrize(
    ("sortie", "part"),
    [
        (ticket(enseigne="LIDL", date="2026-11-02"), 1.0),
        (ticket(enseigne="Aldi", date="2026-11-02"), 0.5),
        (ticket(enseigne="Lidl", date="2026-11-03"), 0.5),
        (ticket(enseigne=None, date=None), 0.0),
    ],
)
def test_l_en_tete_du_ticket(sortie, part):
    assert en_tete_ticket(ticket(), sortie) == part


def test_un_en_tete_illisible_des_deux_cotes_est_juste():
    assert en_tete_ticket(ticket(enseigne=None, date=None), ticket(enseigne=None, date=None)) == 1.0


def photo(*produits):
    return {"produits": list(produits)}


def produit(aliment="beurre", nombre=1, conditionnement=None, niveau=None, marque="Président"):
    if conditionnement is None:
        conditionnement = {"valeur": 250, "unite": "g"}
    elif conditionnement == "aucun":
        conditionnement = None
    return {"aliment": aliment, "marque": marque, "nombre": nombre, "conditionnement": conditionnement, "niveau": niveau}


def test_une_photo_juste_vaut_1_sans_regarder_la_marque():
    attendu = photo(produit(), produit("lait", niveau="entame", conditionnement={"valeur": 1, "unite": "l"}))
    sortie = photo(
        produit("Lait", niveau="entame", conditionnement={"valeur": 1000, "unite": "ml"}, marque=None),
        produit(marque="Elle & Vire", conditionnement={"valeur": 0.25, "unite": "kg"}),
    )
    assert score_photo_produits(attendu, sortie) == 1.0
    assert aliments_photo_produits(attendu, sortie) == 1.0


@pytest.mark.parametrize(
    "faux",
    [
        produit("margarine"),
        produit(nombre=2),
        produit(conditionnement={"valeur": 500, "unite": "g"}),
        produit(niveau="plein"),
    ],
)
def test_un_produit_juste_l_est_en_tous_ses_champs(faux):
    attendu = photo(produit(), produit("lait"))
    assert score_photo_produits(attendu, photo(faux, produit("lait"))) == pytest.approx(0.5)


def test_les_aliments_seuls_d_une_photo():
    attendu = photo(produit(), produit("lait"))
    assert aliments_photo_produits(attendu, photo(produit(nombre=4), produit("thé"))) == pytest.approx(0.5)


def test_les_taches_connues():
    assert sorted(TACHES) == ["photo-produits", "ticket"]
    ticket_ = TACHES["ticket"]
    assert (ticket_.nom, ticket_.schema, ticket_.score) == ("ticket", "ticket.schema.json", score_ticket)
    assert ticket_.mesures == {"aliments": aliments_ticket, "en-tete": en_tete_ticket}
    photo_ = TACHES["photo-produits"]
    assert (photo_.nom, photo_.schema, photo_.score) == (
        "photo-produits",
        "photo-produits.schema.json",
        score_photo_produits,
    )
    assert photo_.mesures == {"aliments": aliments_photo_produits}
