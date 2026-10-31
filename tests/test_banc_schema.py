"""Le sous-ensemble de JSON Schema du banc (src/banc_ia/schema.py)."""

import pytest

from banc_ia.schema import a_le_type, egal, valider, valider_dans, verifier_schema

# --- les types et l'égalité ---


@pytest.mark.parametrize(
    ("valeur", "types"),
    [
        ({}, {"object"}),
        ([], {"array"}),
        ("", {"string"}),
        (3, {"integer", "number"}),
        (3.0, {"integer", "number"}),
        (3.5, {"number"}),
        (True, {"boolean"}),
        (False, {"boolean"}),
        (None, {"null"}),
    ],
)
def test_a_le_type(valeur, types):
    for nom in ("object", "array", "string", "integer", "number", "boolean", "null"):
        assert a_le_type(valeur, nom) is (nom in types), nom


def test_un_type_inconnu_ne_correspond_a_rien():
    assert a_le_type(None, "nul") is False


@pytest.mark.parametrize(
    ("a", "b", "attendu"),
    [
        (1, 1.0, True),
        (1, True, False),
        (True, 1, False),
        (True, True, True),
        (False, False, True),
        (False, True, False),
        (0, False, False),
        ("a", "a", True),
        ("1", 1, False),
        (None, None, True),
        (None, 0, False),
        ([1, "a"], [1.0, "a"], True),
        ([1], [True], False),
        ([1], [1, 2], False),
        ([], {}, False),
        ({"a": 1}, {"a": 1.0}, True),
        ({"a": 1}, {"a": True}, False),
        ({"a": 1}, {"b": 1}, False),
        ({"a": 1}, {"a": 1, "b": 2}, False),
    ],
)
def test_egal(a, b, attendu):
    assert egal(a, b) is attendu


# --- la forme d'un schéma ---

SCHEMA = {
    "$schema": "https://json-schema.org/draft/2020-12/schema",
    "$id": "urn:essai:1",
    "title": "Essai",
    "description": "Un schéma qui emploie tout le sous-ensemble.",
    "type": "object",
    "additionalProperties": False,
    "required": ["nom", "lignes"],
    "properties": {
        "nom": {"type": ["string", "null"], "minLength": 1, "maxLength": 5, "pattern": "^[a-z]+$"},
        "lignes": {"type": "array", "items": {"$ref": "#/$defs/ligne"}, "minItems": 1, "maxItems": 2},
        "mode": {"enum": ["a", 1, None]},
    },
    "$defs": {
        "ligne": {
            "type": "object",
            "required": ["n"],
            "properties": {
                "n": {"type": "integer", "minimum": 1, "maximum": 9},
                "q": {"anyOf": [{"type": "number", "exclusiveMinimum": 0}, {"type": "null"}]},
            },
        }
    },
}


def test_un_schema_complet_est_valide():
    assert verifier_schema(SCHEMA) == []


@pytest.mark.parametrize("schema", [[], "x", None, True])
def test_un_schema_est_un_objet(schema):
    assert verifier_schema(schema) == ["# : un schéma est un objet"]


def test_un_sous_schema_est_un_objet():
    assert verifier_schema({"items": "x"}) == ["#/items : un schéma est un objet"]


def test_un_mot_non_pris_en_charge():
    assert verifier_schema({"oneOf": [], "const": 1}) == [
        "# : mot non pris en charge : const",
        "# : mot non pris en charge : oneOf",
    ]


def test_defs_n_est_admis_qu_a_la_racine():
    assert verifier_schema({"items": {"$defs": {}}}) == ["#/items : $defs n'est admis qu'à la racine"]


def test_defs_est_un_objet():
    assert verifier_schema({"$defs": []}) == ["#/$defs : un objet est attendu"]


def test_les_definitions_sont_verifiees():
    assert verifier_schema({"$defs": {"a": {"type": "objet"}}}) == [
        "#/$defs/a/type : un type, ou une liste de types distincts, est attendu"
    ]


@pytest.mark.parametrize("reference", ["#/definitions/a", "a", "#/$defs/a/b", "#/$defs/", 3])
def test_une_reference_mal_formee(reference):
    assert verifier_schema({"$defs": {"a": {}}, "items": {"$ref": reference}}) == [
        "#/items/$ref : une référence #/$defs/<nom> est attendue"
    ]


def test_une_reference_introuvable():
    assert verifier_schema({"$defs": {"a": {}}, "items": {"$ref": "#/$defs/b"}}) == [
        "#/items/$ref : définition introuvable : #/$defs/b"
    ]


def test_une_reference_sans_definitions():
    assert verifier_schema({"items": {"$ref": "#/$defs/b"}}) == [
        "#/items/$ref : définition introuvable : #/$defs/b"
    ]


def test_une_reference_avec_des_definitions_mal_formees():
    assert verifier_schema({"$defs": ["b"], "items": {"$ref": "#/$defs/b"}}) == [
        "#/$defs : un objet est attendu",
        "#/items/$ref : définition introuvable : #/$defs/b",
    ]


def test_une_reference_ne_se_combine_qu_avec_des_annotations():
    schema = {"$defs": {"a": {}}, "items": {"$ref": "#/$defs/a", "type": "object", "minItems": 1, "title": "t"}}
    assert verifier_schema(schema) == ["#/items : $ref ne se combine pas avec minItems, type"]


@pytest.mark.parametrize("types", ["objet", [], ["string", "string"], ["string", "texte"], 3, [3]])
def test_un_type_mal_forme(types):
    assert verifier_schema({"type": types}) == [
        "#/type : un type, ou une liste de types distincts, est attendu"
    ]


@pytest.mark.parametrize("enum", [[], "a", None])
def test_une_enumeration_mal_formee(enum):
    assert verifier_schema({"enum": enum}) == ["#/enum : une liste non vide est attendue"]


def test_properties_est_un_objet():
    assert verifier_schema({"properties": []}) == ["#/properties : un objet est attendu"]


def test_les_proprietes_sont_verifiees():
    assert verifier_schema({"properties": {"a": {"minItems": -1}}}) == [
        "#/properties/a/minItems : un entier positif ou nul est attendu"
    ]


@pytest.mark.parametrize("requis", ["a", ["a", "a"], [1], None])
def test_required_est_une_liste_de_noms_distincts(requis):
    assert verifier_schema({"properties": {"a": {}}, "required": requis}) == [
        "#/required : une liste de noms distincts est attendue"
    ]


def test_un_champ_requis_doit_etre_dans_properties():
    assert verifier_schema({"properties": {"a": {}}, "required": ["a", "b"]}) == [
        "#/required : b n'est pas dans properties"
    ]


def test_un_champ_requis_sans_properties():
    assert verifier_schema({"required": ["a"]}) == ["#/required : a n'est pas dans properties"]


def test_required_avec_des_properties_mal_formees():
    assert verifier_schema({"properties": [], "required": ["a"]}) == [
        "#/properties : un objet est attendu"
    ]


@pytest.mark.parametrize("valeur", [{}, "false", 0, None])
def test_additional_properties_est_un_booleen(valeur):
    assert verifier_schema({"additionalProperties": valeur}) == [
        "#/additionalProperties : un booléen est attendu"
    ]


@pytest.mark.parametrize("variantes", [[], {}, None])
def test_any_of_est_une_liste_non_vide(variantes):
    assert verifier_schema({"anyOf": variantes}) == [
        "#/anyOf : une liste non vide de schémas est attendue"
    ]


def test_les_variantes_sont_verifiees():
    assert verifier_schema({"anyOf": [{}, {"pattern": "("}]}) == [
        "#/anyOf/1/pattern : une expression régulière est attendue"
    ]


@pytest.mark.parametrize("mot", ["minItems", "maxItems", "minLength", "maxLength"])
@pytest.mark.parametrize("valeur", [-1, 1.5, True, "1", None])
def test_une_borne_de_taille_est_un_entier_positif(mot, valeur):
    assert verifier_schema({mot: valeur}) == [f"#/{mot} : un entier positif ou nul est attendu"]


@pytest.mark.parametrize("mot", ["minItems", "maxItems", "minLength", "maxLength"])
def test_une_borne_de_taille_nulle_est_admise(mot):
    assert verifier_schema({mot: 0}) == []


@pytest.mark.parametrize("mot", ["minimum", "maximum", "exclusiveMinimum"])
@pytest.mark.parametrize("valeur", [True, "1", None])
def test_une_borne_de_nombre_est_un_nombre(mot, valeur):
    assert verifier_schema({mot: valeur}) == [f"#/{mot} : un nombre est attendu"]


@pytest.mark.parametrize("mot", ["minimum", "maximum", "exclusiveMinimum"])
@pytest.mark.parametrize("valeur", [-1, 0.5])
def test_une_borne_de_nombre_peut_etre_negative_ou_decimale(mot, valeur):
    assert verifier_schema({mot: valeur}) == []


@pytest.mark.parametrize("motif", ["(", 3, None])
def test_un_motif_est_une_expression_reguliere(motif):
    assert verifier_schema({"pattern": motif}) == ["#/pattern : une expression régulière est attendue"]


@pytest.mark.parametrize("mot", ["title", "description", "$schema", "$id"])
def test_une_annotation_est_un_texte(mot):
    assert verifier_schema({mot: 1}) == [f"#/{mot} : un texte est attendu"]


# --- la validation ---


def ligne(**champs):
    return {"n": 1, **champs}


def instance(**champs):
    return {"nom": "abc", "lignes": [ligne()], **champs}


def test_une_instance_valide():
    assert valider(instance(mode=None), SCHEMA) == []
    assert valider(instance(nom=None, lignes=[ligne(q=None), ligne(q=0.5)]), SCHEMA) == []


def test_un_type_faux_arrete_la_validation_du_noeud():
    assert valider([], SCHEMA) == ["$ : type attendu object"]


def test_un_type_parmi_plusieurs():
    assert valider(instance(nom=3), SCHEMA) == ["$.nom : type attendu string ou null"]


def test_un_champ_obligatoire_absent():
    assert valider({"lignes": [ligne()]}, SCHEMA) == ["$ : champ obligatoire absent : nom"]


def test_un_champ_non_admis():
    assert valider(instance(zeta=1, alpha=2), SCHEMA) == [
        "$ : champ non admis : alpha",
        "$ : champ non admis : zeta",
    ]


def test_un_champ_en_plus_est_admis_par_defaut():
    assert valider(instance(lignes=[ligne(autre=1)]), SCHEMA) == []


def test_une_reference_est_suivie():
    assert valider(instance(lignes=[ligne(), ligne(n="1")]), SCHEMA) == [
        "$.lignes[1].n : type attendu integer"
    ]


def test_une_valeur_hors_enumeration():
    assert valider(instance(mode="b"), SCHEMA) == ["$.mode : valeur hors de l'énumération"]
    assert valider(instance(mode=True), SCHEMA) == ["$.mode : valeur hors de l'énumération"]
    assert valider(instance(mode=1.0), SCHEMA) == []


def test_any_of():
    assert valider(instance(lignes=[ligne(q=0)]), SCHEMA) == ["$.lignes[0].q : aucune des formes admises"]
    assert valider(instance(lignes=[ligne(q="1")]), SCHEMA) == ["$.lignes[0].q : aucune des formes admises"]


@pytest.mark.parametrize(
    ("lignes", "erreur"),
    [
        ([], "$.lignes : au moins 1 élément(s) attendu(s)"),
        ([{"n": 1}] * 3, "$.lignes : au plus 2 élément(s) attendu(s)"),
    ],
)
def test_les_bornes_d_une_liste(lignes, erreur):
    assert valider(instance(lignes=lignes), SCHEMA) == [erreur]


def test_les_bornes_d_une_liste_sont_inclusives():
    assert valider(instance(lignes=[ligne(), ligne()]), SCHEMA) == []


@pytest.mark.parametrize(
    ("nom", "erreurs"),
    [
        ("", ["$.nom : au moins 1 caractère(s) attendu(s)", "$.nom : ne suit pas le motif ^[a-z]+$"]),
        ("abcdef", ["$.nom : au plus 5 caractère(s) attendu(s)"]),
        ("ab1", ["$.nom : ne suit pas le motif ^[a-z]+$"]),
    ],
)
def test_les_bornes_d_un_texte(nom, erreurs):
    assert valider(instance(nom=nom), SCHEMA) == erreurs


@pytest.mark.parametrize("nom", ["a", "abcde"])
def test_les_bornes_d_un_texte_sont_inclusives(nom):
    assert valider(instance(nom=nom), SCHEMA) == []


def test_un_motif_cherche_sans_ancrage():
    assert valider("xx12yy", {"pattern": "[0-9]+"}) == []


@pytest.mark.parametrize(
    ("n", "erreur"),
    [(0, "$.lignes[0].n : au moins 1 attendu"), (10, "$.lignes[0].n : au plus 9 attendu")],
)
def test_les_bornes_d_un_nombre(n, erreur):
    assert valider(instance(lignes=[ligne(n=n)]), SCHEMA) == [erreur]


@pytest.mark.parametrize("n", [1, 9, 1.0])
def test_les_bornes_d_un_nombre_sont_inclusives(n):
    assert valider(instance(lignes=[ligne(n=n)]), SCHEMA) == []


def test_le_minimum_exclusif():
    schema = {"exclusiveMinimum": 0}
    assert valider(0, schema) == ["$ : plus de 0 attendu"]
    assert valider(0.001, schema) == []


def test_les_bornes_ne_jugent_que_leur_type():
    schema = {"minimum": 1, "minLength": 2, "minItems": 2, "required": ["a"], "items": {"type": "null"}}
    assert valider("ab", schema) == []
    assert valider(5, schema) == []
    assert valider(True, {"minimum": 5, "maximum": 0, "exclusiveMinimum": 3}) == []
    assert valider([None, None], schema) == []
    assert valider({"a": 1}, schema) == []


def test_valider_dans_un_noeud_avec_ses_references():
    assert valider_dans({"n": 0}, {"$ref": "#/$defs/ligne"}, SCHEMA) == ["$.n : au moins 1 attendu"]
