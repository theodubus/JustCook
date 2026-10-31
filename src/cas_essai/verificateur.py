"""Vérifie la forme des fichiers de cas d'essai du domaine.

Le format est décrit dans docs/specs/cas-d-essai.md (ADR-0003). Le
vérificateur ne juge que la forme : le contenu d'`entree` et d'`attendu`
appartient à chaque règle.
"""

from __future__ import annotations

import json
import math
import re
from dataclasses import dataclass
from datetime import datetime
from pathlib import Path

FORMAT = 1
SUFFIXE = ".cas.json"

CHAMPS_FICHIER = ("format", "nom", "specification", "cas")
CHAMPS_CAS_OBLIGATOIRES = ("id", "regle", "heure", "entree")
CHAMPS_CAS_FACULTATIFS = ("attendu", "erreur", "tolerance", "note")

_CLE = re.compile(r"[a-z0-9]+(?:-[a-z0-9]+)*")
_INSTANT = re.compile(r"\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d{1,6})?Z")


@dataclass(frozen=True)
class Defaut:
    """Un défaut de forme : où il est, et ce qui ne va pas."""

    fichier: str
    endroit: str
    message: str

    def __str__(self) -> str:
        return f"{self.fichier}: {self.endroit}: {self.message}"


class _JsonInvalide(ValueError):
    pass


def _sans_doublon(paires: list[tuple[str, object]]) -> dict[str, object]:
    objet: dict[str, object] = {}
    for cle, valeur in paires:
        if cle in objet:
            raise _JsonInvalide(f"clé en double : {cle!r}")
        objet[cle] = valeur
    return objet


def _refuser_constante(nom: str) -> object:
    raise _JsonInvalide(f"constante non JSON : {nom}")


def lire_json_strict(texte: str) -> object:
    """Lit du JSON strict : une clé en double, NaN ou Infinity le refusent.

    Lève ValueError avec un message lisible.
    """
    try:
        return json.loads(
            texte,
            object_pairs_hook=_sans_doublon,
            parse_constant=_refuser_constante,
        )
    except json.JSONDecodeError as erreur:
        raise _JsonInvalide(
            f"JSON invalide, ligne {erreur.lineno}, colonne {erreur.colno} : {erreur.msg}"
        ) from erreur


def est_cle(valeur: object) -> bool:
    """Vrai pour une clé : minuscules ASCII et chiffres, mots séparés par des tirets."""
    return isinstance(valeur, str) and _CLE.fullmatch(valeur) is not None


def est_instant(valeur: object) -> bool:
    """Vrai pour un instant UTC ISO 8601 terminé par Z, et qui existe au calendrier."""
    if not isinstance(valeur, str) or _INSTANT.fullmatch(valeur) is None:
        return False
    try:
        datetime.fromisoformat(valeur[:-1] + "+00:00")
    except ValueError:
        return False
    return True


def est_nombre(valeur: object) -> bool:
    """Vrai pour un nombre JSON fini ; un booléen n'en est pas un."""
    if isinstance(valeur, bool):
        return False
    if isinstance(valeur, int):
        return True
    return isinstance(valeur, float) and math.isfinite(valeur)


def _est_phrase(valeur: object) -> bool:
    return (
        isinstance(valeur, str)
        and valeur == valeur.strip()
        and "\n" not in valeur
        and len(valeur) > 1
        and valeur.endswith(".")
    )


def _est_chemin_de_specification(valeur: object) -> bool:
    return isinstance(valeur, str) and valeur.endswith(".md") and not valeur.startswith("/")


def _champs_inconnus(objet: dict, admis: tuple[str, ...]) -> list[str]:
    return sorted(cle for cle in objet if cle not in admis)


def verifier_cas(cas: object, endroit: str, fichier: str = "") -> list[Defaut]:
    """Les défauts d'un cas, à l'endroit donné (`cas[2]`)."""
    if not isinstance(cas, dict):
        return [Defaut(fichier, endroit, "un cas est un objet")]
    defauts: list[Defaut] = []

    def defaut(champ: str, message: str) -> None:
        defauts.append(Defaut(fichier, f"{endroit}.{champ}", message))

    for champ in CHAMPS_CAS_OBLIGATOIRES:
        if champ not in cas:
            defaut(champ, "champ obligatoire absent")
    for champ in _champs_inconnus(cas, CHAMPS_CAS_OBLIGATOIRES + CHAMPS_CAS_FACULTATIFS):
        defaut(champ, "champ inconnu")

    if "id" in cas and not est_cle(cas["id"]):
        defaut("id", "une clé est attendue (minuscules, chiffres, tirets)")
    if "regle" in cas and not _est_phrase(cas["regle"]):
        defaut("regle", "une phrase est attendue : sur une ligne, terminée par un point")
    if "heure" in cas and not est_instant(cas["heure"]):
        defaut("heure", "un instant UTC est attendu : AAAA-MM-JJTHH:MM:SSZ")
    if "entree" in cas and not isinstance(cas["entree"], dict):
        defaut("entree", "un objet est attendu")

    a_attendu = "attendu" in cas
    a_erreur = "erreur" in cas
    if a_attendu and a_erreur:
        defaut("attendu", "un cas a soit attendu, soit erreur, pas les deux")
    elif not a_attendu and not a_erreur:
        defaut("attendu", "un cas a soit attendu, soit erreur")
    if a_erreur and not est_cle(cas["erreur"]):
        defaut("erreur", "une clé est attendue (minuscules, chiffres, tirets)")

    if "tolerance" in cas:
        tolerance = cas["tolerance"]
        if not est_nombre(tolerance) or tolerance < 0:
            defaut("tolerance", "un nombre positif ou nul est attendu")
        if not a_attendu:
            defaut("tolerance", "une tolérance ne va qu'avec attendu")
    if "note" in cas and not (isinstance(cas["note"], str) and cas["note"].strip()):
        defaut("note", "un texte non vide est attendu")
    return defauts


def verifier_document(document: object, fichier: str = "") -> list[Defaut]:
    """Les défauts d'un fichier de cas déjà lu, sans regarder le disque."""
    if not isinstance(document, dict):
        return [Defaut(fichier, "racine", "un objet est attendu")]
    defauts: list[Defaut] = []
    for champ in CHAMPS_FICHIER:
        if champ not in document:
            defauts.append(Defaut(fichier, champ, "champ obligatoire absent"))
    for champ in _champs_inconnus(document, CHAMPS_FICHIER):
        defauts.append(Defaut(fichier, champ, "champ inconnu"))

    if "format" in document:
        version = document["format"]
        if type(version) is not int or version != FORMAT:
            defauts.append(Defaut(fichier, "format", f"le format {FORMAT} est attendu"))
    if "nom" in document and not est_cle(document["nom"]):
        defauts.append(Defaut(fichier, "nom", "une clé est attendue (minuscules, chiffres, tirets)"))
    if "specification" in document:
        if not _est_chemin_de_specification(document["specification"]):
            defauts.append(
                Defaut(fichier, "specification", "un chemin relatif vers un fichier .md est attendu")
            )

    if "cas" in document:
        liste = document["cas"]
        if not isinstance(liste, list) or not liste:
            defauts.append(Defaut(fichier, "cas", "une liste non vide est attendue"))
        else:
            vus: set[str] = set()
            for rang, cas in enumerate(liste):
                endroit = f"cas[{rang}]"
                defauts.extend(verifier_cas(cas, endroit, fichier))
                identifiant = cas.get("id") if isinstance(cas, dict) else None
                if isinstance(identifiant, str):
                    if identifiant in vus:
                        defauts.append(
                            Defaut(fichier, f"{endroit}.id", f"identifiant en double : {identifiant}")
                        )
                    vus.add(identifiant)
    return defauts


def verifier_fichier(chemin: Path) -> list[Defaut]:
    """Les défauts d'un fichier de cas sur le disque.

    En plus de la forme : le nom de la règle est celui du fichier, et sa
    spécification existe à côté de lui.
    """
    fichier = str(chemin)
    try:
        texte = chemin.read_bytes().decode()
    except UnicodeDecodeError:
        return [Defaut(fichier, "racine", "le fichier n'est pas en UTF-8")]
    try:
        document = lire_json_strict(texte)
    except ValueError as erreur:
        return [Defaut(fichier, "racine", str(erreur))]

    defauts = verifier_document(document, fichier)
    if not isinstance(document, dict):
        return defauts
    attendu = chemin.name[: -len(SUFFIXE)] if chemin.name.endswith(SUFFIXE) else None
    nom = document.get("nom")
    if attendu is None:
        defauts.append(Defaut(fichier, "racine", f"le fichier doit finir par {SUFFIXE}"))
    elif est_cle(nom) and nom != attendu:
        defauts.append(Defaut(fichier, "nom", f"le nom doit être celui du fichier : {attendu}"))
    specification = document.get("specification")
    if _est_chemin_de_specification(specification) and not (chemin.parent / specification).is_file():
        defauts.append(
            Defaut(fichier, "specification", f"fichier introuvable : {specification}")
        )
    return defauts


def trouver_fichiers(racine: Path) -> list[Path]:
    """Les fichiers de cas sous une racine, dans un ordre stable."""
    return sorted(racine.rglob(f"*{SUFFIXE}"))


def verifier_arbre(racine: Path) -> list[Defaut]:
    """Les défauts de tous les fichiers de cas sous une racine qui doit exister."""
    if not racine.is_dir():
        return [Defaut(str(racine), "racine", "dossier introuvable")]
    defauts: list[Defaut] = []
    for chemin in trouver_fichiers(racine):
        defauts.extend(verifier_fichier(chemin))
    return defauts


def main(arguments: list[str]) -> int:
    """Vérifie les dossiers donnés (docs/specs par défaut) ; rend 1 s'il y a un défaut."""
    racines = [Path(argument) for argument in arguments] or [Path("docs/specs")]
    defauts: list[Defaut] = []
    nombre = 0
    for racine in racines:
        defauts.extend(verifier_arbre(racine))
        if racine.is_dir():
            nombre += len(trouver_fichiers(racine))
    for defaut in defauts:
        print(defaut)
    print(f"{nombre} fichier(s) de cas vérifié(s), {len(defauts)} défaut(s)")
    return 1 if defauts else 0
