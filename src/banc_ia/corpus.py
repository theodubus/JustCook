"""Les schémas des tâches et le corpus annoté du banc : leur lecture et leur forme.

Format décrit dans docs/specs/banc-d-essai.md : un dossier par tâche sous
banc/corpus, et pour chaque entrée une photo `<id>.<ext>` et son
annotation `<id>.json`.
"""

from __future__ import annotations

from dataclasses import dataclass
from pathlib import Path

from banc_ia.schema import valider, verifier_schema
from banc_ia.taches import TACHES
from cas_essai.verificateur import Defaut, est_cle, lire_json_strict

FORMAT = 1
EXTENSIONS = (".jpg", ".jpeg", ".png", ".webp")
CHAMPS = ("format", "tache", "entree", "attendu")
CHAMPS_FACULTATIFS = ("note",)
SUFFIXE_SCHEMA = ".schema.json"


@dataclass(frozen=True)
class Entree:
    """Une entrée annotée du corpus : la photo et la sortie attendue."""

    tache: str
    identifiant: str
    chemin: Path
    attendu: dict


def lire_json(chemin: Path) -> tuple[object, list[Defaut]]:
    """Le contenu JSON strict d'un fichier, ou le défaut qui l'empêche."""
    try:
        return lire_json_strict(chemin.read_bytes().decode()), []
    except UnicodeDecodeError:
        return None, [Defaut(str(chemin), "racine", "le fichier n'est pas en UTF-8")]
    except ValueError as erreur:
        return None, [Defaut(str(chemin), "racine", str(erreur))]


def charger_schemas(dossier: Path) -> tuple[dict[str, dict], list[Defaut]]:
    """Le schéma de chaque tâche connue, vérifié ; et les défauts trouvés."""
    if not dossier.is_dir():
        return {}, [Defaut(str(dossier), "racine", "dossier introuvable")]
    schemas: dict[str, dict] = {}
    defauts: list[Defaut] = []
    attendus = {tache.schema: tache.nom for tache in TACHES.values()}
    for chemin in sorted(dossier.glob(f"*{SUFFIXE_SCHEMA}")):
        if chemin.name not in attendus:
            defauts.append(Defaut(str(chemin), "racine", "schéma d'aucune tâche connue"))
    for nom_fichier, tache in sorted(attendus.items()):
        chemin = dossier / nom_fichier
        if not chemin.is_file():
            defauts.append(Defaut(str(chemin), "racine", f"schéma de la tâche {tache} introuvable"))
            continue
        schema, lecture = lire_json(chemin)
        defauts.extend(lecture)
        if lecture:
            continue
        ecarts = verifier_schema(schema)
        defauts.extend(Defaut(str(chemin), "schéma", ecart) for ecart in ecarts)
        if not ecarts:
            schemas[tache] = schema
    return schemas, defauts


def verifier_annotation(document: object, chemin: Path, schema: dict | None) -> list[Defaut]:
    """Les défauts d'une annotation lue, dans le dossier de sa tâche."""
    fichier = str(chemin)
    if not isinstance(document, dict):
        return [Defaut(fichier, "racine", "un objet est attendu")]
    defauts: list[Defaut] = []
    for champ in CHAMPS:
        if champ not in document:
            defauts.append(Defaut(fichier, champ, "champ obligatoire absent"))
    for champ in sorted(document):
        if champ not in CHAMPS + CHAMPS_FACULTATIFS:
            defauts.append(Defaut(fichier, champ, "champ inconnu"))
    if "format" in document and (type(document["format"]) is not int or document["format"] != FORMAT):
        defauts.append(Defaut(fichier, "format", f"le format {FORMAT} est attendu"))
    tache = chemin.parent.name
    if "tache" in document and document["tache"] != tache:
        defauts.append(Defaut(fichier, "tache", f"la tâche du dossier est attendue : {tache}"))
    if "entree" in document:
        entree = document["entree"]
        admis = [chemin.stem + extension for extension in EXTENSIONS]
        if entree not in admis:
            defauts.append(
                Defaut(fichier, "entree", f"la photo {chemin.stem}.<{'|'.join(e[1:] for e in EXTENSIONS)}> est attendue")
            )
        elif not (chemin.parent / entree).is_file():
            defauts.append(Defaut(fichier, "entree", f"fichier introuvable : {entree}"))
    if "attendu" in document and schema is not None:
        for ecart in valider(document["attendu"], schema):
            defauts.append(Defaut(fichier, "attendu", ecart))
    if "note" in document and not (isinstance(document["note"], str) and document["note"].strip()):
        defauts.append(Defaut(fichier, "note", "un texte non vide est attendu"))
    return defauts


def _charger_tache(dossier: Path, schema: dict | None) -> tuple[list[Entree], list[Defaut]]:
    entrees: list[Entree] = []
    defauts: list[Defaut] = []
    fichiers = sorted(chemin for chemin in dossier.iterdir() if not chemin.name.startswith("."))
    references: set[str] = set()
    for chemin in fichiers:
        if chemin.is_dir():
            defauts.append(Defaut(str(chemin), "racine", "un dossier de tâche ne contient que des fichiers"))
        elif chemin.suffix == ".json":
            if not est_cle(chemin.stem):
                defauts.append(
                    Defaut(str(chemin), "racine", "un identifiant en clé est attendu (0001, ticket-lidl-1)")
                )
                continue
            document, lecture = lire_json(chemin)
            ecarts = lecture or verifier_annotation(document, chemin, schema)
            defauts.extend(ecarts)
            if isinstance(document, dict) and isinstance(document.get("entree"), str):
                references.add(document["entree"])
            if not ecarts and schema is not None:
                photo = chemin.parent / document["entree"]
                entrees.append(Entree(dossier.name, chemin.stem, photo, document["attendu"]))
        elif chemin.suffix.lower() not in EXTENSIONS:
            defauts.append(Defaut(str(chemin), "racine", "fichier non admis : une photo ou son annotation"))
    for chemin in fichiers:
        if chemin.is_file() and chemin.suffix.lower() in EXTENSIONS and chemin.name not in references:
            defauts.append(Defaut(str(chemin), "racine", "photo sans annotation"))
    return entrees, defauts


def charger_corpus(racine: Path, schemas: dict[str, dict]) -> tuple[list[Entree], list[Defaut]]:
    """Les entrées annotées du corpus, et ses défauts de forme."""
    if not racine.is_dir():
        return [], [Defaut(str(racine), "racine", "dossier introuvable")]
    entrees: list[Entree] = []
    defauts: list[Defaut] = []
    for chemin in sorted(racine.iterdir()):
        if chemin.name.startswith(".") or chemin.name == "README.md":
            continue
        if not chemin.is_dir():
            defauts.append(Defaut(str(chemin), "racine", "fichier hors d'un dossier de tâche"))
        elif chemin.name not in TACHES:
            defauts.append(Defaut(str(chemin), "racine", "tâche inconnue"))
        else:
            trouvees, ecarts = _charger_tache(chemin, schemas.get(chemin.name))
            entrees.extend(trouvees)
            defauts.extend(ecarts)
    return entrees, defauts
