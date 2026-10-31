"""Tous les cas d'essai du dépôt sont bien formés : un cas mal formé fait échouer la CI."""

from pathlib import Path

from cas_essai.verificateur import verifier_arbre

RACINE = Path(__file__).resolve().parent.parent


def test_tous_les_cas_du_depot_sont_bien_formes():
    defauts = verifier_arbre(RACINE / "docs" / "specs")
    assert defauts == [], "\n".join(str(defaut) for defaut in defauts)
