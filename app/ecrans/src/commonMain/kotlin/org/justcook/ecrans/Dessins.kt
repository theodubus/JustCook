package org.justcook.ecrans

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import org.justcook.domaine.Emplacement

// Les codes visuels de la vue du stock (docs/specs/vue-du-stock.md) : à chaque
// chose son dessin et sa couleur. La couleur ne porte jamais seule le sens.

/** Un [fond], ce qui s'écrit dessus, et le trait qui le cerne. */
internal data class Teinte(val fond: Color, val encre: Color, val bord: Color)

internal data class Couleurs(
    /** Ce qui agit, et ce que l'app a rempli. */
    val plein: Teinte,
    /** « Encore là », un nombre qui reste, un état choisi. */
    val la: Teinte,
    /** « Plus là », choisi. */
    val plusLa: Teinte,
    /** La ligne de ce qui sort du stock, et ce qui le dit. */
    val sort: Teinte,
    /** Une réponse pas choisie. */
    val pasChoisi: Teinte,
    val aFinir: Teinte,
    val frigo: Teinte,
    val placard: Teinte,
    val congelateur: Teinte,
) {
    fun de(emplacement: Emplacement): Teinte = when (emplacement) {
        Emplacement.FRIGO -> frigo
        Emplacement.PLACARD -> placard
        Emplacement.CONGELATEUR -> congelateur
    }

    val toutes: List<Teinte> get() = listOf(plein, la, plusLa, sort, pasChoisi, aFinir, frigo, placard, congelateur)
}

private fun teinte(fond: Long, encre: Long, bord: Long) = Teinte(Color(fond), Color(encre), Color(bord))

internal val COULEURS_CLAIRES = Couleurs(
    plein = teinte(0xff1e5b3c, 0xffffffff, 0xff1e5b3c),
    la = teinte(0xffd3ecdd, 0xff143f29, 0xff1e5b3c),
    plusLa = teinte(0xffb3261e, 0xffffffff, 0xffb3261e),
    sort = teinte(0xfffdebe9, 0xffa3211a, 0xfff0b8b3),
    pasChoisi = teinte(0xfff3f1ec, 0xff1d1b17, 0xff8d877c),
    aFinir = teinte(0xfffde4d3, 0xff963a06, 0xfff0b48f),
    frigo = teinte(0xffdceff8, 0xff17597a, 0xffa3cde0),
    placard = teinte(0xfff7edc9, 0xff6b4e00, 0xffdcc87f),
    congelateur = teinte(0xffe8e5f9, 0xff4a3f9f, 0xffbcb4e6),
)

/** Les mêmes teintes, la nuit : des fonds sombres, des encres claires. */
internal val COULEURS_SOMBRES = Couleurs(
    plein = teinte(0xff9fd8b7, 0xff0b2a1a, 0xff9fd8b7),
    la = teinte(0xff1f4a33, 0xffcdeedb, 0xff9fd8b7),
    plusLa = teinte(0xfff2b8b5, 0xff4a0f0b, 0xfff2b8b5),
    sort = teinte(0xff3d1a18, 0xfff7c9c6, 0xff7a3430),
    pasChoisi = teinte(0xff2c2a27, 0xffe9e4dc, 0xff8d877c),
    aFinir = teinte(0xff4b2408, 0xffffcfae, 0xff8a4a1d),
    frigo = teinte(0xff0f3345, 0xffbfe4f5, 0xff2f6681),
    placard = teinte(0xff3b2f06, 0xfff2dd94, 0xff75621f),
    congelateur = teinte(0xff2a2459, 0xffd6d0fb, 0xff574da0),
)

internal val couleurs: Couleurs @Composable get() = if (isSystemInDarkTheme()) COULEURS_SOMBRES else COULEURS_CLAIRES

/** Les boutons de toute l'app prennent le vert de la vue du stock, sur un fond neutre. */
internal fun Couleurs.enTheme(sombre: Boolean): ColorScheme {
    val base = if (sombre) darkColorScheme() else lightColorScheme()
    val fond = Color(if (sombre) 0xff161513 else 0xffffffff)
    val encre = Color(if (sombre) 0xffe9e4dc else 0xff1d1b17)
    return base.copy(
        primary = plein.fond,
        onPrimary = plein.encre,
        secondaryContainer = la.fond,
        onSecondaryContainer = la.encre,
        background = fond,
        onBackground = encre,
        surface = fond,
        onSurface = encre,
        onSurfaceVariant = Color(if (sombre) 0xffb9b3a9 else 0xff5f5a52),
        surfaceContainer = pasChoisi.fond,
        surfaceContainerHighest = pasChoisi.fond,
        outlineVariant = Color(if (sombre) 0xff3a3733 else 0xffe6e3dd),
    )
}

private const val COTE = 18f

/** Un dessin au trait, d'après le chemin de la maquette ; [plein] s'emplit. */
private fun dessin(nom: String, trait: String, plein: String = ""): ImageVector =
    ImageVector.Builder(nom, defaultWidth = COTE.dp, defaultHeight = COTE.dp, viewportWidth = COTE, viewportHeight = COTE)
        .addPath(addPathNodes(plein), fill = SolidColor(Color.Black))
        .addPath(
            addPathNodes(trait),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ).build()

private const val ROND = "M9 2.5a6.5 6.5 0 1 0 0 13a6.5 6.5 0 1 0 0 -13z"

internal object Dessins {
    val coche = dessin("coche", "M3.5 9.5l3.5 3.5 7.5 -8")
    val croix = dessin("croix", "M4.5 4.5l9 9M13.5 4.5l-9 9")
    val pasEntame = dessin("rond plein", ROND, plein = ROND)
    val entame = dessin("rond à moitié plein", ROND, plein = "M2.5 9a6.5 6.5 0 0 0 13 0z")
    val presqueFini = dessin("rond presque vide", ROND, plein = "M3 11.5h12a6.5 6.5 0 0 1 -12 0z")
    val horloge = dessin("horloge", "M9 2a7 7 0 1 0 0 14a7 7 0 1 0 0 -14zM9 5.2v4l2.6 1.6")
    val precedent = dessin("chevron gauche", "M11 4l-5 5 5 5")
    val suivant = dessin("chevron", "M7 4l5 5 -5 5")
    val ouvert = dessin("chevron bas", "M4 7l5 5 5 -5")
    private val frigo = dessin(
        "frigo",
        "M5 1.8h8a1.5 1.5 0 0 1 1.5 1.5v11.4a1.5 1.5 0 0 1 -1.5 1.5H5a1.5 1.5 0 0 1 -1.5 -1.5V3.3A1.5 1.5 0 0 1 5 1.8zM3.5 7h11M6.5 4v.8M6.5 9.5v2.5",
    )
    private val placard = dessin("armoire", "M3 1.8h12v12.7H3zM9 1.8v12.7M5 14.5v2M13 14.5v2M6.8 7.2v2M11.2 7.2v2")
    private val congelateur =
        dessin("flocon", "M9 1.8v14.4M2.8 5.4l12.4 7.2M15.2 5.4l-12.4 7.2M7 3l2 2 2 -2M7 15l2 -2 2 2")

    fun de(emplacement: Emplacement): ImageVector = when (emplacement) {
        Emplacement.FRIGO -> frigo
        Emplacement.PLACARD -> placard
        Emplacement.CONGELATEUR -> congelateur
    }
}
