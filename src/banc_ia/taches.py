"""Les tâches d'IA que le banc sait noter, et comment chacune se note.

Une sortie se compare à son annotation élément par élément : une ligne de
ticket ou un produit vu est juste si tous ses champs notés le sont (voir
docs/specs/banc-d-essai.md). Les quantités se ramènent d'abord aux unités
de base, par une règle écrite en code, jamais par l'IA.
"""

from __future__ import annotations

import unicodedata
from collections import Counter
from dataclasses import dataclass, field
from typing import Callable

FACTEURS = {"g": ("g", 1), "kg": ("g", 1000), "ml": ("ml", 1), "cl": ("ml", 10), "l": ("ml", 1000), "piece": ("piece", 1)}


def normaliser(texte: object) -> object:
    """Un texte sans accents, en minuscules, espaces réduits ; une autre valeur passe telle quelle."""
    if not isinstance(texte, str):
        return texte
    decompose = unicodedata.normalize("NFKD", texte)
    sans_accents = "".join(c for c in decompose if not unicodedata.combining(c))
    return " ".join(sans_accents.casefold().split())


def en_unites_de_base(quantite: object) -> object:
    """Une quantité précise ramenée en g, ml ou pièce, sous forme comparable ; None reste None."""
    if quantite is None:
        return None
    unite, facteur = FACTEURS[quantite["unite"]]
    return (round(quantite["valeur"] * facteur, 6), unite)


def f1(attendus: list, obtenus: list) -> float:
    """Le F1 de deux multiensembles : 1 si les deux sont vides."""
    if not attendus and not obtenus:
        return 1.0
    communs = sum((Counter(attendus) & Counter(obtenus)).values())
    return 2 * communs / (len(attendus) + len(obtenus))


def _lignes(sortie: dict) -> list[tuple]:
    return [
        (normaliser(ligne["aliment"]), ligne["nombre"], en_unites_de_base(ligne["conditionnement"]))
        for ligne in sortie["lignes"]
    ]


def _produits(sortie: dict) -> list[tuple]:
    return [
        (
            normaliser(produit["aliment"]),
            produit["nombre"],
            en_unites_de_base(produit["conditionnement"]),
            produit["niveau"],
        )
        for produit in sortie["produits"]
    ]


def score_ticket(attendu: dict, sortie: dict) -> float:
    """Le F1 des lignes justes : aliment, nombre et conditionnement."""
    return f1(_lignes(attendu), _lignes(sortie))


def aliments_ticket(attendu: dict, sortie: dict) -> float:
    """Le F1 des seuls aliments des lignes."""
    return f1([ligne[0] for ligne in _lignes(attendu)], [ligne[0] for ligne in _lignes(sortie)])


def en_tete_ticket(attendu: dict, sortie: dict) -> float:
    """La part juste de l'en-tête : enseigne et date."""
    justes = (normaliser(attendu["enseigne"]) == normaliser(sortie["enseigne"])) + (
        attendu["date"] == sortie["date"]
    )
    return justes / 2


def score_photo_produits(attendu: dict, sortie: dict) -> float:
    """Le F1 des produits justes : aliment, nombre, conditionnement et niveau."""
    return f1(_produits(attendu), _produits(sortie))


def aliments_photo_produits(attendu: dict, sortie: dict) -> float:
    """Le F1 des seuls aliments des produits."""
    return f1([produit[0] for produit in _produits(attendu)], [produit[0] for produit in _produits(sortie)])


@dataclass(frozen=True)
class Tache:
    """Une tâche notée par le banc : son schéma, son score, ses mesures d'appoint."""

    nom: str
    schema: str
    score: Callable[[dict, dict], float]
    mesures: dict[str, Callable[[dict, dict], float]] = field(default_factory=dict)


TACHES = {
    "ticket": Tache(
        "ticket",
        "ticket.schema.json",
        score_ticket,
        {"aliments": aliments_ticket, "en-tete": en_tete_ticket},
    ),
    "photo-produits": Tache(
        "photo-produits",
        "photo-produits.schema.json",
        score_photo_produits,
        {"aliments": aliments_photo_produits},
    ),
}
