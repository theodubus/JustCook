"""Les chiffres tirés de FoodKeeper et de FoodData Central (src/referentiel/sources.py)."""

import pytest

from referentiel.sources import Duree, conseils, densite, durees, lire_extrait, poids_piece


def ligne(**champs):
    """Une ligne de FoodKeeper : `Pantry="1-2 Weeks"`, ou un texte sans nombre, `Freeze="Not Recommended"`."""
    lue = {}
    for champ, valeur in champs.items():
        bornes, _, unite = valeur.partition(" ")
        if "-" not in bornes:
            bornes, unite = "-", valeur
        lue[f"{champ}_Min"], lue[f"{champ}_Max"] = bornes.split("-")
        lue[f"{champ}_Metric"] = unite
    return lue


@pytest.mark.parametrize(
    ("unite", "jours"), [("Days", 1), ("Weeks", 7), ("Months", 30), ("Years", 365), ("Year", 365)]
)
def test_durees_chaque_unite_devient_des_jours(unite, jours):
    assert durees([ligne(Refrigerate=f"2-3 {unite}")]) == {"frigo": Duree(2 * jours, 3 * jours)}


def test_durees_une_fraction_s_arrondit():
    assert durees([ligne(Refrigerate="1.5-2.5 Weeks")]) == {"frigo": Duree(10, 18)}


def test_durees_depuis_l_achat_passent_avant_celles_depuis_la_fabrication():
    lue = ligne(Refrigerate="9-9 Days", DOP_Refrigerate="1-2 Days")
    assert durees([lue]) == {"frigo": Duree(1, 2)}


def test_durees_chaque_emplacement_et_l_ouverture_au_plus_court():
    lue = ligne(
        Pantry="6-12 Months", Pantry_After_Opening="3-5 Months",
        Refrigerate="1-2 Years", Refrigerate_After_Opening="4-6 Months", Freeze="8-9 Months",
    )
    assert durees([lue]) == {
        "placard": Duree(180, 360, 90), "frigo": Duree(365, 730, 120), "congelateur": Duree(240, 270),
    }


def test_durees_ouvert_un_produit_du_placard_va_au_frigo():
    lue = ligne(Pantry="2-5 Years", Pantry_After_Opening="Not Recommended", Refrigerate_After_Opening="3-4 Days")
    assert durees([lue]) == {"placard": Duree(730, 1825, 3), "frigo": Duree(730, 1825, 3)}


def test_durees_sans_duree_ouverte_le_frigo_ne_se_devine_pas():
    assert durees([ligne(Pantry="2-3 Days", Pantry_After_Opening="1-2 Days")]) == {"placard": Duree(2, 3, 1)}


def test_durees_un_texte_qui_ne_chiffre_rien_ne_donne_rien():
    lue = ligne(Refrigerate="Package use-by date", Refrigerate_After_Opening="3-4 Days", Freeze="Not Recommended")
    assert durees([lue]) == {}


def test_durees_ce_qui_se_garde_toujours_a_une_borne():
    assert durees([ligne(Pantry="Indefinitely")]) == {"placard": Duree(3650, 3650)}


def test_durees_un_fruit_a_murir_n_a_pas_de_duree_au_placard():
    assert durees([ligne(Pantry="When Ripe", Refrigerate="3-5 Days")]) == {"frigo": Duree(3, 5)}


def test_conseils_de_chaque_emplacement():
    lignes = [
        {"Pantry_tips": "p", "DOP_Pantry_tips": "dp", "Refrigerate_tips": "r", "Freeze_Tips": ""},
        {"DOP_Refrigerate_tips": "dr", "Freeze_Tips": "f", "DOP_Freeze_Tips": "df"},
    ]
    assert conseils(lignes, "placard") == ["p", "dp"]
    assert conseils(lignes, "frigo") == ["r", "dr"]
    assert conseils(lignes, "congelateur") == ["f", "df"]


def test_durees_la_premiere_ligne_prime_et_les_suivantes_completent():
    ferme = ligne(Pantry="3-3 Years")
    ouvert = ligne(Pantry="2-5 Years", Refrigerate_After_Opening="3-4 Days")
    assert durees([ferme, ouvert]) == {"placard": Duree(1095, 1095, 3), "frigo": Duree(1095, 1095, 3)}


@pytest.mark.parametrize(
    ("mesure", "attendue"), [
        ("cup", 0.51), ("cup, chopped", 0.51), ("fl oz", 4.06), ("tablespoon", 8.12), ("tbsp", 8.12),
        ("teaspoon", 24.35), ("tsp, ground", 24.35), ("cupcake", None), ("small cup", None),
    ]
)
def test_densite_de_chaque_mesure_en_volume(mesure, attendue):
    assert densite({"quantite": "0.5", "mesure": mesure, "grammes": "60"}) == attendue


def test_densite_et_poids_piece_s_excluent():
    en_volume = {"quantite": "2", "mesure": "cup", "grammes": "250"}
    en_pieces = {"quantite": "2", "mesure": "large", "grammes": "100.5"}
    assert (densite(en_volume), poids_piece(en_volume)) == (0.53, None)
    assert (densite(en_pieces), poids_piece(en_pieces)) == (None, 50.2)


def test_lire_extrait_par_sa_cle(tmp_path):
    (tmp_path / "e.csv").write_text("ID,Name\n7,\"Brie, bel paese\"\n8,Œuf\n", encoding="utf-8")
    assert lire_extrait(tmp_path / "e.csv", "ID") == {
        "7": {"ID": "7", "Name": "Brie, bel paese"}, "8": {"ID": "8", "Name": "Œuf"},
    }
