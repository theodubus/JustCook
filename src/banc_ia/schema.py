"""Un sous-ensemble de JSON Schema (2020-12), de quoi valider les sorties des tâches d'IA.

Sans dépendance (ADR-0013). Les mots admis sont listés dans
docs/specs/banc-d-essai.md ; un schéma qui en emploie un autre est refusé
par `verifier_schema`, pour qu'aucun mot ne soit ignoré en silence.
"""

from __future__ import annotations

import re

TYPES = ("object", "array", "string", "integer", "number", "boolean", "null")
ANNOTATIONS = ("$schema", "$id", "title", "description")
MOTS = ANNOTATIONS + (
    "type",
    "enum",
    "properties",
    "required",
    "additionalProperties",
    "items",
    "minItems",
    "maxItems",
    "minLength",
    "maxLength",
    "pattern",
    "minimum",
    "maximum",
    "exclusiveMinimum",
    "anyOf",
    "$ref",
    "$defs",
)
_REF = re.compile(r"#/\$defs/([A-Za-z0-9_-]+)")


def _est_entier(valeur: object) -> bool:
    if isinstance(valeur, bool):
        return False
    if isinstance(valeur, int):
        return True
    return isinstance(valeur, float) and valeur.is_integer()


def _est_nombre(valeur: object) -> bool:
    return not isinstance(valeur, bool) and isinstance(valeur, (int, float))


def a_le_type(valeur: object, nom: str) -> bool:
    """Vrai si la valeur JSON est du type JSON Schema nommé."""
    if nom == "object":
        return isinstance(valeur, dict)
    if nom == "array":
        return isinstance(valeur, list)
    if nom == "string":
        return isinstance(valeur, str)
    if nom == "integer":
        return _est_entier(valeur)
    if nom == "number":
        return _est_nombre(valeur)
    if nom == "boolean":
        return isinstance(valeur, bool)
    return nom == "null" and valeur is None


def egal(a: object, b: object) -> bool:
    """L'égalité de JSON Schema : un booléen n'est jamais un nombre, 1 et 1.0 sont égaux."""
    if _est_nombre(a) and _est_nombre(b):
        return a == b
    if isinstance(a, list) and isinstance(b, list):
        return len(a) == len(b) and all(egal(x, y) for x, y in zip(a, b))
    if isinstance(a, dict) and isinstance(b, dict):
        return a.keys() == b.keys() and all(egal(a[cle], b[cle]) for cle in a)
    return type(a) is type(b) and a == b


def _entier_positif(valeur: object) -> bool:
    return isinstance(valeur, int) and not isinstance(valeur, bool) and valeur >= 0


def verifier_schema(schema: object) -> list[str]:
    """Les défauts d'un schéma : mot hors du sous-ensemble, valeur mal formée, référence introuvable."""
    if not isinstance(schema, dict):
        return ["# : un schéma est un objet"]
    definitions = schema.get("$defs")
    noms = set(definitions) if isinstance(definitions, dict) else set()
    defauts: list[str] = []
    _verifier_noeud(schema, "#", noms, defauts, racine=True)
    return defauts


def _verifier_noeud(noeud: object, endroit: str, noms: set[str], defauts: list[str], racine: bool = False) -> None:
    if not isinstance(noeud, dict):
        defauts.append(f"{endroit} : un schéma est un objet")
        return
    for mot in sorted(noeud):
        if mot not in MOTS:
            defauts.append(f"{endroit} : mot non pris en charge : {mot}")
    if "$defs" in noeud:
        definitions = noeud["$defs"]
        if not racine:
            defauts.append(f"{endroit} : $defs n'est admis qu'à la racine")
        elif not isinstance(definitions, dict):
            defauts.append(f"{endroit}/$defs : un objet est attendu")
        else:
            for nom, sous_schema in definitions.items():
                _verifier_noeud(sous_schema, f"{endroit}/$defs/{nom}", noms, defauts)
    if "$ref" in noeud:
        reference = noeud["$ref"]
        correspondance = _REF.fullmatch(reference) if isinstance(reference, str) else None
        if correspondance is None:
            defauts.append(f"{endroit}/$ref : une référence #/$defs/<nom> est attendue")
        elif correspondance.group(1) not in noms:
            defauts.append(f"{endroit}/$ref : définition introuvable : {reference}")
        autres = [mot for mot in noeud if mot != "$ref" and mot not in ANNOTATIONS]
        if autres:
            defauts.append(f"{endroit} : $ref ne se combine pas avec {', '.join(sorted(autres))}")
    if "type" in noeud:
        types = noeud["type"]
        liste = types if isinstance(types, list) else [types]
        if not liste or any(t not in TYPES for t in liste) or len(set(map(str, liste))) != len(liste):
            defauts.append(f"{endroit}/type : un type, ou une liste de types distincts, est attendu")
    if "enum" in noeud and not (isinstance(noeud["enum"], list) and noeud["enum"]):
        defauts.append(f"{endroit}/enum : une liste non vide est attendue")
    if "properties" in noeud:
        proprietes = noeud["properties"]
        if not isinstance(proprietes, dict):
            defauts.append(f"{endroit}/properties : un objet est attendu")
        else:
            for nom, sous_schema in proprietes.items():
                _verifier_noeud(sous_schema, f"{endroit}/properties/{nom}", noms, defauts)
    if "required" in noeud:
        requis = noeud["required"]
        proprietes = noeud.get("properties", {})
        if (
            not isinstance(requis, list)
            or not all(isinstance(nom, str) for nom in requis)
            or len(set(requis)) != len(requis)
        ):
            defauts.append(f"{endroit}/required : une liste de noms distincts est attendue")
        elif isinstance(proprietes, dict):
            for nom in requis:
                if nom not in proprietes:
                    defauts.append(f"{endroit}/required : {nom} n'est pas dans properties")
    if "additionalProperties" in noeud and not isinstance(noeud["additionalProperties"], bool):
        defauts.append(f"{endroit}/additionalProperties : un booléen est attendu")
    if "items" in noeud:
        _verifier_noeud(noeud["items"], f"{endroit}/items", noms, defauts)
    if "anyOf" in noeud:
        variantes = noeud["anyOf"]
        if not isinstance(variantes, list) or not variantes:
            defauts.append(f"{endroit}/anyOf : une liste non vide de schémas est attendue")
        else:
            for rang, sous_schema in enumerate(variantes):
                _verifier_noeud(sous_schema, f"{endroit}/anyOf/{rang}", noms, defauts)
    for mot in ("minItems", "maxItems", "minLength", "maxLength"):
        if mot in noeud and not _entier_positif(noeud[mot]):
            defauts.append(f"{endroit}/{mot} : un entier positif ou nul est attendu")
    for mot in ("minimum", "maximum", "exclusiveMinimum"):
        if mot in noeud and not _est_nombre(noeud[mot]):
            defauts.append(f"{endroit}/{mot} : un nombre est attendu")
    if "pattern" in noeud:
        motif = noeud["pattern"]
        try:
            re.compile(motif)
        except (TypeError, re.error):
            defauts.append(f"{endroit}/pattern : une expression régulière est attendue")
    for mot in ("title", "description", "$schema", "$id"):
        if mot in noeud and not isinstance(noeud[mot], str):
            defauts.append(f"{endroit}/{mot} : un texte est attendu")


def valider(instance: object, schema: dict) -> list[str]:
    """Les écarts d'une valeur JSON à un schéma déjà vérifié, chacun avec son chemin ($.lignes[0])."""
    erreurs: list[str] = []
    _valider(instance, schema, schema, "$", erreurs)
    return erreurs


def _valider(valeur: object, noeud: dict, racine: dict, chemin: str, erreurs: list[str]) -> None:
    if "$ref" in noeud:
        nom = noeud["$ref"].rsplit("/", 1)[1]
        _valider(valeur, racine["$defs"][nom], racine, chemin, erreurs)
        return
    if "type" in noeud:
        types = noeud["type"] if isinstance(noeud["type"], list) else [noeud["type"]]
        if not any(a_le_type(valeur, nom) for nom in types):
            erreurs.append(f"{chemin} : type attendu {' ou '.join(types)}")
            return
    if "enum" in noeud and not any(egal(valeur, choix) for choix in noeud["enum"]):
        erreurs.append(f"{chemin} : valeur hors de l'énumération")
    if "anyOf" in noeud:
        if not any(not valider_dans(valeur, variante, racine) for variante in noeud["anyOf"]):
            erreurs.append(f"{chemin} : aucune des formes admises")
    if isinstance(valeur, dict):
        proprietes = noeud.get("properties", {})
        for nom in noeud.get("required", []):
            if nom not in valeur:
                erreurs.append(f"{chemin} : champ obligatoire absent : {nom}")
        for nom in sorted(valeur):
            if nom in proprietes:
                _valider(valeur[nom], proprietes[nom], racine, f"{chemin}.{nom}", erreurs)
            elif noeud.get("additionalProperties") is False:
                erreurs.append(f"{chemin} : champ non admis : {nom}")
    if isinstance(valeur, list):
        if "items" in noeud:
            for rang, element in enumerate(valeur):
                _valider(element, noeud["items"], racine, f"{chemin}[{rang}]", erreurs)
        if "minItems" in noeud and len(valeur) < noeud["minItems"]:
            erreurs.append(f"{chemin} : au moins {noeud['minItems']} élément(s) attendu(s)")
        if "maxItems" in noeud and len(valeur) > noeud["maxItems"]:
            erreurs.append(f"{chemin} : au plus {noeud['maxItems']} élément(s) attendu(s)")
    if isinstance(valeur, str):
        if "minLength" in noeud and len(valeur) < noeud["minLength"]:
            erreurs.append(f"{chemin} : au moins {noeud['minLength']} caractère(s) attendu(s)")
        if "maxLength" in noeud and len(valeur) > noeud["maxLength"]:
            erreurs.append(f"{chemin} : au plus {noeud['maxLength']} caractère(s) attendu(s)")
        if "pattern" in noeud and re.search(noeud["pattern"], valeur) is None:
            erreurs.append(f"{chemin} : ne suit pas le motif {noeud['pattern']}")
    if _est_nombre(valeur):
        if "minimum" in noeud and valeur < noeud["minimum"]:
            erreurs.append(f"{chemin} : au moins {noeud['minimum']} attendu")
        if "maximum" in noeud and valeur > noeud["maximum"]:
            erreurs.append(f"{chemin} : au plus {noeud['maximum']} attendu")
        if "exclusiveMinimum" in noeud and valeur <= noeud["exclusiveMinimum"]:
            erreurs.append(f"{chemin} : plus de {noeud['exclusiveMinimum']} attendu")


def valider_dans(valeur: object, noeud: dict, racine: dict) -> list[str]:
    """Les écarts d'une valeur à un nœud d'un schéma, ses références lues dans la racine."""
    erreurs: list[str] = []
    _valider(valeur, noeud, racine, "$", erreurs)
    return erreurs
