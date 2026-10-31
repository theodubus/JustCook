"""Les schémas des tâches et le corpus du banc, dans le dépôt, sont bien formés : sinon la CI échoue."""

from pathlib import Path

from banc_ia.corpus import charger_corpus, charger_schemas
from banc_ia.taches import TACHES

RACINE = Path(__file__).resolve().parent.parent


def test_les_schemas_et_le_corpus_du_depot_sont_bien_formes():
    schemas, defauts = charger_schemas(RACINE / "ia" / "taches")
    _, defauts_du_corpus = charger_corpus(RACINE / "banc" / "corpus", schemas)
    defauts += defauts_du_corpus
    assert defauts == [], "\n".join(str(defaut) for defaut in defauts)
    assert sorted(schemas) == sorted(TACHES)
