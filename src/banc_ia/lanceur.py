"""Le banc d'essai de l'IA : vérifier le corpus, ou noter un fournisseur.

  python3 -m banc_ia verifier
  python3 -m banc_ia noter --fournisseur rejeu --sorties <dossier>
  python3 -m banc_ia noter --fournisseur <module>:<fabrique>

Un fournisseur reçoit le nom d'une tâche et le chemin d'une photo, et rend
le texte de sa sortie. Le fournisseur `rejeu` relit des sorties déjà
produites ailleurs (`<dossier>/<tâche>/<id>.json`) : il ne demande ni
réseau ni clé (ADR-0010). Voir docs/specs/banc-d-essai.md.
"""

from __future__ import annotations

import argparse
import importlib
import json
from dataclasses import asdict, dataclass
from pathlib import Path
from typing import Protocol

from banc_ia.corpus import Entree, charger_corpus, charger_schemas
from banc_ia.schema import valider
from banc_ia.taches import TACHES
from cas_essai.verificateur import lire_json_strict


class Fournisseur(Protocol):
    """Ce que le banc attend d'un fournisseur d'IA."""

    def executer(self, tache: str, photo: Path) -> str: ...


class Rejeu:
    """Rejoue les sorties enregistrées d'un fournisseur : `<dossier>/<tâche>/<id>.json`."""

    def __init__(self, dossier: Path) -> None:
        self.dossier = dossier

    def executer(self, tache: str, photo: Path) -> str:
        return (self.dossier / tache / f"{photo.stem}.json").read_bytes().decode()


def charger_fournisseur(designation: str, sorties: Path | None) -> Fournisseur:
    """`rejeu` (avec ses sorties), ou `module:fabrique`, une fabrique sans argument."""
    if designation == "rejeu":
        if sorties is None:
            raise ValueError("le fournisseur rejeu demande --sorties")
        return Rejeu(sorties)
    module, _, fabrique = designation.partition(":")
    if not module or not fabrique:
        raise ValueError(f"fournisseur inconnu : {designation} (rejeu, ou module:fabrique)")
    return getattr(importlib.import_module(module), fabrique)()


@dataclass(frozen=True)
class Resultat:
    """La note d'une entrée : son score, ses mesures d'appoint, et son rejet s'il y en a un."""

    tache: str
    identifiant: str
    score: float
    mesures: dict[str, float]
    rejet: str | None = None


def noter_entree(fournisseur: Fournisseur, entree: Entree, schema: dict) -> Resultat:
    """Note une entrée ; une sortie qui échoue, n'est pas du JSON ou sort du schéma vaut 0."""
    tache = TACHES[entree.tache]

    def rejet(motif: str) -> Resultat:
        zeros = {nom: 0.0 for nom in tache.mesures}
        return Resultat(entree.tache, entree.identifiant, 0.0, zeros, motif)

    try:
        texte = fournisseur.executer(entree.tache, entree.chemin)
    except Exception as erreur:  # un fournisseur en échec perd l'entrée, sans arrêter le banc
        return rejet(f"échec du fournisseur : {erreur}")
    try:
        sortie = lire_json_strict(texte)
    except ValueError as erreur:
        return rejet(f"sortie non JSON : {erreur}")
    ecarts = valider(sortie, schema)
    if ecarts:
        return rejet(f"sortie hors schéma : {ecarts[0]}")
    mesures = {nom: mesure(entree.attendu, sortie) for nom, mesure in tache.mesures.items()}
    return Resultat(entree.tache, entree.identifiant, tache.score(entree.attendu, sortie), mesures)


def noter(fournisseur: Fournisseur, entrees: list[Entree], schemas: dict[str, dict]) -> list[Resultat]:
    """Note chaque entrée avec le schéma de sa tâche."""
    return [noter_entree(fournisseur, entree, schemas[entree.tache]) for entree in entrees]


def resumer(resultats: list[Resultat]) -> dict[str, dict]:
    """Par tâche : le nombre d'entrées, le score moyen, les rejets, la moyenne de chaque mesure."""
    resume: dict[str, dict] = {}
    for tache in sorted({resultat.tache for resultat in resultats}):
        siens = [resultat for resultat in resultats if resultat.tache == tache]
        nombre = len(siens)
        resume[tache] = {
            "entrees": nombre,
            "score": sum(resultat.score for resultat in siens) / nombre,
            "rejets": sum(resultat.rejet is not None for resultat in siens),
            "mesures": {
                nom: sum(resultat.mesures[nom] for resultat in siens) / nombre
                for nom in TACHES[tache].mesures
            },
        }
    return resume


def ligne_de_tache(tache: str, chiffres: dict) -> str:
    """Le résumé d'une tâche, sur une ligne."""
    mesures = ", ".join(f"{nom} {valeur:.3f}" for nom, valeur in chiffres["mesures"].items())
    return (
        f"{tache} : score {chiffres['score']:.3f} sur {chiffres['entrees']} entrée(s), "
        f"{chiffres['rejets']} rejet(s) ; {mesures}"
    )


def _analyseur() -> argparse.ArgumentParser:
    analyseur = argparse.ArgumentParser(prog="banc_ia", description=__doc__)
    commandes = analyseur.add_subparsers(dest="commande", required=True)
    verifier = commandes.add_parser("verifier")
    noter_ = commandes.add_parser("noter")
    for commande in (verifier, noter_):
        commande.add_argument("--corpus", type=Path, default=Path("banc/corpus"))
        commande.add_argument("--schemas", type=Path, default=Path("ia/taches"))
    noter_.add_argument("--fournisseur", required=True)
    noter_.add_argument("--sorties", type=Path)
    noter_.add_argument("--tache", action="append", choices=sorted(TACHES))
    noter_.add_argument("--rapport", type=Path)
    return analyseur


def main(arguments: list[str]) -> int:
    """La commande : 0 si tout va, 1 si le corpus ou les schémas ont un défaut, 2 si le fournisseur manque."""
    options = _analyseur().parse_args(arguments)
    schemas, defauts = charger_schemas(options.schemas)
    entrees, defauts_du_corpus = charger_corpus(options.corpus, schemas)
    defauts += defauts_du_corpus
    for defaut in defauts:
        print(defaut)
    if options.commande == "verifier":
        print(f"{len(schemas)} schéma(s), {len(entrees)} entrée(s) annotée(s), {len(defauts)} défaut(s)")
        return 1 if defauts else 0
    if defauts:
        print("le corpus ou les schémas ont des défauts : rien n'est noté")
        return 1
    try:
        fournisseur = charger_fournisseur(options.fournisseur, options.sorties)
    except (ValueError, ImportError, AttributeError) as erreur:
        print(erreur)
        return 2
    choisies = [entree for entree in entrees if not options.tache or entree.tache in options.tache]
    resultats = noter(fournisseur, choisies, schemas)
    resume = resumer(resultats)
    for tache, chiffres in resume.items():
        print(ligne_de_tache(tache, chiffres))
    for resultat in resultats:
        if resultat.rejet is not None:
            print(f"rejet {resultat.tache}/{resultat.identifiant} : {resultat.rejet}")
    if not resume:
        print("aucune entrée à noter")
    if options.rapport is not None:
        rapport = {
            "fournisseur": options.fournisseur,
            "taches": resume,
            "entrees": [asdict(resultat) for resultat in resultats],
        }
        # ensure_ascii=None vaudrait False : mutant équivalent.
        texte = json.dumps(rapport, ensure_ascii=False, indent=2) + "\n"  # pragma: no mutate
        options.rapport.write_bytes(texte.encode())
    return 0
