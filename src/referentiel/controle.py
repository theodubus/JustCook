"""Contrôle le référentiel d'aliments : sa forme, et chaque chiffre contre sa source.

Le format et ses règles sont dans docs/specs/referentiel.md.
"""

from __future__ import annotations

from pathlib import Path

from banc_ia.corpus import lire_json
from cas_essai.verificateur import Defaut, est_cle, est_nombre
from referentiel.sources import Duree, conseils, densite, durees, lire_extrait, poids_piece

EMPLACEMENTS = ("frigo", "placard", "congelateur")
DIMENSIONS = ("masse", "volume", "piece")
UNITES = {"masse": "g", "volume": "ml", "piece": "piece"}
ALLERGENES = (
    "gluten", "crustaces", "oeufs", "poissons", "arachides", "soja", "lait",
    "fruits-a-coque", "celeri", "moutarde", "sesame", "sulfites", "lupin", "mollusques",
)
REGIMES = ("vegetarien", "vegan", "sans-gluten", "sans-lactose", "halal", "casher")
CATEGORIES_BRUTES = ("fruit", "legume", "legume-de-garde", "salade-et-herbe", "oeuf")
MESURES = {"densite_g_par_ml": densite, "poids_piece_g": poids_piece}
CHAMPS = (
    "cle", "noms", "synonymes", "categorie", "rayon", "dimension", "conservation", "mesures",
    "etiquettes_regime", "allergenes",
)
CHAMPS_FACULTATIFS = ("conditionnement_type",)
CHAMPS_CONSERVATION = {"ferme_jours_min", "ferme_jours_max", "ouvert_jours", "source", "raison", "borne"}
CHAMPS_MESURE = {"valeur", "source", "raison"}
CHAMPS_CATEGORIE = ("cle", "noms", "demi_vie_jours", "chere", "aliment_type", "densite_utile")


class Extraits:
    """Les deux extraits de sources, chaque ligne sous la référence qui la désigne."""

    def __init__(self, dossier: Path) -> None:
        foodkeeper = lire_extrait(dossier / "foodkeeper.csv", "ID")
        fooddata = lire_extrait(dossier / "fooddata.csv", "portion")
        self.foodkeeper = {f"foodkeeper:{cle}": ligne for cle, ligne in foodkeeper.items()}
        self.fooddata = {f"fooddata:{cle}": ligne for cle, ligne in fooddata.items()}

    def lignes(self, reference: object) -> list[dict[str, str]]:
        """Les lignes de `foodkeeper:<id>[+<id>]` ; aucune si l'une d'elles n'existe pas."""
        premiere, *suite = str(reference).split("+")
        lignes = [self.foodkeeper.get(cle) for cle in (premiere, *(f"foodkeeper:{cle}" for cle in suite))]
        return [] if None in lignes else lignes

    def durees(self, reference: object) -> dict[str, Duree]:
        """La conservation par emplacement que donne une référence à FoodKeeper ; vide si elle ne mène nulle part."""
        return durees(self.lignes(reference))

    def mesure(self, champ: str, reference: object) -> float | None:
        """La densité ou le poids d'une pièce de `fooddata:<portion>` ; None si rien ne le donne."""
        portion = self.fooddata.get(reference)
        return None if portion is None else MESURES[champ](portion)


def _texte(valeur: object) -> bool:
    return isinstance(valeur, str) and valeur != "" and valeur == valeur.strip()


def _jours(valeur: object) -> bool:
    return type(valeur) is int and valeur > 0


def _projet(valeur: dict) -> str | None:
    """Ce qui manque à un chiffre du projet : il dit sa raison."""
    return None if _texte(valeur.get("raison")) else "un chiffre du projet dit sa raison"


def verifier_conservation(emplacement: str, valeur: object, extraits: Extraits) -> str | None:
    """Le défaut d'une conservation à un emplacement, ou None."""
    if emplacement not in EMPLACEMENTS or not isinstance(valeur, dict) or not set(valeur) <= CHAMPS_CONSERVATION:
        return "emplacement ou champ inconnu"
    duree = Duree(valeur.get("ferme_jours_min"), valeur.get("ferme_jours_max"), valeur.get("ouvert_jours"))
    if not (_jours(duree.ferme_min) and _jours(duree.ferme_max) and duree.ferme_min <= duree.ferme_max):
        return "les jours fermés sont deux entiers positifs, dans l'ordre"
    if duree.ouvert is not None and not _jours(duree.ouvert):
        return "les jours ouverts sont un entier positif"
    if valeur.get("source") != "projet":
        attendue = extraits.durees(valeur.get("source")).get(emplacement)
        if duree != attendue:
            return f"la source donne {attendue}"
        lus = conseils(extraits.lignes(valeur["source"]), emplacement)
        return f"la source ajoute {lus} : dire dans `raison` ce qui s'applique" if lus and "raison" not in valeur else None
    if "borne" in valeur:
        borne = extraits.durees(valeur["borne"]).get(emplacement)
        if borne is None:
            return "la borne ne donne rien à cet emplacement"
        if duree.ferme_min > borne.ferme_min or duree.ferme_max > borne.ferme_max:
            return f"moins prudent que sa borne, {borne}"
        if borne.ouvert is not None and (duree.ouvert is None or duree.ouvert > borne.ouvert):
            return f"moins prudent que sa borne, {borne}"
    return _projet(valeur)


def verifier_mesure(champ: str, valeur: object, extraits: Extraits) -> str | None:
    """Le défaut d'une densité ou d'un poids de pièce, ou None."""
    if champ not in MESURES or not isinstance(valeur, dict) or not set(valeur) <= CHAMPS_MESURE:
        return "mesure ou champ inconnu"
    nombre = valeur.get("valeur")
    if not est_nombre(nombre) or nombre <= 0:
        return "la valeur est un nombre positif"
    if valeur.get("source") == "projet":
        return _projet(valeur)
    attendue = extraits.mesure(champ, valeur.get("source"))
    return None if nombre == attendue else f"la source donne {attendue}"


def _manques(aliment: dict, categorie: dict) -> list[str]:
    """La mesure qui sert à cet aliment, s'il ne l'a pas."""
    if aliment["dimension"] == "piece":
        utile = "poids_piece_g"
    elif aliment["dimension"] == "volume" or categorie["densite_utile"]:
        utile = "densite_g_par_ml"
    else:
        return []
    return [] if utile in aliment["mesures"] else [f"{utile} manque"]


def _parmi(valeurs: object, admises: tuple[str, ...]) -> bool:
    return isinstance(valeurs, list) and len(set(valeurs)) == len(valeurs) and set(valeurs) <= set(admises)


def verifier_aliment(aliment: dict, categories: dict[str, dict], rayons: dict[str, dict], extraits: Extraits) -> list[str]:
    """Les défauts d'un aliment dont les champs sont là."""
    if aliment["categorie"] not in categories or aliment["rayon"] not in rayons or aliment["dimension"] not in DIMENSIONS:
        return ["catégorie, rayon ou dimension inconnus"]
    defauts = []
    synonymes = aliment["synonymes"].get("fr")
    if not _texte(aliment["noms"].get("fr")) or not isinstance(synonymes, list) or not all(map(_texte, synonymes)):
        defauts.append("un nom français, et des synonymes français, sans blanc autour")
    if not _parmi(aliment["allergenes"], ALLERGENES) or not _parmi(aliment["etiquettes_regime"], REGIMES):
        defauts.append("allergène ou régime inconnu, ou répété")
    elif aliment["categorie"] not in CATEGORIES_BRUTES and {"halal", "casher"} & set(aliment["etiquettes_regime"]):
        defauts.append("halal et casher ne se posent que sur un végétal brut ou un œuf")
    if not aliment["conservation"]:
        defauts.append("aucune conservation")
    for emplacement, valeur in aliment["conservation"].items():
        if defaut := verifier_conservation(emplacement, valeur, extraits):
            defauts.append(f"{emplacement} : {defaut}")
    for champ, valeur in aliment["mesures"].items():
        if defaut := verifier_mesure(champ, valeur, extraits):
            defauts.append(f"{champ} : {defaut}")
    if "conditionnement_type" in aliment:
        achat = aliment["conditionnement_type"]
        if achat.get("unite") != UNITES[aliment["dimension"]] or not est_nombre(achat.get("valeur")) or achat["valeur"] <= 0:
            defauts.append("le conditionnement type se compte dans l'unité de l'aliment")
    return defauts + _manques(aliment, categories[aliment["categorie"]])


def _par_cle(elements: object, champs: tuple[str, ...], facultatifs: tuple[str, ...] = ()) -> tuple[dict[str, dict], list[str]]:
    """Les éléments par leur clé, et les défauts de ceux qui n'ont pas les bons champs."""
    trouves: dict[str, dict] = {}
    defauts = []
    for rang, element in enumerate(elements if isinstance(elements, list) else [None]):
        if not isinstance(element, dict) or not set(champs) <= set(element) <= {*champs, *facultatifs}:
            defauts.append(f"élément {rang} : ses champs ne sont pas ceux du format")
        elif not est_cle(element["cle"]) or element["cle"] in trouves:
            defauts.append(f"élément {rang} : clé invalide ou répétée")
        else:
            trouves[element["cle"]] = element
    return trouves, defauts


def noms_connus(aliments: dict[str, dict]) -> dict[str, list[str]]:
    """Pour chaque nom ou synonyme français, en minuscules, les aliments qu'il désigne."""
    connus: dict[str, list[str]] = {}
    for cle, aliment in aliments.items():
        for nom in {n.lower() for n in [aliment["noms"]["fr"], *aliment["synonymes"]["fr"]]}:
            connus.setdefault(nom, []).append(cle)
    return connus


def verifier(dossier: Path) -> tuple[dict[str, dict], list[Defaut]]:
    """Les aliments du référentiel, par leur clé, et tous ses défauts."""
    chemins = {nom: dossier / f"{nom}.json" for nom in ("rayons", "categories", "aliments")}
    contenus, defauts = {}, []
    for nom, chemin in chemins.items():
        contenus[nom], lecture = lire_json(chemin)
        defauts += lecture
    if defauts:
        return {}, defauts

    def signaler(nom: str, endroit: str, messages: list[str]) -> None:
        defauts.extend(Defaut(str(chemins[nom]), endroit, message) for message in messages)

    rayons, manques = _par_cle(contenus["rayons"], ("cle", "noms"))
    signaler("rayons", "racine", manques)
    categories, manques = _par_cle(contenus["categories"], CHAMPS_CATEGORIE)
    signaler("categories", "racine", manques)
    aliments, manques = _par_cle(contenus["aliments"], CHAMPS, CHAMPS_FACULTATIFS)
    signaler("aliments", "racine", manques)
    extraits = Extraits(dossier / "sources")
    for cle, aliment in aliments.items():
        signaler("aliments", cle, verifier_aliment(aliment, categories, rayons, extraits))
    for cle, categorie in categories.items():
        if not _jours(categorie["demi_vie_jours"]) or type(categorie["chere"]) is not bool:
            signaler("categories", cle, ["une demi-vie en jours entiers, et la marque chère, vraie ou fausse"])
        if aliments.get(categorie["aliment_type"], {}).get("categorie") != cle:
            signaler("categories", cle, ["son aliment type est l'un des siens"])
    if not defauts:
        for nom, cles in noms_connus(aliments).items():
            if len(cles) > 1:
                signaler("aliments", nom, [f"nom partagé par {', '.join(cles)}"])
    return aliments, defauts


def main(arguments: list[str]) -> int:
    """Contrôle le dossier donné (referentiel par défaut) ; rend 1 s'il y a un défaut."""
    aliments, defauts = verifier(Path(arguments[0] if arguments else "referentiel"))
    for defaut in defauts:
        print(defaut)
    print(f"{len(aliments)} aliment(s), {len(defauts)} défaut(s)")
    return 1 if defauts else 0
