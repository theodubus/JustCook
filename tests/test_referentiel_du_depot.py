"""Le référentiel livré avec l'app est juste, et couvre les photos du corpus : sinon la CI échoue."""

import json
from pathlib import Path

from referentiel.controle import noms_connus, verifier

RACINE = Path(__file__).resolve().parent.parent


def test_le_referentiel_du_depot_est_juste():
    aliments, defauts = verifier(RACINE / "referentiel")
    assert defauts == [], "\n".join(str(defaut) for defaut in defauts)
    assert len(aliments) >= 150


def test_chaque_aliment_des_photos_du_corpus_est_au_referentiel():
    connus = noms_connus(verifier(RACINE / "referentiel")[0])
    annotations = sorted((RACINE / "banc" / "corpus" / "photo-produits").glob("*.json"))
    vus = {
        produit["aliment"]
        for annotation in annotations
        for produit in json.loads(annotation.read_text(encoding="utf-8"))["attendu"]["produits"]
    }
    assert vus and sorted(nom for nom in vus if nom.lower() not in connus) == []
