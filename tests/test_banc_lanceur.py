"""Le lanceur du banc : noter un fournisseur, et la commande (src/banc_ia/lanceur.py)."""

import json
import os
import subprocess
import sys
from collections import OrderedDict
from pathlib import Path

import pytest

from banc_ia.corpus import Entree, charger_schemas
from banc_ia.lanceur import (
    Rejeu,
    Resultat,
    charger_fournisseur,
    ligne_de_tache,
    main,
    noter,
    noter_entree,
    resumer,
)

RACINE = Path(__file__).resolve().parent.parent
SCHEMAS, _ = charger_schemas(RACINE / "ia" / "taches")

LIGNE = {"libelle": "BEURRE DOUX", "aliment": "beurre", "nombre": 1, "conditionnement": {"valeur": 250, "unite": "g"}}
TICKET = {"enseigne": "Lidl", "date": "2026-11-02", "lignes": [LIGNE]}
PHOTO = {"produits": [{"aliment": "lait", "marque": None, "nombre": 1, "conditionnement": None, "niveau": "entame"}]}


class Fixe:
    """Un fournisseur qui rend toujours le même texte, ou lève une erreur."""

    def __init__(self, texte=None, erreur=None):
        self.texte = texte
        self.erreur = erreur
        self.appels = []

    def executer(self, tache, photo):
        self.appels.append((tache, photo))
        if self.erreur is not None:
            raise self.erreur
        return self.texte


def entree(tache="ticket", attendu=None, identifiant="0001"):
    attendu = (TICKET if tache == "ticket" else PHOTO) if attendu is None else attendu
    return Entree(tache, identifiant, Path(f"/corpus/{tache}/{identifiant}.jpg"), attendu)


# --- noter une entrée ---


def test_une_sortie_juste():
    fournisseur = Fixe(json.dumps(TICKET))
    assert noter_entree(fournisseur, entree(), SCHEMAS["ticket"]) == Resultat(
        "ticket", "0001", 1.0, {"aliments": 1.0, "en-tete": 1.0}
    )
    assert fournisseur.appels == [("ticket", Path("/corpus/ticket/0001.jpg"))]


def test_une_sortie_en_partie_juste():
    sortie = {**TICKET, "date": None, "lignes": [{**LIGNE, "nombre": 2}]}
    assert noter_entree(Fixe(json.dumps(sortie)), entree(), SCHEMAS["ticket"]) == Resultat(
        "ticket", "0001", 0.0, {"aliments": 1.0, "en-tete": 0.5}
    )


def test_un_fournisseur_en_echec():
    resultat = noter_entree(Fixe(erreur=TimeoutError("trop lent")), entree(), SCHEMAS["ticket"])
    assert resultat == Resultat(
        "ticket", "0001", 0.0, {"aliments": 0.0, "en-tete": 0.0}, "échec du fournisseur : trop lent"
    )


def test_une_sortie_non_json():
    resultat = noter_entree(Fixe("Voici le ticket : {"), entree("photo-produits"), SCHEMAS["photo-produits"])
    assert resultat == Resultat(
        "photo-produits",
        "0001",
        0.0,
        {"aliments": 0.0},
        "sortie non JSON : JSON invalide, ligne 1, colonne 1 : Expecting value",
    )


def test_une_sortie_hors_schema():
    sortie = {"produits": [{"aliment": "lait"}]}
    resultat = noter_entree(Fixe(json.dumps(sortie)), entree("photo-produits"), SCHEMAS["photo-produits"])
    assert resultat.rejet == "sortie hors schéma : $.produits[0] : champ obligatoire absent : marque"
    assert (resultat.score, resultat.mesures) == (0.0, {"aliments": 0.0})


def test_noter_prend_le_schema_de_chaque_tache():
    class ParTache:
        def executer(self, tache, photo):
            return json.dumps(TICKET if tache == "ticket" else PHOTO)

    resultats = noter(ParTache(), [entree(), entree("photo-produits")], SCHEMAS)
    assert [(r.tache, r.score, r.rejet) for r in resultats] == [("ticket", 1.0, None), ("photo-produits", 1.0, None)]


# --- résumer ---


def test_resumer_par_tache():
    resultats = [
        Resultat("ticket", "0001", 1.0, {"aliments": 1.0, "en-tete": 1.0}),
        Resultat("ticket", "0002", 0.5, {"aliments": 0.5, "en-tete": 0.5}),
        Resultat("ticket", "0003", 0.0, {"aliments": 0.0, "en-tete": 0.0}, "sortie non JSON : x"),
        Resultat("photo-produits", "a", 0.25, {"aliments": 0.75}),
    ]
    assert resumer(resultats) == {
        "photo-produits": {"entrees": 1, "score": 0.25, "rejets": 0, "mesures": {"aliments": 0.75}},
        "ticket": {"entrees": 3, "score": 0.5, "rejets": 1, "mesures": {"aliments": 0.5, "en-tete": 0.5}},
    }


def test_resumer_rien():
    assert resumer([]) == {}


def test_ligne_de_tache():
    chiffres = {"entrees": 3, "score": 0.5, "rejets": 1, "mesures": {"aliments": 0.66666, "en-tete": 1}}
    assert ligne_de_tache("ticket", chiffres) == (
        "ticket : score 0.500 sur 3 entrée(s), 1 rejet(s) ; aliments 0.667, en-tete 1.000"
    )


# --- les fournisseurs ---


def test_rejeu_relit_la_sortie_de_meme_identifiant(tmp_path):
    (tmp_path / "ticket").mkdir()
    (tmp_path / "ticket" / "0001.json").write_text('{"é": 1}', encoding="utf-8")
    assert Rejeu(tmp_path).executer("ticket", Path("/corpus/ticket/0001.png")) == '{"é": 1}'


def test_rejeu_sans_sortie_echoue(tmp_path):
    with pytest.raises(FileNotFoundError):
        Rejeu(tmp_path).executer("ticket", Path("0001.jpg"))


def test_charger_le_rejeu(tmp_path):
    fournisseur = charger_fournisseur("rejeu", tmp_path)
    assert isinstance(fournisseur, Rejeu)
    assert fournisseur.dossier == tmp_path


def test_le_rejeu_demande_ses_sorties():
    with pytest.raises(ValueError, match="^le fournisseur rejeu demande --sorties$"):
        charger_fournisseur("rejeu", None)


def test_charger_une_fabrique():
    assert charger_fournisseur("collections:OrderedDict", None) == OrderedDict()


@pytest.mark.parametrize("designation", ["ollama", "collections:", ":OrderedDict"])
def test_un_fournisseur_inconnu(designation):
    with pytest.raises(ValueError, match=f"^fournisseur inconnu : {designation} \\(rejeu, ou module:fabrique\\)$"):
        charger_fournisseur(designation, None)


# --- la commande ---


def corpus_d_un_ticket(racine, texte_sortie=None):
    dossier = racine / "corpus" / "ticket"
    dossier.mkdir(parents=True)
    (dossier / "0001.jpg").write_bytes(b"photo")
    annotation = {"format": 1, "tache": "ticket", "entree": "0001.jpg", "attendu": TICKET}
    (dossier / "0001.json").write_text(json.dumps(annotation), encoding="utf-8")
    sorties = racine / "sorties" / "ticket"
    sorties.mkdir(parents=True)
    (sorties / "0001.json").write_text(texte_sortie or json.dumps(TICKET), encoding="utf-8")
    return racine / "corpus"


def options(racine, *autres):
    return ["--corpus", str(racine / "corpus"), "--schemas", str(RACINE / "ia" / "taches"), *autres]


def test_verifier_un_corpus_sain(tmp_path, capsys):
    corpus_d_un_ticket(tmp_path)
    assert main(["verifier", *options(tmp_path)]) == 0
    assert capsys.readouterr().out == "2 schéma(s), 1 entrée(s) annotée(s), 0 défaut(s)\n"


def test_verifier_un_corpus_fautif(tmp_path, capsys):
    corpus = corpus_d_un_ticket(tmp_path)
    (corpus / "ticket" / "0002.jpg").write_bytes(b"photo")
    assert main(["verifier", *options(tmp_path)]) == 1
    assert capsys.readouterr().out == (
        f"{corpus / 'ticket' / '0002.jpg'}: racine: photo sans annotation\n"
        "2 schéma(s), 1 entrée(s) annotée(s), 1 défaut(s)\n"
    )


def test_verifier_lit_les_dossiers_par_defaut(tmp_path, monkeypatch, capsys):
    (tmp_path / "banc" / "corpus").mkdir(parents=True)
    (tmp_path / "ia").mkdir()
    (tmp_path / "ia" / "taches").symlink_to(RACINE / "ia" / "taches")
    monkeypatch.chdir(tmp_path)
    assert main(["verifier"]) == 0
    assert capsys.readouterr().out == "2 schéma(s), 0 entrée(s) annotée(s), 0 défaut(s)\n"


def test_noter_par_rejeu(tmp_path, capsys):
    corpus_d_un_ticket(tmp_path)
    rapport = tmp_path / "rapport.json"
    arguments = ["noter", *options(tmp_path), "--fournisseur", "rejeu", "--sorties", str(tmp_path / "sorties")]
    assert main([*arguments, "--rapport", str(rapport)]) == 0
    assert capsys.readouterr().out == (
        "ticket : score 1.000 sur 1 entrée(s), 0 rejet(s) ; aliments 1.000, en-tete 1.000\n"
    )
    texte = rapport.read_text(encoding="utf-8")
    assert texte.startswith('{\n  "fournisseur": "rejeu",\n')
    assert texte.endswith("}\n")
    assert json.loads(texte) == {
        "fournisseur": "rejeu",
        "taches": {"ticket": {"entrees": 1, "score": 1.0, "rejets": 0, "mesures": {"aliments": 1.0, "en-tete": 1.0}}},
        "entrees": [
            {
                "tache": "ticket",
                "identifiant": "0001",
                "score": 1.0,
                "mesures": {"aliments": 1.0, "en-tete": 1.0},
                "rejet": None,
            }
        ],
    }


def test_noter_liste_les_rejets_et_garde_les_accents_du_rapport(tmp_path, capsys):
    corpus_d_un_ticket(tmp_path, texte_sortie='{"enseigne": "Lidl"}')
    rapport = tmp_path / "rapport.json"
    arguments = ["noter", *options(tmp_path), "--fournisseur", "rejeu", "--sorties", str(tmp_path / "sorties")]
    assert main([*arguments, "--rapport", str(rapport)]) == 0
    assert capsys.readouterr().out == (
        "ticket : score 0.000 sur 1 entrée(s), 1 rejet(s) ; aliments 0.000, en-tete 0.000\n"
        "rejet ticket/0001 : sortie hors schéma : $ : champ obligatoire absent : date\n"
    )
    assert "hors schéma" in rapport.read_text(encoding="utf-8")


def test_noter_sans_rapport_n_ecrit_rien(tmp_path, monkeypatch, capsys):
    corpus_d_un_ticket(tmp_path)
    monkeypatch.chdir(tmp_path)
    arguments = ["noter", *options(tmp_path), "--fournisseur", "rejeu", "--sorties", str(tmp_path / "sorties")]
    assert main(arguments) == 0
    assert sorted(chemin.name for chemin in tmp_path.iterdir()) == ["corpus", "sorties"]


def test_noter_une_seule_tache(tmp_path, capsys):
    corpus_d_un_ticket(tmp_path)
    arguments = ["noter", *options(tmp_path), "--fournisseur", "rejeu", "--sorties", str(tmp_path / "sorties")]
    assert main([*arguments, "--tache", "photo-produits"]) == 0
    assert capsys.readouterr().out == "aucune entrée à noter\n"
    assert main([*arguments, "--tache", "photo-produits", "--tache", "ticket"]) == 0
    assert capsys.readouterr().out.startswith("ticket : score 1.000")


def test_noter_refuse_un_corpus_fautif(tmp_path, capsys):
    corpus = corpus_d_un_ticket(tmp_path)
    (corpus / "notes.txt").write_text("x", encoding="utf-8")
    arguments = ["noter", *options(tmp_path), "--fournisseur", "rejeu", "--sorties", str(tmp_path / "sorties")]
    assert main(arguments) == 1
    assert capsys.readouterr().out == (
        f"{corpus / 'notes.txt'}: racine: fichier hors d'un dossier de tâche\n"
        "le corpus ou les schémas ont des défauts : rien n'est noté\n"
    )


@pytest.mark.parametrize(
    ("designation", "message"),
    [
        ("rejeu", "le fournisseur rejeu demande --sorties"),
        ("ollama", "fournisseur inconnu : ollama (rejeu, ou module:fabrique)"),
        ("module_qui_n_existe_pas:f", "No module named 'module_qui_n_existe_pas'"),
        ("collections:Absent", "module 'collections' has no attribute 'Absent'"),
        ("collections:OrderedDict:x", "module 'collections' has no attribute 'OrderedDict:x'"),
    ],
)
def test_noter_sans_fournisseur_valable(tmp_path, capsys, designation, message):
    corpus_d_un_ticket(tmp_path)
    assert main(["noter", *options(tmp_path), "--fournisseur", designation]) == 2
    assert capsys.readouterr().out == f"{message}\n"


def test_l_aide_reprend_la_documentation_du_module(capsys):
    with pytest.raises(SystemExit) as sortie:
        main(["--help"])
    assert sortie.value.code == 0
    assert "Le banc d'essai de l'IA" in capsys.readouterr().out


def test_verifier_signale_les_schemas_introuvables(tmp_path, capsys):
    corpus_d_un_ticket(tmp_path)
    absent = tmp_path / "absent"
    assert main(["verifier", "--corpus", str(tmp_path / "corpus"), "--schemas", str(absent)]) == 1
    assert capsys.readouterr().out == (
        f"{absent}: racine: dossier introuvable\n0 schéma(s), 0 entrée(s) annotée(s), 1 défaut(s)\n"
    )


def test_noter_plusieurs_taches_choisies(tmp_path, capsys):
    corpus_d_un_ticket(tmp_path)
    photos = tmp_path / "corpus" / "photo-produits"
    photos.mkdir()
    (photos / "a.jpg").write_bytes(b"photo")
    annotation = {"format": 1, "tache": "photo-produits", "entree": "a.jpg", "attendu": PHOTO}
    (photos / "a.json").write_text(json.dumps(annotation), encoding="utf-8")
    (tmp_path / "sorties" / "photo-produits").mkdir()
    (tmp_path / "sorties" / "photo-produits" / "a.json").write_text(json.dumps(PHOTO), encoding="utf-8")
    arguments = ["noter", *options(tmp_path), "--fournisseur", "rejeu", "--sorties", str(tmp_path / "sorties")]
    assert main([*arguments, "--tache", "ticket", "--tache", "photo-produits"]) == 0
    assert capsys.readouterr().out == (
        "photo-produits : score 1.000 sur 1 entrée(s), 0 rejet(s) ; aliments 1.000\n"
        "ticket : score 1.000 sur 1 entrée(s), 0 rejet(s) ; aliments 1.000, en-tete 1.000\n"
    )


def test_noter_exige_un_fournisseur(tmp_path, capsys):
    with pytest.raises(SystemExit) as sortie:
        main(["noter", *options(tmp_path)])
    assert sortie.value.code == 2
    assert "usage: banc_ia noter" in capsys.readouterr().err


@pytest.mark.parametrize("arguments", [[], ["juger"], ["noter", "--fournisseur", "rejeu", "--tache", "recette"]])
def test_une_commande_invalide(arguments, capsys):
    with pytest.raises(SystemExit) as sortie:
        main(arguments)
    assert sortie.value.code == 2
    assert "usage: banc_ia" in capsys.readouterr().err


def test_un_fournisseur_en_module(tmp_path, monkeypatch, capsys):
    corpus_d_un_ticket(tmp_path)
    (tmp_path / "fournisseur_essai.py").write_text(
        "import json\n"
        "class Essai:\n"
        "    def executer(self, tache, photo):\n"
        f"        return json.dumps({TICKET!r})\n",
        encoding="utf-8",
    )
    monkeypatch.syspath_prepend(str(tmp_path))
    assert main(["noter", *options(tmp_path), "--fournisseur", "fournisseur_essai:Essai"]) == 0
    assert capsys.readouterr().out.startswith("ticket : score 1.000 sur 1 entrée(s)")


def test_le_module_se_lance_en_commande(tmp_path):
    corpus_d_un_ticket(tmp_path)
    environnement = {**os.environ, "PYTHONPATH": str(RACINE / "src")}
    resultat = subprocess.run(
        [sys.executable, "-m", "banc_ia", "verifier", *options(tmp_path)],
        capture_output=True,
        text=True,
        env=environnement,
        check=False,
    )
    assert resultat.returncode == 0
    assert resultat.stdout == "2 schéma(s), 1 entrée(s) annotée(s), 0 défaut(s)\n"
