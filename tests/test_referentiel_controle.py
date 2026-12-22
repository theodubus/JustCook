"""Le contrôle du référentiel d'aliments (src/referentiel/controle.py)."""

import copy
import json

import pytest

from referentiel.controle import (
    Extraits, main, noms_connus, verifier, verifier_aliment, verifier_conservation, verifier_mesure,
)
from referentiel.sources import Duree

FOODKEEPER = """ID,Name,Refrigerate_Min,Refrigerate_Max,Refrigerate_Metric,Refrigerate_After_Opening_Min,Refrigerate_After_Opening_Max,Refrigerate_After_Opening_Metric,Pantry_Min,Pantry_Max,Pantry_Metric,Pantry_tips,Refrigerate_tips
1,Beurre,1,2,Months,,,,,,,,
2,Ricotta,2,2,Weeks,1,1,Weeks,,,,,
3,Farine,,,,,,,6,12,Months,,
4,Pizza,3,4,Days,,,,6,12,Months,,After cooking.
"""
FOODDATA = """portion,fdc,description,quantite,mesure,grammes
10,5,Farine,1,cup,125
11,6,Œuf,1,large,50
"""
RAYONS = [{"cle": "cremerie", "noms": {"fr": "crémerie"}}]
CATEGORIES = [
    {"cle": "laitage", "noms": {"fr": "laitages"}, "demi_vie_jours": 7, "chere": False,
     "aliment_type": "beurre", "densite_utile": False},
    {"cle": "farine", "noms": {"fr": "farines"}, "demi_vie_jours": 90, "chere": False,
     "aliment_type": "farine", "densite_utile": True},
]
FRIGO = {"ferme_jours_min": 30, "ferme_jours_max": 60, "source": "foodkeeper:1"}
DENSITE = {"valeur": 0.53, "source": "fooddata:10"}


def aliment(cle, categorie="laitage", **champs):
    return {
        "cle": cle, "noms": {"fr": cle}, "synonymes": {"fr": []}, "categorie": categorie, "rayon": "cremerie",
        "dimension": "masse", "conservation": {"frigo": dict(FRIGO)}, "mesures": {},
        "etiquettes_regime": [], "allergenes": [], **champs,
    }


def farine(**champs):
    placard = {"ferme_jours_min": 180, "ferme_jours_max": 360, "source": "foodkeeper:3"}
    return aliment("farine", "farine", **{"conservation": {"placard": placard}, "mesures": {"densite_g_par_ml": DENSITE}, **champs})


@pytest.fixture
def dossier(tmp_path):
    (tmp_path / "sources").mkdir()
    (tmp_path / "sources" / "foodkeeper.csv").write_text(FOODKEEPER, encoding="utf-8")
    (tmp_path / "sources" / "fooddata.csv").write_text(FOODDATA, encoding="utf-8")
    ecrire(tmp_path)
    return tmp_path


def ecrire(dossier, aliments=None, categories=None, rayons=None):
    contenus = {
        "aliments": [aliment("beurre"), farine()] if aliments is None else aliments,
        "categories": CATEGORIES if categories is None else categories,
        "rayons": RAYONS if rayons is None else rayons,
    }
    for nom, contenu in contenus.items():
        (dossier / f"{nom}.json").write_text(json.dumps(contenu), encoding="utf-8")


@pytest.fixture
def extraits(dossier):
    return Extraits(dossier / "sources")


def messages(dossier):
    return [f"{d.fichier.rsplit('/', 1)[1]} {d.endroit} : {d.message}" for d in verifier(dossier)[1]]


def test_verifier_rend_les_aliments_par_cle(dossier):
    aliments, defauts = verifier(dossier)
    assert (list(aliments), defauts) == (["beurre", "farine"], [])


def test_verifier_un_fichier_illisible_arrete_tout(dossier):
    (dossier / "rayons.json").write_text("{", encoding="utf-8")
    (dossier / "aliments.json").write_text("[", encoding="utf-8")
    aliments, defauts = verifier(dossier)
    assert aliments == {}
    assert [d.fichier for d in defauts] == [str(dossier / "rayons.json"), str(dossier / "aliments.json")]


@pytest.mark.parametrize("fichier", ["rayons", "categories", "aliments"])
def test_verifier_un_fichier_qui_n_est_pas_une_liste(dossier, fichier):
    ecrire(dossier, **{fichier: {}})
    assert f"{fichier}.json racine : élément 0 : ses champs ne sont pas ceux du format" in messages(dossier)


def test_verifier_les_champs_du_format_ni_plus_ni_moins(dossier):
    sans_rayon = aliment("sans-rayon")
    del sans_rayon["rayon"]
    ecrire(dossier, [aliment("beurre"), farine(), sans_rayon, aliment("de-trop", prix=3), "beurre"])
    assert messages(dossier) == [
        f"aliments.json racine : élément {rang} : ses champs ne sont pas ceux du format" for rang in (2, 3, 4)
    ]


def test_verifier_une_cle_invalide_ou_repetee(dossier):
    ecrire(dossier, [aliment("beurre"), farine(), aliment("beurre"), aliment("Crème")])
    assert messages(dossier) == [
        f"aliments.json racine : élément {rang} : clé invalide ou répétée" for rang in (2, 3)
    ]


def test_verifier_un_nom_ne_designe_qu_un_aliment(dossier):
    ecrire(dossier, [aliment("beurre", synonymes={"fr": ["Beurre", "Farine"]}), farine()])
    assert messages(dossier) == ["aliments.json farine : nom partagé par beurre, farine"]


@pytest.mark.parametrize(
    "champs", [{"demi_vie_jours": 0}, {"demi_vie_jours": 7.0}, {"demi_vie_jours": True}, {"chere": 1}]
)
def test_verifier_une_categorie_a_sa_demi_vie_et_sa_marque(dossier, champs):
    ecrire(dossier, categories=[{**CATEGORIES[0], **champs}, CATEGORIES[1]])
    assert messages(dossier) == [
        "categories.json laitage : une demi-vie en jours entiers, et la marque chère, vraie ou fausse"
    ]


@pytest.mark.parametrize("aliment_type", ["farine", "absent"])
def test_verifier_l_aliment_type_est_de_sa_categorie(dossier, aliment_type):
    ecrire(dossier, categories=[{**CATEGORIES[0], "aliment_type": aliment_type}, CATEGORIES[1]])
    assert messages(dossier) == ["categories.json laitage : son aliment type est l'un des siens"]


def test_verifier_un_defaut_d_aliment_dit_sa_cle(dossier):
    ecrire(dossier, [aliment("beurre", conservation={}), farine()])
    assert messages(dossier) == ["aliments.json beurre : aucune conservation"]


def controler(un_aliment, extraits):
    categories = {categorie["cle"]: categorie for categorie in CATEGORIES}
    return verifier_aliment(un_aliment, categories, {"cremerie": RAYONS[0]}, extraits)


@pytest.mark.parametrize("champs", [{"categorie": "x"}, {"rayon": "x"}, {"dimension": "x"}])
def test_verifier_aliment_categorie_rayon_et_dimension_connus(extraits, champs):
    assert controler({**aliment("beurre"), **champs}, extraits) == ["catégorie, rayon ou dimension inconnus"]


@pytest.mark.parametrize(
    "champs",
    [
        {"noms": {}}, {"noms": {"fr": ""}}, {"noms": {"fr": " beurre"}}, {"noms": {"en": "butter"}},
        {"synonymes": {}}, {"synonymes": {"fr": "beurre"}}, {"synonymes": {"fr": ["bon", "beurre "]}},
    ],
)
def test_verifier_aliment_exige_ses_noms_francais(extraits, champs):
    assert controler(aliment("beurre", **champs), extraits) == [
        "un nom français, et des synonymes français, sans blanc autour"
    ]


@pytest.mark.parametrize(
    "champs",
    [
        {"allergenes": ["lactose"]}, {"allergenes": ["lait", "lait"]}, {"allergenes": "lait"},
        {"etiquettes_regime": ["bio"]}, {"etiquettes_regime": ["vegan", "vegan"]},
    ],
)
def test_verifier_aliment_allergenes_et_regimes_connus(extraits, champs):
    assert controler(aliment("beurre", **champs), extraits) == ["allergène ou régime inconnu, ou répété"]


def test_verifier_aliment_admet_ses_allergenes_et_ses_regimes(extraits):
    assert controler(aliment("beurre", allergenes=["lait", "soja"], etiquettes_regime=["vegetarien"]), extraits) == []


@pytest.mark.parametrize("regime", ["halal", "casher"])
def test_verifier_aliment_halal_et_casher_sur_un_aliment_brut_seulement(extraits, regime):
    pomme = aliment("pomme", "fruit", etiquettes_regime=["vegan", regime])
    categories = {"fruit": CATEGORIES[0], "laitage": CATEGORIES[0]}
    assert verifier_aliment(pomme, categories, {"cremerie": RAYONS[0]}, extraits) == []
    assert controler(aliment("beurre", etiquettes_regime=["vegan", regime]), extraits) == [
        "halal et casher ne se posent que sur un végétal brut ou un œuf"
    ]


@pytest.mark.parametrize(
    "achat", [{"valeur": 250, "unite": "ml"}, {"valeur": 0, "unite": "g"}, {"valeur": "250", "unite": "g"}, {}]
)
def test_verifier_aliment_l_achat_type_dans_son_unite(extraits, achat):
    assert controler(aliment("beurre", conditionnement_type=achat), extraits) == [
        "le conditionnement type se compte dans l'unité de l'aliment"
    ]


def test_verifier_aliment_admet_un_achat_type(extraits):
    assert controler(aliment("beurre", conditionnement_type={"valeur": 0.5, "unite": "g"}), extraits) == []


def test_verifier_aliment_la_mesure_qui_lui_sert(extraits):
    piece = {"poids_piece_g": {"valeur": 50, "source": "fooddata:11"}}
    assert controler(aliment("beurre", dimension="volume"), extraits) == ["densite_g_par_ml manque"]
    assert controler(aliment("beurre", dimension="volume", mesures={"densite_g_par_ml": DENSITE}), extraits) == []
    assert controler(aliment("beurre", dimension="piece"), extraits) == ["poids_piece_g manque"]
    assert controler(farine(dimension="piece", mesures=piece), extraits) == []
    assert controler(farine(mesures={}), extraits) == ["densite_g_par_ml manque"]


def test_verifier_aliment_dit_ou_est_le_chiffre_faux(extraits):
    faux = farine(
        conservation={"frigo": {**FRIGO, "ferme_jours_min": 31}},
        mesures={"densite_g_par_ml": {**DENSITE, "valeur": 0.6}},
    )
    assert controler(faux, extraits) == [
        "frigo : la source donne Duree(ferme_min=30, ferme_max=60, ouvert=None)",
        "densite_g_par_ml : la source donne 0.53",
    ]


@pytest.mark.parametrize(
    ("emplacement", "valeur"), [("cave", FRIGO), ("frigo", 30), ("frigo", None), ("frigo", {**FRIGO, "note": "x"})]
)
def test_verifier_conservation_a_un_emplacement_connu(extraits, emplacement, valeur):
    assert verifier_conservation(emplacement, valeur, extraits) == "emplacement ou champ inconnu"


@pytest.mark.parametrize(
    "champs",
    [
        {"ferme_jours_min": 0}, {"ferme_jours_min": 61}, {"ferme_jours_max": None},
        {"ferme_jours_min": 30.0}, {"ferme_jours_max": "60"},
    ],
)
def test_verifier_conservation_deux_entiers_dans_l_ordre(extraits, champs):
    assert verifier_conservation("frigo", {**FRIGO, **champs}, extraits) == (
        "les jours fermés sont deux entiers positifs, dans l'ordre"
    )


@pytest.mark.parametrize("ouvert", [0, 2.0, "3"])
def test_verifier_conservation_ouvert_en_jours_entiers(extraits, ouvert):
    assert verifier_conservation("frigo", {**FRIGO, "ouvert_jours": ouvert}, extraits) == (
        "les jours ouverts sont un entier positif"
    )


@pytest.mark.parametrize("source", ["foodkeeper:9", "foodkeeper:1+9", "foodkeeper:9+1", "autre:1", "foodkeeper:3", None])
def test_verifier_conservation_une_source_qui_ne_donne_rien(extraits, source):
    assert verifier_conservation("frigo", {**FRIGO, "source": source}, extraits) == "la source donne None"


def test_verifier_conservation_suit_sa_source(extraits):
    assert verifier_conservation("frigo", FRIGO, extraits) is None
    assert verifier_conservation("frigo", {**FRIGO, "raison": "Ligne voisine."}, extraits) is None
    ricotta = {"ferme_jours_min": 14, "ferme_jours_max": 14, "ouvert_jours": 7, "source": "foodkeeper:2"}
    assert verifier_conservation("frigo", ricotta, extraits) is None
    assert verifier_conservation("frigo", {**ricotta, "ouvert_jours": 8}, extraits) is not None


def test_extraits_durees_de_deux_lignes_jointes(extraits):
    assert extraits.durees("foodkeeper:3+2") == {
        "placard": Duree(180, 360, 7), "frigo": Duree(14, 14, 7),
    }


def test_extraits_lignes_toutes_ou_aucune(extraits):
    assert [ligne["Name"] for ligne in extraits.lignes("foodkeeper:3+2")] == ["Farine", "Ricotta"]
    assert extraits.lignes("foodkeeper:3+9") == []


def test_extraits_mesure_selon_le_champ(extraits):
    assert extraits.mesure("densite_g_par_ml", "fooddata:10") == 0.53
    assert extraits.mesure("poids_piece_g", "fooddata:11") == 50


def test_verifier_conservation_un_conseil_de_la_source_se_lit(extraits):
    pizza = {"ferme_jours_min": 3, "ferme_jours_max": 4, "source": "foodkeeper:4"}
    assert verifier_conservation("frigo", pizza, extraits) == (
        "la source ajoute ['After cooking.'] : dire dans `raison` ce qui s'applique"
    )
    assert verifier_conservation("frigo", {**pizza, "raison": "Une fois cuite."}, extraits) is None
    placard = {"ferme_jours_min": 180, "ferme_jours_max": 360, "source": "foodkeeper:4"}
    assert verifier_conservation("placard", placard, extraits) is None


def projet(**champs):
    return {"ferme_jours_min": 14, "ferme_jours_max": 14, "source": "projet", "raison": "Usage français.", **champs}


def test_verifier_conservation_du_projet_dit_sa_raison(extraits):
    assert verifier_conservation("frigo", projet(), extraits) is None
    assert verifier_conservation("frigo", projet(raison=""), extraits) == "un chiffre du projet dit sa raison"


def test_verifier_conservation_du_projet_reste_sous_sa_borne(extraits):
    borne = f"moins prudent que sa borne, {Duree(14, 14, 7)}"
    for champs, attendu in [
        ({"ouvert_jours": 7}, None),
        ({"ouvert_jours": 3}, None),
        ({}, borne),
        ({"ouvert_jours": 8}, borne),
        ({"ouvert_jours": 7, "ferme_jours_max": 15}, borne),
        ({"ouvert_jours": 7, "raison": ""}, "un chiffre du projet dit sa raison"),
    ]:
        assert verifier_conservation("frigo", projet(borne="foodkeeper:2", **champs), extraits) == attendu
    trop_long = projet(borne="foodkeeper:1", ferme_jours_min=31, ferme_jours_max=60)
    assert verifier_conservation("frigo", trop_long, extraits) == f"moins prudent que sa borne, {Duree(30, 60)}"
    assert verifier_conservation("frigo", projet(borne="foodkeeper:1"), extraits) is None


@pytest.mark.parametrize("borne", ["foodkeeper:9", "foodkeeper:3"])
def test_verifier_conservation_une_borne_vide(extraits, borne):
    assert verifier_conservation("frigo", projet(borne=borne), extraits) == (
        "la borne ne donne rien à cet emplacement"
    )


def test_verifier_mesure_suit_sa_source(extraits):
    assert verifier_mesure("densite_g_par_ml", DENSITE, extraits) is None
    assert verifier_mesure("poids_piece_g", {"valeur": 50, "source": "fooddata:11"}, extraits) is None
    for source in ("fooddata:11", "fooddata:12", "autre:10"):
        assert verifier_mesure("densite_g_par_ml", {**DENSITE, "source": source}, extraits) == "la source donne None"


def test_verifier_mesure_du_projet_dit_sa_raison(extraits):
    valeur = {"valeur": 250, "source": "projet", "raison": "Le poids d'une baguette."}
    assert verifier_mesure("poids_piece_g", valeur, extraits) is None
    assert verifier_mesure("poids_piece_g", {**valeur, "raison": None}, extraits) == "un chiffre du projet dit sa raison"


@pytest.mark.parametrize(
    ("champ", "valeur"),
    [("volume", DENSITE), ("densite_g_par_ml", 0.53), ("densite_g_par_ml", {**DENSITE, "unite": "g"})],
)
def test_verifier_mesure_connue(extraits, champ, valeur):
    assert verifier_mesure(champ, valeur, extraits) == "mesure ou champ inconnu"


@pytest.mark.parametrize("nombre", [0, -1, None, "0.53"])
def test_verifier_mesure_un_nombre_positif(extraits, nombre):
    assert verifier_mesure("densite_g_par_ml", {**DENSITE, "valeur": nombre}, extraits) == (
        "la valeur est un nombre positif"
    )


def test_noms_connus_en_minuscules():
    beurre = aliment("beurre", noms={"fr": "Beurre doux"}, synonymes={"fr": ["beurre", "Beurre"]})
    assert noms_connus({"beurre": beurre}) == {"beurre doux": ["beurre"], "beurre": ["beurre"]}


def test_main_rend_un_quand_il_y_a_un_defaut(dossier, capsys):
    assert main([str(dossier)]) == 0
    assert capsys.readouterr().out == "2 aliment(s), 0 défaut(s)\n"
    aliments = [copy.deepcopy(aliment("beurre", conservation={})), farine()]
    ecrire(dossier, aliments)
    assert main([str(dossier)]) == 1
    assert capsys.readouterr().out == (
        f"{dossier}/aliments.json: beurre: aucune conservation\n2 aliment(s), 1 défaut(s)\n"
    )


def test_main_lit_le_dossier_du_depot_par_defaut(dossier, monkeypatch, capsys):
    dossier.rename(dossier.parent / "referentiel")
    monkeypatch.chdir(dossier.parent)
    assert main([]) == 0
    assert capsys.readouterr().out == "2 aliment(s), 0 défaut(s)\n"
