"""Les chiffres du référentiel, calculés depuis les extraits de leurs sources.

Les règles de lecture sont dans docs/specs/referentiel.md : une durée de
FoodKeeper devient des jours, une portion de FoodData Central une densité ou
le poids d'une pièce.
"""

from __future__ import annotations

import csv
import re
from dataclasses import dataclass
from pathlib import Path

CONSEILS = {
    "placard": ("Pantry_tips", "DOP_Pantry_tips"),
    "frigo": ("Refrigerate_tips", "DOP_Refrigerate_tips"),
    "congelateur": ("Freeze_Tips", "DOP_Freeze_Tips"),
}
JOURS = {"Days": 1, "Weeks": 7, "Months": 30, "Year": 365, "Years": 365}
SANS_LIMITE = 3650
MILLILITRES = {
    "cup": 236.588, "fl oz": 29.574, "tablespoon": 14.787, "tbsp": 14.787, "teaspoon": 4.929, "tsp": 4.929,
}


@dataclass(frozen=True)
class Duree:
    """La conservation à un emplacement, en jours : fermé, au moins et au plus, puis ouvert."""

    ferme_min: int
    ferme_max: int
    ouvert: int | None = None


def lire_extrait(chemin: Path, cle: str) -> dict[str, dict[str, str]]:
    """Les lignes d'un extrait CSV, par la valeur de leur colonne `cle`."""
    lignes = csv.DictReader(chemin.read_bytes().decode().splitlines())
    return {ligne[cle]: ligne for ligne in lignes}


def _bornes(lignes: list[dict[str, str]], champ: str) -> tuple[int, int] | str | None:
    """Les bornes en jours du premier de `lignes` qui donne ce champ, sinon son texte ; None si aucun."""
    for ligne in lignes:
        for prefixe in ("DOP_", ""):
            unite = ligne.get(f"{prefixe}{champ}_Metric")
            if not unite:
                continue
            if unite == "Indefinitely":
                return SANS_LIMITE, SANS_LIMITE
            if unite not in JOURS:
                return unite
            return tuple(
                round(float(ligne[f"{prefixe}{champ}_{borne}"]) * JOURS[unite]) for borne in ("Min", "Max")
            )
    return None


def durees(lignes: list[dict[str, str]]) -> dict[str, Duree]:
    """La conservation par emplacement que donnent une ou plusieurs lignes de FoodKeeper."""
    lues = {
        champ: _bornes(lignes, champ)
        for champ in ("Pantry", "Pantry_After_Opening", "Refrigerate", "Refrigerate_After_Opening", "Freeze")
    }
    placard, frigo = lues["Pantry"], lues["Refrigerate"]
    bornes = {champ: valeur for champ, valeur in lues.items() if isinstance(valeur, tuple)}
    ouvert_frigo = bornes.get("Refrigerate_After_Opening", (None,))[0]
    ouvert_placard = bornes.get("Pantry_After_Opening", (ouvert_frigo,))[0]
    if frigo is None and ouvert_frigo is not None:
        frigo = placard
    trouvees = {"placard": (placard, ouvert_placard), "frigo": (frigo, ouvert_frigo), "congelateur": (lues["Freeze"], None)}
    return {
        emplacement: Duree(*ferme, ouvert)
        for emplacement, (ferme, ouvert) in trouvees.items()
        if isinstance(ferme, tuple)
    }


def conseils(lignes: list[dict[str, str]], emplacement: str) -> list[str]:
    """Ce que les lignes de FoodKeeper disent de cet emplacement, hors des durées."""
    return [ligne[colonne] for ligne in lignes for colonne in CONSEILS[emplacement] if ligne.get(colonne)]


def _volume(portion: dict[str, str]) -> float | None:
    """Le volume d'une portion, en ml, quand sa mesure commence par une unité de volume (`cup, chopped`)."""
    for unite, millilitres in MILLILITRES.items():
        if re.match(rf"{unite}\b", portion["mesure"]):
            return float(portion["quantite"]) * millilitres
    return None


def densite(portion: dict[str, str]) -> float | None:
    """La densité, en g/ml, que donne une portion mesurée en volume ; None si elle ne l'est pas."""
    volume = _volume(portion)
    return None if volume is None else round(float(portion["grammes"]) / volume, 2)


def poids_piece(portion: dict[str, str]) -> float | None:
    """Le poids d'une pièce, en g, que donne une portion comptée ; None si elle est mesurée en volume."""
    if _volume(portion) is not None:
        return None
    return round(float(portion["grammes"]) / float(portion["quantite"]), 1)
