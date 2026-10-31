"""Les schémas et le corpus annoté du banc (src/banc_ia/corpus.py)."""

import json
import shutil
from pathlib import Path

import pytest

from banc_ia.corpus import Entree, charger_corpus, charger_schemas, lire_json, verifier_annotation
from cas_essai.verificateur import Defaut

RACINE = Path(__file__).resolve().parent.parent
SCHEMAS = RACINE / "ia" / "taches"

TICKET = {
    "enseigne": "Lidl",
    "date": "2026-11-02",
    "lignes": [
        {"libelle": "CR FR EP 30% 20CL", "aliment": "crème fraîche", "nombre": 1,
         "conditionnement": {"valeur": 20, "unite": "cl"}}
    ],
}
PHOTO = {
    "produits": [
        {"aliment": "beurre", "marque": None, "nombre": 2, "conditionnement": None, "niveau": None}
    ]
}


def schemas():
    trouves, defauts = charger_schemas(SCHEMAS)
    assert defauts == []
    return trouves


def annotation(tache="ticket", identifiant="0001", extension=".jpg", attendu=None, **champs):
    document = {
        "format": 1,
        "tache": tache,
        "entree": f"{identifiant}{extension}",
        "attendu": (TICKET if tache == "ticket" else PHOTO) if attendu is None else attendu,
    }
    document.update(champs)
    return document


def poser(corpus, tache="ticket", identifiant="0001", extension=".jpg", document=None, photo=True):
    dossier = corpus / tache
    dossier.mkdir(parents=True, exist_ok=True)
    if photo:
        (dossier / f"{identifiant}{extension}").write_bytes(b"\xff\xd8photo")
    contenu = annotation(tache, identifiant, extension) if document is None else document
    chemin = dossier / f"{identifiant}.json"
    chemin.write_text(json.dumps(contenu, ensure_ascii=False), encoding="utf-8")
    return chemin


# --- lire un JSON ---


def test_lire_json(tmp_path):
    chemin = tmp_path / "a.json"
    chemin.write_text('{"a": "é"}', encoding="utf-8")
    assert lire_json(chemin) == ({"a": "é"}, [])


def test_lire_json_invalide(tmp_path):
    chemin = tmp_path / "a.json"
    chemin.write_text('{"a": 1, "a": 2}', encoding="utf-8")
    assert lire_json(chemin) == (None, [Defaut(str(chemin), "racine", "clé en double : 'a'")])


def test_lire_json_hors_utf8(tmp_path):
    chemin = tmp_path / "a.json"
    chemin.write_bytes('{"a": "é"}'.encode("latin-1"))
    assert lire_json(chemin) == (None, [Defaut(str(chemin), "racine", "le fichier n'est pas en UTF-8")])


# --- les schémas ---


def test_les_schemas_du_depot_sont_ceux_des_deux_taches():
    assert sorted(schemas()) == ["photo-produits", "ticket"]
    assert schemas()["ticket"]["$id"] == "urn:justcook:tache:ticket:1"


def copier_schemas(dossier):
    dossier.mkdir()
    for chemin in SCHEMAS.glob("*.schema.json"):
        shutil.copy(chemin, dossier / chemin.name)
    return dossier


def test_un_dossier_de_schemas_introuvable(tmp_path):
    assert charger_schemas(tmp_path / "absent") == (
        {},
        [Defaut(str(tmp_path / "absent"), "racine", "dossier introuvable")],
    )


def test_un_schema_manquant(tmp_path):
    dossier = copier_schemas(tmp_path / "s")
    (dossier / "ticket.schema.json").unlink()
    trouves, defauts = charger_schemas(dossier)
    assert sorted(trouves) == ["photo-produits"]
    assert defauts == [
        Defaut(str(dossier / "ticket.schema.json"), "racine", "schéma de la tâche ticket introuvable")
    ]


def test_un_schema_manquant_n_empeche_pas_les_suivants(tmp_path):
    dossier = copier_schemas(tmp_path / "s")
    (dossier / "photo-produits.schema.json").unlink()
    trouves, defauts = charger_schemas(dossier)
    assert sorted(trouves) == ["ticket"]
    assert [defaut.message for defaut in defauts] == ["schéma de la tâche photo-produits introuvable"]


def test_un_schema_illisible_n_empeche_pas_les_suivants(tmp_path):
    dossier = copier_schemas(tmp_path / "s")
    (dossier / "photo-produits.schema.json").write_text("[", encoding="utf-8")
    trouves, defauts = charger_schemas(dossier)
    assert sorted(trouves) == ["ticket"]
    assert [defaut.endroit for defaut in defauts] == ["racine"]


def test_un_schema_d_aucune_tache(tmp_path):
    dossier = copier_schemas(tmp_path / "s")
    (dossier / "recette.schema.json").write_text("{}", encoding="utf-8")
    (dossier / "notes.json").write_text("{}", encoding="utf-8")
    trouves, defauts = charger_schemas(dossier)
    assert sorted(trouves) == ["photo-produits", "ticket"]
    assert defauts == [Defaut(str(dossier / "recette.schema.json"), "racine", "schéma d'aucune tâche connue")]


def test_un_schema_illisible(tmp_path):
    dossier = copier_schemas(tmp_path / "s")
    (dossier / "ticket.schema.json").write_text("{", encoding="utf-8")
    trouves, defauts = charger_schemas(dossier)
    assert sorted(trouves) == ["photo-produits"]
    assert [(d.endroit, d.message.split(",")[0]) for d in defauts] == [("racine", "JSON invalide")]


def test_un_schema_hors_du_sous_ensemble(tmp_path):
    dossier = copier_schemas(tmp_path / "s")
    (dossier / "ticket.schema.json").write_text('{"oneOf": []}', encoding="utf-8")
    trouves, defauts = charger_schemas(dossier)
    assert sorted(trouves) == ["photo-produits"]
    assert defauts == [
        Defaut(str(dossier / "ticket.schema.json"), "schéma", "# : mot non pris en charge : oneOf")
    ]


# --- une annotation ---


def test_une_annotation_valide(tmp_path):
    chemin = poser(tmp_path)
    assert verifier_annotation(annotation(), chemin, schemas()["ticket"]) == []
    assert verifier_annotation(annotation(note="Ticket froissé."), chemin, schemas()["ticket"]) == []


@pytest.mark.parametrize("extension", [".jpg", ".jpeg", ".png", ".webp"])
def test_les_extensions_de_photo_admises(tmp_path, extension):
    chemin = poser(tmp_path, extension=extension)
    assert verifier_annotation(annotation(extension=extension), chemin, schemas()["ticket"]) == []


@pytest.mark.parametrize("racine", [[], "x", None])
def test_une_annotation_est_un_objet(tmp_path, racine):
    chemin = poser(tmp_path)
    assert verifier_annotation(racine, chemin, None) == [Defaut(str(chemin), "racine", "un objet est attendu")]


@pytest.mark.parametrize("champ", ["format", "tache", "entree", "attendu"])
def test_un_champ_d_annotation_absent(tmp_path, champ):
    chemin = poser(tmp_path)
    document = annotation()
    del document[champ]
    assert verifier_annotation(document, chemin, schemas()["ticket"]) == [
        Defaut(str(chemin), champ, "champ obligatoire absent")
    ]


def test_un_champ_d_annotation_inconnu(tmp_path):
    chemin = poser(tmp_path)
    assert verifier_annotation(annotation(zeta=1, auteur="x"), chemin, None) == [
        Defaut(str(chemin), "auteur", "champ inconnu"),
        Defaut(str(chemin), "zeta", "champ inconnu"),
    ]


@pytest.mark.parametrize("version", [2, "1", 1.0, True])
def test_le_format_d_annotation(tmp_path, version):
    chemin = poser(tmp_path)
    assert verifier_annotation(annotation(format=version), chemin, None) == [
        Defaut(str(chemin), "format", "le format 1 est attendu")
    ]


def test_la_tache_est_celle_du_dossier(tmp_path):
    chemin = poser(tmp_path)
    assert verifier_annotation(annotation(tache="photo-produits", attendu=TICKET), chemin, None) == [
        Defaut(str(chemin), "tache", "la tâche du dossier est attendue : ticket")
    ]


@pytest.mark.parametrize("entree", ["0002.jpg", "0001.gif", "0001", "photos/0001.jpg", 1])
def test_l_entree_est_la_photo_de_meme_identifiant(tmp_path, entree):
    chemin = poser(tmp_path)
    assert verifier_annotation(annotation(entree=entree), chemin, None) == [
        Defaut(str(chemin), "entree", "la photo 0001.<jpg|jpeg|png|webp> est attendue")
    ]


def test_la_photo_doit_exister(tmp_path):
    chemin = poser(tmp_path, photo=False)
    assert verifier_annotation(annotation(), chemin, None) == [
        Defaut(str(chemin), "entree", "fichier introuvable : 0001.jpg")
    ]


def test_l_attendu_suit_le_schema_de_la_tache(tmp_path):
    chemin = poser(tmp_path)
    attendu = {**TICKET, "date": "2 novembre"}
    assert verifier_annotation(annotation(attendu=attendu), chemin, schemas()["ticket"]) == [
        Defaut(str(chemin), "attendu", "$.date : ne suit pas le motif ^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
    ]


@pytest.mark.parametrize("note", ["", "  ", 3])
def test_une_note_est_un_texte(tmp_path, note):
    chemin = poser(tmp_path)
    assert verifier_annotation(annotation(note=note), chemin, None) == [
        Defaut(str(chemin), "note", "un texte non vide est attendu")
    ]


# --- le corpus ---


def test_un_corpus_valide(tmp_path):
    corpus = tmp_path / "corpus"
    poser(corpus, identifiant="0002")
    poser(corpus, identifiant="0001", extension=".png")
    poser(corpus, tache="photo-produits", identifiant="frigo-1")
    (corpus / "README.md").write_text("# Corpus\n", encoding="utf-8")
    (corpus / ".gitkeep").write_text("", encoding="utf-8")
    (corpus / "ticket" / ".gitkeep").write_text("", encoding="utf-8")
    entrees, defauts = charger_corpus(corpus, schemas())
    assert defauts == []
    assert entrees == [
        Entree("photo-produits", "frigo-1", corpus / "photo-produits" / "frigo-1.jpg", PHOTO),
        Entree("ticket", "0001", corpus / "ticket" / "0001.png", TICKET),
        Entree("ticket", "0002", corpus / "ticket" / "0002.jpg", TICKET),
    ]


def test_un_corpus_vide(tmp_path):
    assert charger_corpus(tmp_path, schemas()) == ([], [])


def test_un_corpus_introuvable(tmp_path):
    assert charger_corpus(tmp_path / "absent", schemas()) == (
        [],
        [Defaut(str(tmp_path / "absent"), "racine", "dossier introuvable")],
    )


def test_un_fichier_hors_d_un_dossier_de_tache(tmp_path):
    (tmp_path / "0001.jpg").write_bytes(b"x")
    assert charger_corpus(tmp_path, schemas()) == (
        [],
        [Defaut(str(tmp_path / "0001.jpg"), "racine", "fichier hors d'un dossier de tâche")],
    )


def test_une_tache_inconnue(tmp_path):
    poser(tmp_path, tache="recette")
    assert charger_corpus(tmp_path, schemas()) == (
        [],
        [Defaut(str(tmp_path / "recette"), "racine", "tâche inconnue")],
    )


def test_les_defauts_d_un_dossier_de_tache(tmp_path):
    poser(tmp_path, identifiant="0001")
    dossier = tmp_path / "ticket"
    (dossier / "brouillons").mkdir()
    (dossier / "notes.txt").write_text("x", encoding="utf-8")
    (dossier / "0009.jpg").write_bytes(b"x")
    (dossier / "0010.JPG").write_bytes(b"x")
    (dossier / "Mauvais Nom.json").write_text("{}", encoding="utf-8")
    entrees, defauts = charger_corpus(tmp_path, schemas())
    assert [entree.identifiant for entree in entrees] == ["0001"]
    assert defauts == [
        Defaut(str(dossier / "Mauvais Nom.json"), "racine", "un identifiant en clé est attendu (0001, ticket-lidl-1)"),
        Defaut(str(dossier / "brouillons"), "racine", "un dossier de tâche ne contient que des fichiers"),
        Defaut(str(dossier / "notes.txt"), "racine", "fichier non admis : une photo ou son annotation"),
        Defaut(str(dossier / "0009.jpg"), "racine", "photo sans annotation"),
        Defaut(str(dossier / "0010.JPG"), "racine", "photo sans annotation"),
    ]


def test_une_photo_annotee_sous_un_autre_nom_n_est_pas_orpheline(tmp_path):
    poser(tmp_path, identifiant="0001", document=annotation(entree="0002.jpg"), photo=False)
    (tmp_path / "ticket" / "0002.jpg").write_bytes(b"x")
    entrees, defauts = charger_corpus(tmp_path, schemas())
    assert entrees == []
    assert defauts == [
        Defaut(
            str(tmp_path / "ticket" / "0001.json"),
            "entree",
            "la photo 0001.<jpg|jpeg|png|webp> est attendue",
        )
    ]


def test_une_photo_d_une_annotation_illisible_est_orpheline(tmp_path):
    chemin = poser(tmp_path)
    chemin.write_text("{", encoding="utf-8")
    entrees, defauts = charger_corpus(tmp_path, schemas())
    assert entrees == []
    assert [(defaut.fichier, defaut.message.split(",")[0]) for defaut in defauts] == [
        (str(chemin), "JSON invalide"),
        (str(tmp_path / "ticket" / "0001.jpg"), "photo sans annotation"),
    ]


def test_une_annotation_fausse_n_entre_pas(tmp_path):
    poser(tmp_path, document=annotation(attendu={"lignes": []}))
    entrees, defauts = charger_corpus(tmp_path, schemas())
    assert entrees == []
    assert [defaut.message for defaut in defauts] == [
        "$ : champ obligatoire absent : enseigne",
        "$ : champ obligatoire absent : date",
    ]


def test_sans_schema_une_annotation_est_verifiee_mais_n_entre_pas(tmp_path):
    poser(tmp_path)
    assert charger_corpus(tmp_path, {}) == ([], [])


def test_l_exemple_de_la_specification_suit_le_format():
    import re

    from banc_ia.corpus import CHAMPS
    from banc_ia.schema import valider

    texte = (RACINE / "docs" / "specs" / "banc-d-essai.md").read_text(encoding="utf-8")
    blocs = re.findall(r"```json\n(.*?)```", texte, flags=re.DOTALL)
    assert len(blocs) == 1
    exemple = json.loads(blocs[0])
    assert tuple(exemple) == CHAMPS
    assert valider(exemple["attendu"], schemas()[exemple["tache"]]) == []
