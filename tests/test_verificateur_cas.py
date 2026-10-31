"""Le vérificateur des cas d'essai du domaine (docs/specs/cas-d-essai.md)."""

import copy
import json
import os
import re
import subprocess
import sys
from pathlib import Path

import pytest

from cas_essai.verificateur import (
    Defaut,
    est_cle,
    est_instant,
    est_nombre,
    lire_json_strict,
    main,
    trouver_fichiers,
    verifier_arbre,
    verifier_cas,
    verifier_document,
    verifier_fichier,
)

RACINE = Path(__file__).resolve().parent.parent

DOCUMENT = {
    "format": 1,
    "nom": "stock-journal",
    "specification": "stock-journal.md",
    "cas": [
        {
            "id": "ajout-simple",
            "regle": "Un ajout entre dans le stock.",
            "heure": "2026-11-02T18:00:00Z",
            "entree": {"mouvements": []},
            "attendu": {"valeur": 250, "unite": "g"},
        },
        {
            "id": "unite-incompatible",
            "regle": "Une sortie d'une autre dimension est refusée.",
            "heure": "2026-11-02T18:00:00Z",
            "entree": {"mouvements": []},
            "erreur": "unite-incompatible",
        },
    ],
}


def document():
    return copy.deepcopy(DOCUMENT)


def un_cas(**changes):
    cas = copy.deepcopy(DOCUMENT["cas"][0])
    for champ, valeur in changes.items():
        if valeur is ...:
            del cas[champ]
        else:
            cas[champ] = valeur
    return cas


def endroits(defauts):
    return [defaut.endroit for defaut in defauts]


def ecrire_regle(dossier, nom="stock-journal", contenu=None, specification=True):
    dossier.mkdir(parents=True, exist_ok=True)
    if specification:
        (dossier / "stock-journal.md").write_text("# Stock\n", encoding="utf-8")
    chemin = dossier / f"{nom}.cas.json"
    texte = json.dumps(DOCUMENT if contenu is None else contenu, ensure_ascii=False)
    chemin.write_text(texte, encoding="utf-8")
    return chemin


# --- lecture du JSON strict ---


def test_lire_json_strict_rend_l_objet():
    assert lire_json_strict('{"a": [1, 2.5, null]}') == {"a": [1, 2.5, None]}


def test_lire_json_strict_refuse_une_cle_en_double():
    with pytest.raises(ValueError, match="clé en double : 'a'"):
        lire_json_strict('{"a": 1, "a": 2}')


@pytest.mark.parametrize("constante", ["NaN", "Infinity", "-Infinity"])
def test_lire_json_strict_refuse_les_constantes_non_json(constante):
    with pytest.raises(ValueError, match=f"constante non JSON : {constante}"):
        lire_json_strict(f'{{"a": {constante}}}')


def test_lire_json_strict_situe_une_erreur_de_syntaxe():
    with pytest.raises(ValueError, match="JSON invalide, ligne 2, colonne 1 : Extra data"):
        lire_json_strict('{"a": 1}\n{}')


# --- clés, instants, nombres ---


@pytest.mark.parametrize("valeur", ["a", "o1", "stock-journal", "fruits-a-coque", "b2-c3"])
def test_est_cle_accepte(valeur):
    assert est_cle(valeur) is True


@pytest.mark.parametrize(
    "valeur", ["", "A", "Stock", "a--b", "-a", "a-", "a_b", "a b", "é", "a\n", 3, None]
)
def test_est_cle_refuse(valeur):
    assert est_cle(valeur) is False


@pytest.mark.parametrize(
    "valeur", ["2026-11-02T18:00:00Z", "2026-11-02T18:00:00.5Z", "2028-02-29T00:00:00.123456Z"]
)
def test_est_instant_accepte(valeur):
    assert est_instant(valeur) is True


@pytest.mark.parametrize(
    "valeur",
    [
        "2026-11-02T18:00:00",
        "2026-11-02T18:00:00+00:00",
        "2026-11-02 18:00:00Z",
        "2026-11-02",
        " 2026-11-02T18:00:00Z",
        "2026-11-02T18:00:00Zx",
        "2026-11-02T18:00:00.1234567Z",
        "2026-13-02T18:00:00Z",
        "2026-02-30T10:00:00Z",
        "2026-11-02T25:00:00Z",
        20261102,
        None,
    ],
)
def test_est_instant_refuse(valeur):
    assert est_instant(valeur) is False


@pytest.mark.parametrize("valeur", [0, 1.5, -2, 10**400])
def test_est_nombre_accepte(valeur):
    assert est_nombre(valeur) is True


@pytest.mark.parametrize("valeur", [True, False, "1", None, float("inf"), float("nan"), [1]])
def test_est_nombre_refuse(valeur):
    assert est_nombre(valeur) is False


# --- un cas ---


def test_un_cas_valide_n_a_aucun_defaut():
    assert verifier_cas(un_cas(), "cas[0]") == []


def test_un_cas_attendu_peut_valoir_null():
    assert verifier_cas(un_cas(attendu=None), "cas[0]") == []


def test_un_cas_avec_tolerance_et_note_est_valide():
    assert verifier_cas(un_cas(tolerance=0, note="Arrondi au gramme."), "cas[0]") == []
    assert verifier_cas(un_cas(tolerance=0.001), "cas[0]") == []


def test_un_cas_qui_n_est_pas_un_objet():
    assert verifier_cas([], "cas[3]", "f.cas.json") == [
        Defaut("f.cas.json", "cas[3]", "un cas est un objet")
    ]


@pytest.mark.parametrize("champ", ["id", "regle", "heure", "entree"])
def test_un_champ_obligatoire_absent(champ):
    defauts = verifier_cas(un_cas(**{champ: ...}), "cas[1]", "f.cas.json")
    assert defauts == [Defaut("f.cas.json", f"cas[1].{champ}", "champ obligatoire absent")]


def test_les_champs_inconnus_sont_signales_dans_l_ordre():
    defauts = verifier_cas(un_cas(zeta=1, alpha=2), "cas[0]")
    assert defauts == [
        Defaut("", "cas[0].alpha", "champ inconnu"),
        Defaut("", "cas[0].zeta", "champ inconnu"),
    ]


@pytest.mark.parametrize(
    ("champ", "valeur", "message"),
    [
        ("id", "Ajout simple", "une clé est attendue (minuscules, chiffres, tirets)"),
        ("regle", "Un ajout entre dans le stock", "une phrase est attendue : sur une ligne, terminée par un point"),
        ("regle", "Un ajout.\nEt une autre.", "une phrase est attendue : sur une ligne, terminée par un point"),
        ("regle", " Un ajout entre.", "une phrase est attendue : sur une ligne, terminée par un point"),
        ("regle", "Un ajout entre. ", "une phrase est attendue : sur une ligne, terminée par un point"),
        ("regle", ".", "une phrase est attendue : sur une ligne, terminée par un point"),
        ("regle", 3, "une phrase est attendue : sur une ligne, terminée par un point"),
        ("heure", "2026-11-02T18:00:00", "un instant UTC est attendu : AAAA-MM-JJTHH:MM:SSZ"),
        ("entree", [], "un objet est attendu"),
        ("entree", None, "un objet est attendu"),
        ("note", "", "un texte non vide est attendu"),
        ("note", "   ", "un texte non vide est attendu"),
        ("note", 3, "un texte non vide est attendu"),
    ],
)
def test_un_champ_mal_forme(champ, valeur, message):
    defauts = verifier_cas(un_cas(**{champ: valeur}), "cas[0]")
    assert defauts == [Defaut("", f"cas[0].{champ}", message)]


def test_une_regle_de_deux_caracteres_suffit():
    assert verifier_cas(un_cas(regle="A."), "cas[0]") == []


def test_un_cas_a_attendu_ou_erreur_pas_les_deux():
    defauts = verifier_cas(un_cas(erreur="unite-incompatible"), "cas[0]")
    assert defauts == [
        Defaut("", "cas[0].attendu", "un cas a soit attendu, soit erreur, pas les deux")
    ]


def test_un_cas_sans_attendu_ni_erreur():
    defauts = verifier_cas(un_cas(attendu=...), "cas[0]")
    assert defauts == [Defaut("", "cas[0].attendu", "un cas a soit attendu, soit erreur")]


def test_un_cas_d_erreur_valide():
    assert verifier_cas(un_cas(attendu=..., erreur="unite-incompatible"), "cas[0]") == []


@pytest.mark.parametrize("erreur", ["Unite", "", 3, None])
def test_une_erreur_doit_etre_une_cle(erreur):
    defauts = verifier_cas(un_cas(attendu=..., erreur=erreur), "cas[0]")
    assert defauts == [
        Defaut("", "cas[0].erreur", "une clé est attendue (minuscules, chiffres, tirets)")
    ]


@pytest.mark.parametrize("tolerance", [-0.1, -1, True, "0.1", None])
def test_une_tolerance_mal_formee(tolerance):
    defauts = verifier_cas(un_cas(tolerance=tolerance), "cas[0]")
    assert defauts == [Defaut("", "cas[0].tolerance", "un nombre positif ou nul est attendu")]


def test_une_tolerance_ne_va_qu_avec_attendu():
    cas = un_cas(attendu=..., erreur="unite-incompatible", tolerance=0.5)
    assert verifier_cas(cas, "cas[0]") == [
        Defaut("", "cas[0].tolerance", "une tolérance ne va qu'avec attendu")
    ]


# --- un document ---


def test_un_document_valide_n_a_aucun_defaut():
    assert verifier_document(document(), "f.cas.json") == []


def test_l_exemple_de_la_specification_est_valide():
    texte = (RACINE / "docs" / "specs" / "cas-d-essai.md").read_text(encoding="utf-8")
    blocs = re.findall(r"```json\n(.*?)```", texte, flags=re.DOTALL)
    assert len(blocs) == 1
    assert verifier_document(lire_json_strict(blocs[0])) == []


@pytest.mark.parametrize("racine", [[], "texte", None, 1])
def test_un_document_qui_n_est_pas_un_objet(racine):
    assert verifier_document(racine, "f.cas.json") == [
        Defaut("f.cas.json", "racine", "un objet est attendu")
    ]


@pytest.mark.parametrize("champ", ["format", "nom", "specification", "cas"])
def test_un_champ_de_fichier_absent(champ):
    contenu = document()
    del contenu[champ]
    assert verifier_document(contenu, "f.cas.json") == [
        Defaut("f.cas.json", champ, "champ obligatoire absent")
    ]


def test_un_champ_de_fichier_inconnu():
    contenu = document()
    contenu["regles"] = []
    contenu["auteur"] = "x"
    assert verifier_document(contenu, "f.cas.json") == [
        Defaut("f.cas.json", "auteur", "champ inconnu"),
        Defaut("f.cas.json", "regles", "champ inconnu"),
    ]


@pytest.mark.parametrize("version", [2, 0, "1", 1.0, True, None])
def test_le_format_doit_etre_1(version):
    contenu = document()
    contenu["format"] = version
    assert verifier_document(contenu) == [Defaut("", "format", "le format 1 est attendu")]


@pytest.mark.parametrize("nom", ["Stock", "stock journal", "", 3])
def test_le_nom_doit_etre_une_cle(nom):
    contenu = document()
    contenu["nom"] = nom
    assert verifier_document(contenu) == [
        Defaut("", "nom", "une clé est attendue (minuscules, chiffres, tirets)")
    ]


@pytest.mark.parametrize("specification", ["stock-journal.txt", "/docs/specs/stock.md", 3, None])
def test_la_specification_doit_etre_un_chemin_relatif_vers_un_md(specification):
    contenu = document()
    contenu["specification"] = specification
    assert verifier_document(contenu) == [
        Defaut("", "specification", "un chemin relatif vers un fichier .md est attendu")
    ]


@pytest.mark.parametrize("liste", [[], {}, "cas", None])
def test_les_cas_forment_une_liste_non_vide(liste):
    contenu = document()
    contenu["cas"] = liste
    assert verifier_document(contenu) == [Defaut("", "cas", "une liste non vide est attendue")]


def test_les_defauts_d_un_cas_portent_son_rang():
    contenu = document()
    contenu["cas"][1]["heure"] = "hier"
    assert verifier_document(contenu, "f.cas.json") == [
        Defaut("f.cas.json", "cas[1].heure", "un instant UTC est attendu : AAAA-MM-JJTHH:MM:SSZ")
    ]


def test_un_identifiant_en_double():
    contenu = document()
    contenu["cas"][1]["id"] = "ajout-simple"
    contenu["cas"].append(copy.deepcopy(contenu["cas"][0]))
    assert verifier_document(contenu) == [
        Defaut("", "cas[1].id", "identifiant en double : ajout-simple"),
        Defaut("", "cas[2].id", "identifiant en double : ajout-simple"),
    ]


def test_un_cas_qui_n_est_pas_un_objet_n_empeche_pas_les_autres():
    contenu = document()
    contenu["cas"].insert(0, "cas")
    assert endroits(verifier_document(contenu)) == ["cas[0]"]


def test_un_defaut_se_lit_avec_son_fichier_et_son_endroit():
    assert str(Defaut("docs/specs/x.cas.json", "cas[0].id", "champ inconnu")) == (
        "docs/specs/x.cas.json: cas[0].id: champ inconnu"
    )


# --- un fichier sur le disque ---


def test_un_fichier_valide(tmp_path):
    assert verifier_fichier(ecrire_regle(tmp_path)) == []


def test_le_nom_doit_etre_celui_du_fichier(tmp_path):
    chemin = ecrire_regle(tmp_path, nom="stock")
    assert verifier_fichier(chemin) == [
        Defaut(str(chemin), "nom", "le nom doit être celui du fichier : stock")
    ]


def test_un_nom_mal_forme_n_est_signale_qu_une_fois(tmp_path):
    contenu = document()
    contenu["nom"] = "Stock"
    chemin = ecrire_regle(tmp_path, contenu=contenu)
    assert endroits(verifier_fichier(chemin)) == ["nom"]


def test_le_fichier_doit_finir_par_cas_json(tmp_path):
    (tmp_path / "stock-journal.md").write_text("# Stock\n", encoding="utf-8")
    chemin = tmp_path / "stock-journal.json"
    chemin.write_text(json.dumps(DOCUMENT), encoding="utf-8")
    assert verifier_fichier(chemin) == [
        Defaut(str(chemin), "racine", "le fichier doit finir par .cas.json")
    ]


def test_la_specification_doit_exister_a_cote(tmp_path):
    chemin = ecrire_regle(tmp_path, specification=False)
    assert verifier_fichier(chemin) == [
        Defaut(str(chemin), "specification", "fichier introuvable : stock-journal.md")
    ]


def test_une_specification_mal_formee_n_est_pas_cherchee(tmp_path):
    contenu = document()
    contenu["specification"] = "/absolu.md"
    chemin = ecrire_regle(tmp_path, contenu=contenu, specification=False)
    assert endroits(verifier_fichier(chemin)) == ["specification"]


def test_un_fichier_au_json_invalide(tmp_path):
    chemin = tmp_path / "stock-journal.cas.json"
    chemin.write_text('{"format": 1, "format": 1}', encoding="utf-8")
    assert verifier_fichier(chemin) == [
        Defaut(str(chemin), "racine", "clé en double : 'format'")
    ]


def test_un_fichier_qui_n_est_pas_en_utf8(tmp_path):
    chemin = tmp_path / "stock-journal.cas.json"
    chemin.write_bytes('{"nom": "é"}'.encode("latin-1"))
    assert verifier_fichier(chemin) == [
        Defaut(str(chemin), "racine", "le fichier n'est pas en UTF-8")
    ]


def test_un_fichier_dont_la_racine_est_une_liste(tmp_path):
    chemin = tmp_path / "stock-journal.cas.json"
    chemin.write_text("[]", encoding="utf-8")
    assert verifier_fichier(chemin) == [Defaut(str(chemin), "racine", "un objet est attendu")]


# --- un arbre ---


def test_trouver_fichiers_ne_garde_que_les_cas_dans_l_ordre(tmp_path):
    ecrire_regle(tmp_path / "b")
    ecrire_regle(tmp_path / "a")
    (tmp_path / "notes.json").write_text("{}", encoding="utf-8")
    assert trouver_fichiers(tmp_path) == [
        tmp_path / "a" / "stock-journal.cas.json",
        tmp_path / "b" / "stock-journal.cas.json",
    ]


def test_verifier_arbre_reunit_les_defauts(tmp_path):
    ecrire_regle(tmp_path / "a")
    mauvais = ecrire_regle(tmp_path / "b", nom="autre")
    assert verifier_arbre(tmp_path) == [
        Defaut(str(mauvais), "nom", "le nom doit être celui du fichier : autre")
    ]


def test_verifier_arbre_exige_un_dossier(tmp_path):
    absent = tmp_path / "absent"
    assert verifier_arbre(absent) == [Defaut(str(absent), "racine", "dossier introuvable")]


# --- la commande ---


def test_main_rend_0_sans_defaut(tmp_path, capsys):
    ecrire_regle(tmp_path)
    assert main([str(tmp_path)]) == 0
    assert capsys.readouterr().out == "1 fichier(s) de cas vérifié(s), 0 défaut(s)\n"


def test_main_rend_1_et_liste_les_defauts(tmp_path, capsys):
    chemin = ecrire_regle(tmp_path, nom="autre")
    assert main([str(tmp_path), str(tmp_path / "absent")]) == 1
    assert capsys.readouterr().out == (
        f"{chemin}: nom: le nom doit être celui du fichier : autre\n"
        f"{tmp_path / 'absent'}: racine: dossier introuvable\n"
        "1 fichier(s) de cas vérifié(s), 2 défaut(s)\n"
    )


def test_main_compte_les_fichiers_de_chaque_dossier(tmp_path, capsys):
    ecrire_regle(tmp_path / "a")
    ecrire_regle(tmp_path / "b")
    assert main([str(tmp_path / "a"), str(tmp_path / "b")]) == 0
    assert capsys.readouterr().out == "2 fichier(s) de cas vérifié(s), 0 défaut(s)\n"


def test_main_lit_docs_specs_par_defaut(tmp_path, monkeypatch, capsys):
    ecrire_regle(tmp_path / "docs" / "specs")
    ecrire_regle(tmp_path / "ailleurs", nom="autre")
    monkeypatch.chdir(tmp_path)
    assert main([]) == 0
    assert capsys.readouterr().out == "1 fichier(s) de cas vérifié(s), 0 défaut(s)\n"


def test_le_module_se_lance_en_commande(tmp_path):
    ecrire_regle(tmp_path, nom="autre")
    environnement = {**os.environ, "PYTHONPATH": str(RACINE / "src")}
    resultat = subprocess.run(
        [sys.executable, "-m", "cas_essai", str(tmp_path)],
        capture_output=True,
        text=True,
        env=environnement,
        check=False,
    )
    assert resultat.returncode == 1
    assert "1 défaut(s)" in resultat.stdout
