package org.justcook.ecrans

import org.jetbrains.compose.resources.StringResource
import org.justcook.domaine.Emplacement
import org.justcook.ecrans.ressources.Res
import org.justcook.ecrans.ressources.emplacement_congelateur
import org.justcook.ecrans.ressources.emplacement_frigo
import org.justcook.ecrans.ressources.emplacement_placard

// Le domaine ne connaît que des clés ; leur nom affiché est au catalogue
// (ADR-0011).

/** Le nom affiché d'un emplacement. */
internal fun Emplacement.nom(): StringResource = when (this) {
    Emplacement.FRIGO -> Res.string.emplacement_frigo
    Emplacement.PLACARD -> Res.string.emplacement_placard
    Emplacement.CONGELATEUR -> Res.string.emplacement_congelateur
}
